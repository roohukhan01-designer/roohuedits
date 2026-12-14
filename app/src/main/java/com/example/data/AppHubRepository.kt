package com.example.data

import android.content.Context
import android.util.Patterns
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class SavedAppDraft(
  val name: String,
  val url: String,
  val category: AppCategory,
  val launchMode: LaunchMode,
  val iconKey: AppIconKey,
  val colorKey: AppColorKey,
  val notes: String,
  val pwaSupported: Boolean,
  val pinned: Boolean,
)

class AppHubRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  private fun appsCollection(userId: String) =
    db.collection("users").document(userId).collection("apps")

  fun observeApps(userId: String): Flow<List<SavedApp>> = flow {
    require(userId.isNotBlank()) { "Authenticated userId is required." }
    val path = "users/$userId/apps"
    emitAll(
      appsCollection(userId)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              SavedApp::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedWith(
              compareByDescending<SavedApp> { it.pinned }
                .thenByDescending { it.lastLaunchedAt ?: Timestamp(0, 0) }
                .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
            )
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun addApp(userId: String, draft: SavedAppDraft): Result<String> {
    var docPath = "users/$userId/apps"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
      val validated = validateAndNormalizeDraft(draft)
      val docRef = appsCollection(uid).document()
      docPath = docRef.path

      val payload =
        mapOf(
          "userId" to uid,
          "name" to validated.name,
          "url" to validated.url,
          "category" to validated.category.name,
          "launchMode" to validated.launchMode.name,
          "iconKey" to validated.iconKey.name,
          "colorKey" to validated.colorKey.name,
          "notes" to validated.notes,
          "pwaSupported" to validated.pwaSupported,
          "pinned" to validated.pinned,
          "launchCount" to 0L,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateApp(userId: String, appId: String, draft: SavedAppDraft): Result<Unit> {
    val docPath = "users/$userId/apps/$appId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
      require(appId.isNotBlank()) { "App ID must not be blank for update." }
      val validated = validateAndNormalizeDraft(draft)

      appsCollection(uid)
        .document(appId)
        .update(
          mapOf(
            "name" to validated.name,
            "url" to validated.url,
            "category" to validated.category.name,
            "launchMode" to validated.launchMode.name,
            "iconKey" to validated.iconKey.name,
            "colorKey" to validated.colorKey.name,
            "notes" to validated.notes,
            "pwaSupported" to validated.pwaSupported,
            "pinned" to validated.pinned,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun togglePinned(userId: String, appId: String, pinned: Boolean): Result<Unit> {
    val docPath = "users/$userId/apps/$appId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
      require(appId.isNotBlank()) { "App ID must not be blank." }
      appsCollection(uid)
        .document(appId)
        .update(
          mapOf(
            "pinned" to pinned,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun recordLaunch(userId: String, appId: String): Result<Unit> {
    val docPath = "users/$userId/apps/$appId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
      require(appId.isNotBlank()) { "App ID must not be blank." }
      appsCollection(uid)
        .document(appId)
        .update(
          mapOf(
            "launchCount" to FieldValue.increment(1L),
            "lastLaunchedAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteApp(userId: String, appId: String): Result<Unit> {
    val docPath = "users/$userId/apps/$appId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
      require(appId.isNotBlank()) { "App ID must not be blank." }
      appsCollection(uid).document(appId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteAllApps(userId: String, appIds: List<String>): Result<Unit> {
    val basePath = "users/$userId/apps"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
      appIds.chunked(400).forEach { chunk ->
        val batch = db.batch()
        chunk.forEach { id ->
          if (id.isNotBlank()) {
            batch.delete(appsCollection(uid).document(id))
          }
        }
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, basePath)
      Result.failure(e)
    }
  }

  companion object {
    fun normalizeUrl(raw: String): String {
      val trimmed = raw.trim()
      if (trimmed.isEmpty()) return ""
      return if (trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("http://", ignoreCase = true)
      ) {
        trimmed
      } else {
        "https://$trimmed"
      }
    }

    fun isValidWebUrl(raw: String): Boolean {
      val normalized = normalizeUrl(raw)
      if (normalized.length !in 8..500) return false
      if (!normalized.startsWith("https://") && !normalized.startsWith("http://")) return false
      return Patterns.WEB_URL.matcher(normalized).matches()
    }

    fun validateAndNormalizeDraft(draft: SavedAppDraft): SavedAppDraft {
      val cleanName = draft.name.trim()
      require(cleanName.length in 1..60) {
        "App name must be between 1 and 60 characters."
      }
      val normalizedUrl = normalizeUrl(draft.url)
      require(isValidWebUrl(normalizedUrl)) {
        "Enter a valid web address starting with https:// or http://."
      }
      val cleanNotes = draft.notes.trim()
      require(cleanNotes.length <= 240) {
        "Notes must be 240 characters or fewer."
      }
      return draft.copy(
        name = cleanName,
        url = normalizedUrl,
        notes = cleanNotes,
      )
    }
  }
}

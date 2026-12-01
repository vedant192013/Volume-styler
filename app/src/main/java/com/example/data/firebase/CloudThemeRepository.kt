package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.CommunityThemeDto
import com.example.data.model.PublicProfileDto
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemeFolder
import com.example.data.model.UserDownloadDto
import com.example.data.model.UserFavoriteDto
import com.example.data.model.UserProfileDto
import com.example.data.model.UserThemeDto
import com.example.data.model.VolumeTheme
import com.example.data.model.VolumeThemeConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class CloudThemeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        createConfiguredFirestore(context.applicationContext)
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing cloud data.")

    suspend fun ensureUserProfiles(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val userDocRef = db.collection("users").document(uid)
        val publicDocRef = db.collection("public_profiles").document(uid)
        return try {
            val defaultName = (user.displayName ?: user.email?.substringBefore("@") ?: "AudioCreator")
                .trim()
                .ifBlank { "AudioCreator" }
                .take(40)
                .let { if (it.length < 2) "Creator" else it }
            val safeEmail = (user.email ?: "").take(120)
            val safePhoto = user.photoUrl?.toString()?.take(500)

            val snapshot = userDocRef.get().await()
            if (!snapshot.exists()) {
                val privatePayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "username" to defaultName,
                    "email" to safeEmail,
                    "bio" to "Customizing volume panels with VOLUME OS",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!safePhoto.isNullOrBlank()) {
                    privatePayload["photoUrl"] = safePhoto
                }
                userDocRef.set(privatePayload).await()
            }

            val publicSnap = publicDocRef.get().await()
            if (!publicSnap.exists()) {
                publicDocRef.set(
                    mapOf(
                        "userId" to uid,
                        "username" to defaultName,
                        "bio" to "VOLUME OS Creator",
                        "publicVisible" to true,
                        "publishedCount" to 0L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userDocRef.path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfileDto?> = flow {
        val uid = requireUserId()
        if (uid != userId) error("UID mismatch")
        val docRef = db.collection("users").document(uid)
        emitAll(
            docRef.snapshots()
                .map { it.toObject(UserProfileDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    unwrapAndLog(error, OperationType.GET, docRef.path, uid)
                    throw error
                }
        )
    }

    suspend fun updateProfile(username: String, bio: String): Result<Unit> {
        val cleanName = username.trim().take(40)
        require(cleanName.length >= 2) { "Username must be at least 2 characters" }
        val cleanBio = bio.trim().take(200)
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "username" to cleanName,
                    "bio" to cleanBio,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("public_profiles").document(uid).update(
                mapOf(
                    "username" to cleanName,
                    "bio" to cleanBio,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    fun observePersonalThemes(userId: String): Flow<List<UserThemeDto>> = flow {
        val uid = requireUserId()
        if (uid != userId) error("UID mismatch")
        val colRef = db.collection("users").document(uid).collection("themes")
        emitAll(
            colRef.snapshots()
                .map { snap ->
                    snap.toObjects(UserThemeDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, colRef.path, uid)
                    throw error
                }
        )
    }

    suspend fun savePersonalTheme(
        theme: VolumeTheme,
        folder: ThemeFolder = ThemeFolder.SAVED,
        existingDocId: String? = null,
        publishedThemeId: String? = null
    ): Result<String> {
        val cleanName = theme.name.trim().ifBlank { "Custom Volume" }.take(60)
        require(cleanName.length >= 2) { "Theme name must be at least 2 characters" }
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("themes")
            val safeDocId = existingDocId?.takeIf { it.matches(Regex("^[a-zA-Z0-9_\\-]+$")) }
            val docRef = if (safeDocId != null) colRef.document(safeDocId) else colRef.document()

            if (safeDocId != null && docRef.get().await().exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "themeName" to cleanName,
                    "description" to theme.description.take(300),
                    "category" to theme.category.name,
                    "folder" to folder.name,
                    "stylePreset" to theme.stylePreset.name,
                    "config" to theme.config.toFirestoreMap(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!publishedThemeId.isNullOrBlank()) {
                    updateMap["publishedThemeId"] = publishedThemeId.take(128)
                }
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "themeName" to cleanName,
                    "description" to theme.description.take(300),
                    "category" to theme.category.name,
                    "folder" to folder.name,
                    "stylePreset" to theme.stylePreset.name,
                    "config" to theme.config.toFirestoreMap(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!publishedThemeId.isNullOrBlank()) {
                    createMap["publishedThemeId"] = publishedThemeId.take(128)
                }
                docRef.set(createMap).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/themes")
            Result.failure(e)
        }
    }

    suspend fun deletePersonalTheme(themeId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(themeId.isNotBlank())
            val path = "users/$uid/themes/$themeId"
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/themes/$themeId")
            Result.failure(e)
        }
    }

    fun observeFavorites(userId: String): Flow<List<UserFavoriteDto>> = flow {
        val uid = requireUserId()
        if (uid != userId) error("UID mismatch")
        val colRef = db.collection("users").document(uid).collection("favorites")
        emitAll(
            colRef.snapshots()
                .map { snap -> snap.toObjects(UserFavoriteDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, colRef.path, uid)
                    throw error
                }
        )
    }

    suspend fun setFavorite(theme: VolumeTheme, favorite: Boolean): Result<Unit> {
        return try {
            val uid = requireUserId()
            val safeId = theme.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
            val docRef = db.collection("users").document(uid).collection("favorites").document(safeId)
            if (favorite) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "themeId" to safeId,
                        "themeName" to theme.name.take(60),
                        "category" to theme.category.name,
                        "sourceType" to theme.sourceType,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/favorites")
            Result.failure(e)
        }
    }

    fun observeDownloads(userId: String): Flow<List<UserDownloadDto>> = flow {
        val uid = requireUserId()
        if (uid != userId) error("UID mismatch")
        val colRef = db.collection("users").document(uid).collection("downloads")
        emitAll(
            colRef.snapshots()
                .map { snap ->
                    snap.toObjects(UserDownloadDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.downloadedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, colRef.path, uid)
                    throw error
                }
        )
    }

    fun observePublicCommunityThemes(): Flow<List<CommunityThemeDto>> = flow {
        val uid = requireUserId()
        val query = db.collection("community_themes").whereEqualTo("visibility", "PUBLIC")
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(CommunityThemeDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, "community_themes", uid)
                    throw error
                }
        )
    }

    suspend fun publishThemeToCommunity(
        themeName: String,
        description: String,
        category: ThemeCategory,
        theme: VolumeTheme,
        creatorUsername: String
    ): Result<String> {
        val cleanName = themeName.trim().take(60)
        require(cleanName.length >= 2) { "Theme name must be at least 2 characters" }
        val cleanCreator = creatorUsername.trim().ifBlank { "Creator" }.take(40)
            .let { if (it.length < 2) "Creator" else it }
        return try {
            val uid = requireUserId()
            val docRef = db.collection("community_themes").document()
            val payload = mapOf(
                "creatorId" to uid,
                "creatorUsername" to cleanCreator,
                "themeName" to cleanName,
                "description" to description.trim().take(300),
                "category" to category.name,
                "stylePreset" to theme.stylePreset.name,
                "visibility" to "PUBLIC",
                "config" to theme.config.toFirestoreMap(),
                "downloads" to 0L,
                "likes" to 0L,
                "ratingSum" to 0L,
                "ratingCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            // Save a linked copy in user's PUBLISHED folder
            savePersonalTheme(
                theme = theme.copy(name = cleanName, description = description.trim(), category = category),
                folder = ThemeFolder.PUBLISHED,
                publishedThemeId = docRef.id
            )
            // Update public profile count
            try {
                db.collection("public_profiles").document(uid).update(
                    mapOf(
                        "publishedCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } catch (_: Exception) {
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "community_themes")
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityTheme(themeId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("community_themes").document(themeId).delete().await()
            try {
                val profileRef = db.collection("public_profiles").document(uid)
                val snap = profileRef.get().await()
                val curCount = snap.getLong("publishedCount") ?: 0L
                if (curCount > 0L) {
                    profileRef.update(
                        mapOf(
                            "publishedCount" to (curCount - 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } catch (_: Exception) {
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "community_themes/$themeId")
            Result.failure(e)
        }
    }

    suspend fun deleteUserDownload(themeId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(themeId.isNotBlank())
            db.collection("users").document(uid).collection("downloads").document(themeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/downloads/$themeId")
            Result.failure(e)
        }
    }

    suspend fun downloadCommunityTheme(themeDto: CommunityThemeDto): Result<Unit> {
        return try {
            val uid = requireUserId()
            val validatedCfg = VolumeThemeConfig.fromMap(themeDto.config).toFirestoreMap()
            db.collection("users").document(uid).collection("downloads").document(themeDto.id).set(
                mapOf(
                    "userId" to uid,
                    "themeId" to themeDto.id,
                    "themeName" to themeDto.themeName.take(60),
                    "creatorUsername" to themeDto.creatorUsername.ifBlank { "Creator" }.take(40),
                    "category" to themeDto.category,
                    "stylePreset" to themeDto.stylePreset,
                    "config" to validatedCfg,
                    "downloadedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("community_themes").document(themeDto.id).update(
                mapOf(
                    "downloads" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "community_themes/${themeDto.id}")
            Result.failure(e)
        }
    }

    suspend fun toggleLikeCommunityTheme(themeId: String): Result<Boolean> {
        return try {
            val uid = requireUserId()
            val likeRef = db.collection("community_themes").document(themeId).collection("likes").document(uid)
            val themeRef = db.collection("community_themes").document(themeId)
            val exists = likeRef.get().await().exists()
            if (exists) {
                likeRef.delete().await()
                themeRef.update(
                    mapOf(
                        "likes" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(false)
            } else {
                likeRef.set(
                    mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                themeRef.update(
                    mapOf(
                        "likes" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "community_themes/$themeId/likes")
            Result.failure(e)
        }
    }

    suspend fun rateCommunityTheme(themeId: String, stars: Int): Result<Unit> {
        val clamped = stars.coerceIn(1, 5)
        return try {
            requireUserId()
            db.collection("community_themes").document(themeId).update(
                mapOf(
                    "ratingSum" to FieldValue.increment(clamped.toLong()),
                    "ratingCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "community_themes/$themeId")
            Result.failure(e)
        }
    }

    suspend fun reportCommunityTheme(themeId: String, reason: String): Result<Unit> {
        val cleanReason = reason.trim().take(300)
        require(cleanReason.length >= 3) { "Please enter a brief reason (at least 3 characters)" }
        return try {
            val uid = requireUserId()
            db.collection("reports").document().set(
                mapOf(
                    "reporterId" to uid,
                    "themeId" to themeId,
                    "reason" to cleanReason,
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "reports")
            Result.failure(e)
        }
    }

    suspend fun fetchPublicProfile(creatorId: String): PublicProfileDto? {
        return try {
            requireUserId()
            db.collection("public_profiles").document(creatorId).get().await()
                .toObject(PublicProfileDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun exportCloudUserDataJson(): Result<String> {
        return try {
            val uid = requireUserId()
            val profile = db.collection("users").document(uid).get().await().data ?: emptyMap()
            val themes = db.collection("users").document(uid).collection("themes").get().await().documents.map {
                JSONObject((it.data ?: emptyMap()).mapValues { (_, v) -> v?.toString() ?: "" })
            }
            val json = JSONObject().apply {
                put("userId", uid)
                put("username", profile["username"] ?: "")
                put("email", profile["email"] ?: "")
                put("themesCount", themes.size)
                put("themes", JSONArray(themes))
            }.toString(2)
            Result.success(json)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    suspend fun deleteAccountAndCloudData(): Result<Unit> {
        return try {
            val user = auth.currentUser ?: error("Not signed in")
            val uid = user.uid

            // Delete subcollections owned by user
            listOf("themes", "favorites", "downloads").forEach { sub ->
                val docs = db.collection("users").document(uid).collection(sub).get().await()
                docs.documents.forEach { it.reference.delete().await() }
            }
            db.collection("users").document(uid).delete().await()
            try {
                db.collection("public_profiles").document(uid).delete().await()
            } catch (_: Exception) {
            }

            user.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    private fun unwrapAndLog(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    companion object {
        fun createConfiguredFirestore(context: Context): FirebaseFirestore {
            val databaseId = context.getString(R.string.firestore_database_id)
            val instance = FirebaseFirestore.getInstance(databaseId)
            try {
                val settings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                    .build()
                instance.firestoreSettings = settings
            } catch (_: Exception) {
                // Settings can only be set before first use; safe to ignore if already initialized
            }
            return instance
        }
    }
}

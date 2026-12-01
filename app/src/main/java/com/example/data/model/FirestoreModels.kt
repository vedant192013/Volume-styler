package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val bio: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfileDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val bio: String? = null,
    val publicVisible: Boolean = true,
    val publishedCount: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class ThemeFolder { DRAFT, SAVED, PUBLISHED }

@Keep
@IgnoreExtraProperties
data class UserThemeDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val themeName: String = "",
    val description: String = "",
    val category: String = ThemeCategory.CUSTOM.name,
    val folder: String = ThemeFolder.SAVED.name,
    val stylePreset: String = ThemeStylePreset.ANDROID_17_CONCEPT.name,
    val config: Map<String, Any?> = emptyMap(),
    val publishedThemeId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toVolumeTheme(): VolumeTheme {
        val parsedCategory = enumValues<ThemeCategory>().firstOrNull { it.name == category } ?: ThemeCategory.CUSTOM
        val parsedPreset = enumValues<ThemeStylePreset>().firstOrNull { it.name == stylePreset } ?: ThemeStylePreset.ANDROID_17_CONCEPT
        return VolumeTheme(
            id = id,
            name = themeName.ifBlank { "Custom Theme" },
            description = description,
            category = parsedCategory,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = parsedPreset,
            sourceType = "PERSONAL",
            config = VolumeThemeConfig.fromMap(config)
        )
    }
}

@Keep
@IgnoreExtraProperties
data class UserFavoriteDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val themeId: String = "",
    val themeName: String = "",
    val category: String = "",
    val sourceType: String = "BUILTIN",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserDownloadDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val themeId: String = "",
    val themeName: String = "",
    val creatorUsername: String = "",
    val category: String = ThemeCategory.CUSTOM.name,
    val stylePreset: String = ThemeStylePreset.ANDROID_17_CONCEPT.name,
    val config: Map<String, Any?> = emptyMap(),
    @ServerTimestamp val downloadedAt: Timestamp? = null
) {
    fun toVolumeTheme(): VolumeTheme {
        val parsedCategory = enumValues<ThemeCategory>().firstOrNull { it.name == category } ?: ThemeCategory.CUSTOM
        val parsedPreset = enumValues<ThemeStylePreset>().firstOrNull { it.name == stylePreset } ?: ThemeStylePreset.ANDROID_17_CONCEPT
        return VolumeTheme(
            id = themeId.ifBlank { id },
            name = themeName.ifBlank { "Downloaded Theme" },
            description = "Downloaded from $creatorUsername",
            category = parsedCategory,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = parsedPreset,
            creatorName = creatorUsername,
            sourceType = "COMMUNITY",
            config = VolumeThemeConfig.fromMap(config)
        )
    }
}

@Keep
@IgnoreExtraProperties
data class CommunityThemeDto(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorUsername: String = "",
    val themeName: String = "",
    val description: String = "",
    val category: String = ThemeCategory.CUSTOM.name,
    val stylePreset: String = ThemeStylePreset.ANDROID_17_CONCEPT.name,
    val visibility: String = "PUBLIC",
    val config: Map<String, Any?> = emptyMap(),
    val downloads: Long = 0L,
    val likes: Long = 0L,
    val ratingSum: Long = 0L,
    val ratingCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val averageRating: Float
        get() = if (ratingCount > 0L) (ratingSum.toFloat() / ratingCount.toFloat()) else 0f

    fun toVolumeTheme(): VolumeTheme {
        val parsedCategory = enumValues<ThemeCategory>().firstOrNull { it.name == category } ?: ThemeCategory.CUSTOM
        val parsedPreset = enumValues<ThemeStylePreset>().firstOrNull { it.name == stylePreset } ?: ThemeStylePreset.ANDROID_17_CONCEPT
        return VolumeTheme(
            id = id,
            name = themeName.ifBlank { "Community Theme" },
            description = description,
            category = parsedCategory,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = parsedPreset,
            creatorName = creatorUsername.ifBlank { "Creator" },
            sourceType = "COMMUNITY",
            config = VolumeThemeConfig.fromMap(config)
        )
    }
}

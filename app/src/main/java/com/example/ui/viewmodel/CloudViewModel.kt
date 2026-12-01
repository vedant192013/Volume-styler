package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.CloudThemeRepository
import com.example.data.local.LocalPreferencesRepository
import com.example.data.model.CommunityThemeDto
import com.example.data.model.PublicProfileDto
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemeFolder
import com.example.data.model.UserDownloadDto
import com.example.data.model.UserFavoriteDto
import com.example.data.model.UserProfileDto
import com.example.data.model.UserThemeDto
import com.example.data.model.VolumeTheme
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

class CloudViewModel(
    private val repository: CloudThemeRepository,
    private val localPrefs: LocalPreferencesRepository,
    private val currentUserId: String,
    private val firebaseUser: FirebaseUser
) : ViewModel() {

    val userProfile: StateFlow<CloudUiState<UserProfileDto?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfileDto?, CloudUiState<UserProfileDto?>> { CloudUiState.Success(it) }
        .catch { error -> emit(unwrapError("Failed to load profile", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), CloudUiState.Loading)

    val personalThemes: StateFlow<CloudUiState<List<UserThemeDto>>> = repository.observePersonalThemes(currentUserId)
        .map<List<UserThemeDto>, CloudUiState<List<UserThemeDto>>> { CloudUiState.Success(it) }
        .catch { error -> emit(unwrapError("Failed to sync personal themes", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), CloudUiState.Loading)

    val favorites: StateFlow<CloudUiState<List<UserFavoriteDto>>> = repository.observeFavorites(currentUserId)
        .map<List<UserFavoriteDto>, CloudUiState<List<UserFavoriteDto>>> { CloudUiState.Success(it) }
        .catch { error -> emit(unwrapError("Failed to load favorites", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), CloudUiState.Loading)

    val downloads: StateFlow<CloudUiState<List<UserDownloadDto>>> = repository.observeDownloads(currentUserId)
        .map<List<UserDownloadDto>, CloudUiState<List<UserDownloadDto>>> { CloudUiState.Success(it) }
        .catch { error -> emit(unwrapError("Failed to load downloads", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), CloudUiState.Loading)

    val communityThemes: StateFlow<CloudUiState<List<CommunityThemeDto>>> = repository.observePublicCommunityThemes()
        .onEach { list -> localPrefs.cacheCommunityThemes(list) }
        .map<List<CommunityThemeDto>, CloudUiState<List<CommunityThemeDto>>> { CloudUiState.Success(it) }
        .catch { error -> emit(unwrapError("Failed to load community store", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), CloudUiState.Loading)

    val cachedCommunityThemes: StateFlow<List<CommunityThemeDto>> = localPrefs.cachedCommunityThemesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    private val _selectedCreatorProfile = MutableStateFlow<PublicProfileDto?>(null)
    val selectedCreatorProfile: StateFlow<PublicProfileDto?> = _selectedCreatorProfile.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfiles(firebaseUser)
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun updateProfile(username: String, bio: String) {
        viewModelScope.launch {
            val res = repository.updateProfile(username, bio)
            _actionMessage.value = res.fold(
                onSuccess = { "Profile updated" },
                onFailure = { it.message ?: "Failed to update profile" }
            )
        }
    }

    fun savePersonalThemeToCloud(
        theme: VolumeTheme,
        folder: ThemeFolder = ThemeFolder.SAVED,
        existingDocId: String? = null
    ) {
        viewModelScope.launch {
            val res = repository.savePersonalTheme(theme, folder, existingDocId)
            _actionMessage.value = res.fold(
                onSuccess = { "Saved '${theme.name}' to your cloud library" },
                onFailure = { it.message ?: "Cloud save failed" }
            )
        }
    }

    fun deletePersonalTheme(themeId: String) {
        viewModelScope.launch {
            val res = repository.deletePersonalTheme(themeId)
            _actionMessage.value = res.fold(
                onSuccess = { "Theme removed from cloud" },
                onFailure = { it.message ?: "Delete failed" }
            )
        }
    }

    fun toggleFavorite(theme: VolumeTheme, currentlyFavorite: Boolean) {
        viewModelScope.launch {
            val res = repository.setFavorite(theme, !currentlyFavorite)
            if (res.isFailure) {
                _actionMessage.value = res.exceptionOrNull()?.message ?: "Failed to update favorite"
            }
        }
    }

    fun publishTheme(
        name: String,
        description: String,
        category: ThemeCategory,
        theme: VolumeTheme
    ) {
        viewModelScope.launch {
            val profileName = (userProfile.value as? CloudUiState.Success)?.data?.username
                ?: firebaseUser.displayName
                ?: "Creator"
            val res = repository.publishThemeToCommunity(name, description, category, theme, profileName)
            _actionMessage.value = res.fold(
                onSuccess = { "Published '$name' to Community Store!" },
                onFailure = { it.message ?: "Publish failed" }
            )
        }
    }

    fun downloadCommunityTheme(dto: CommunityThemeDto, onDownloaded: (VolumeTheme) -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.downloadCommunityTheme(dto)
            res.fold(
                onSuccess = {
                    val volumeTheme = dto.toVolumeTheme()
                    onDownloaded(volumeTheme)
                    _actionMessage.value = "Downloaded '${dto.themeName}'"
                },
                onFailure = {
                    _actionMessage.value = it.message ?: "Download failed"
                }
            )
        }
    }

    fun toggleLike(themeId: String) {
        viewModelScope.launch {
            val res = repository.toggleLikeCommunityTheme(themeId)
            if (res.isFailure) {
                _actionMessage.value = res.exceptionOrNull()?.message ?: "Could not update like"
            }
        }
    }

    fun rateTheme(themeId: String, stars: Int) {
        viewModelScope.launch {
            val res = repository.rateCommunityTheme(themeId, stars)
            _actionMessage.value = res.fold(
                onSuccess = { "Thanks for rating $stars★" },
                onFailure = { it.message ?: "Rating failed" }
            )
        }
    }

    fun reportTheme(themeId: String, reason: String) {
        viewModelScope.launch {
            val res = repository.reportCommunityTheme(themeId, reason)
            _actionMessage.value = res.fold(
                onSuccess = { "Report submitted for review" },
                onFailure = { it.message ?: "Report failed" }
            )
        }
    }

    fun deleteCommunityTheme(themeId: String) {
        viewModelScope.launch {
            val res = repository.deleteCommunityTheme(themeId)
            _actionMessage.value = res.fold(
                onSuccess = { "Theme removed from Community Store" },
                onFailure = { it.message ?: "Delete failed" }
            )
        }
    }

    fun deleteDownload(themeId: String) {
        viewModelScope.launch {
            val res = repository.deleteUserDownload(themeId)
            _actionMessage.value = res.fold(
                onSuccess = { "Removed from Downloaded library" },
                onFailure = { it.message ?: "Remove failed" }
            )
        }
    }

    fun loadCreatorProfile(creatorId: String) {
        viewModelScope.launch {
            _selectedCreatorProfile.value = repository.fetchPublicProfile(creatorId)
        }
    }

    fun clearCreatorProfile() {
        _selectedCreatorProfile.value = null
    }

    suspend fun exportCloudDataJson(): Result<String> = repository.exportCloudUserDataJson()

    fun deleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            val res = repository.deleteAccountAndCloudData()
            res.fold(
                onSuccess = {
                    _actionMessage.value = "Account and cloud data deleted"
                    onDeleted()
                },
                onFailure = {
                    _actionMessage.value = it.message ?: "Please re-sign in with Google before deleting your account."
                }
            )
        }
    }

    private fun unwrapError(fallback: String, error: Throwable): CloudUiState.Error {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, fallback, root)
        return CloudUiState.Error(root.message ?: fallback)
    }

    private companion object {
        const val TAG = "CloudVM"
        const val STOP_TIMEOUT = 5000L
    }
}

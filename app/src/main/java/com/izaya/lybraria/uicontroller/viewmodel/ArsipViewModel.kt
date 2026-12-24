package com.izaya.lybraria.uicontroller.viewmodel

import androidx.lifecycle.ViewModel
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.UiText
import com.izaya.lybraria.repositori.BerkasArsipLokal
import com.izaya.lybraria.repositori.LocalArchiveManager
import com.izaya.lybraria.repositori.SessionManager
import com.izaya.lybraria.uicontroller.view.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ArsipViewModel(
    private val archiveManager: LocalArchiveManager,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _filesState = MutableStateFlow<UiState<List<BerkasArsipLokal>>>(UiState.Loading)
    val filesState: StateFlow<UiState<List<BerkasArsipLokal>>> = _filesState.asStateFlow()

    private val _openedFile = MutableStateFlow<Pair<String, String>?>(null)
    val openedFile: StateFlow<Pair<String, String>?> = _openedFile.asStateFlow()

    private val _feedback = MutableStateFlow<UiText?>(null)
    val feedback: StateFlow<UiText?> = _feedback.asStateFlow()

    init {
        loadArchives()
    }

    fun loadArchives() {
        val userId = sessionManager.getUser()?.idAnggota ?: run {
            _filesState.value = UiState.Empty(UiText.StringResource(R.string.empty_archives_unauth))
            return
        }
        _filesState.value = UiState.Loading
        archiveManager.listArchives(userId)
            .onSuccess { list ->
                _filesState.value = if (list.isEmpty()) {
                    UiState.Empty(UiText.StringResource(R.string.empty_archives))
                } else {
                    UiState.Content(list)
                }
            }
            .onFailure {
                _filesState.value = UiState.Error(UiText.StringResource(R.string.err_archive_read_failed))
            }
    }

    fun openArchive(fileName: String) {
        val userId = sessionManager.getUser()?.idAnggota ?: return
        archiveManager.readArchive(userId, fileName)
            .onSuccess { content -> _openedFile.value = fileName to content }
            .onFailure { _feedback.value = UiText.StringResource(R.string.err_archive_read_failed) }
    }

    fun closeReader() {
        _openedFile.value = null
    }

    fun deleteArchive(fileName: String) {
        val userId = sessionManager.getUser()?.idAnggota ?: return
        archiveManager.deleteArchive(userId, fileName)
            .onSuccess {
                _feedback.value = UiText.StringResource(R.string.msg_archive_deleted, fileName)
                loadArchives()
            }
            .onFailure { _feedback.value = UiText.StringResource(R.string.err_archive_delete_failed) }
    }

    fun clearFeedback() {
        _feedback.value = null
    }
}

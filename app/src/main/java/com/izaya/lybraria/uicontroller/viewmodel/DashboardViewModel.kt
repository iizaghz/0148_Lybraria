package com.izaya.lybraria.uicontroller.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.DataRingkasanDasbor
import com.izaya.lybraria.modeldata.UiText
import com.izaya.lybraria.repositori.HasilApi
import com.izaya.lybraria.repositori.LocalArchiveManager
import com.izaya.lybraria.repositori.RepositoryLybraria
import com.izaya.lybraria.repositori.SessionManager
import com.izaya.lybraria.uicontroller.view.FormatArsip
import com.izaya.lybraria.uicontroller.view.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class DashboardViewModel(
    private val repository: RepositoryLybraria,
    private val archiveManager: LocalArchiveManager,
    private val sessionManager: SessionManager,
    private val json: Json
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<DataRingkasanDasbor>>(UiState.Loading)
    val uiState: StateFlow<UiState<DataRingkasanDasbor>> = _uiState.asStateFlow()

    private val _pesan = MutableStateFlow<UiText?>(null)
    val pesan: StateFlow<UiText?> = _pesan.asStateFlow()

    init {
        loadSummary()
    }

    fun loadSummary() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val res = repository.getDashboardSummary()) {
                is HasilApi.Sukses -> _uiState.value = UiState.Content(res.data)
                is HasilApi.Gagal -> _uiState.value = UiState.Error(res.pesan)
            }
        }
    }

    fun exportSummary(format: String) {
        val summary = (_uiState.value as? UiState.Content)?.data ?: return
        val userId = sessionManager.getUser()?.idAnggota ?: return
        val content = if (format == "json") {
            json.encodeToString(summary)
        } else {
            FormatArsip.formatDasborTxt(summary)
        }
        archiveManager.saveArchive(userId, "laporan_dasbor", format, content)
            .onSuccess { _pesan.value = UiText.StringResource(R.string.msg_summary_archived, it.nama) }
            .onFailure { _pesan.value = UiText.StringResource(R.string.err_archive_save_failed) }
    }

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }

    fun clearPesan() {
        _pesan.value = null
    }
}

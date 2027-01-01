package com.izaya.lybraria.uicontroller.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.*
import com.izaya.lybraria.repositori.HasilApi
import com.izaya.lybraria.repositori.LocalArchiveManager
import com.izaya.lybraria.repositori.RepositoryLybraria
import com.izaya.lybraria.repositori.SessionManager
import com.izaya.lybraria.uicontroller.view.FormatArsip
import com.izaya.lybraria.uicontroller.view.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class DendaViewModel(
    private val repository: RepositoryLybraria,
    private val archiveManager: LocalArchiveManager,
    private val sessionManager: SessionManager,
    private val json: Json
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<DataDenda>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<DataDenda>>> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow<String?>(null)
    val statusFilter: StateFlow<String?> = _statusFilter.asStateFlow()

    private val _totalCount = MutableStateFlow(0)
    val totalCount: StateFlow<Int> = _totalCount.asStateFlow()

    private val _statusCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val statusCounts: StateFlow<Map<String, Int>> = _statusCounts.asStateFlow()

    private val _eligibleLoans = MutableStateFlow<List<DataPeminjaman>>(emptyList())
    val eligibleLoans: StateFlow<List<DataPeminjaman>> = _eligibleLoans.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _feedback = MutableStateFlow<UiText?>(null)
    val feedback: StateFlow<UiText?> = _feedback.asStateFlow()

    private var finesLoadJob: Job? = null

    init {
        loadFines()
    }

    fun onSearchChange(query: String) {
        _searchQuery.value = query
        loadFines(debounceMs = 180L)
    }

    fun onStatusFilterChange(status: String?) {
        _statusFilter.value = status
        loadFines()
    }

    fun loadFines(debounceMs: Long = 0L) {
        finesLoadJob?.cancel()
        finesLoadJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            _uiState.value = UiState.Loading
            when (val res = repository.getFines(_searchQuery.value, null)) {
                is HasilApi.Sukses -> {
                    val allFines = res.data
                    _totalCount.value = allFines.size
                    _statusCounts.value = allFines.groupingBy { it.statusDenda.uppercase() }.eachCount()
                    val activeFilter = _statusFilter.value
                    val filtered = if (activeFilter == null) {
                        allFines
                    } else {
                        allFines.filter { it.statusDenda.equals(activeFilter, ignoreCase = true) }
                    }
                    _uiState.value = if (filtered.isEmpty()) {
                        UiState.Empty(UiText.StringResource(R.string.empty_fines))
                    } else {
                        UiState.Content(filtered)
                    }
                }
                is HasilApi.Gagal -> _uiState.value = UiState.Error(res.pesan)
            }
        }
    }

    fun loadEligibleLoans() {
        viewModelScope.launch {
            val res = repository.getLoans()
            if (res is HasilApi.Sukses) {
                val eligibleStatuses = setOf("DIPINJAM", "TERLAMBAT", "DIKEMBALIKAN")
                _eligibleLoans.value = res.data.filter {
                    it.idDenda == null && it.statusPeminjaman in eligibleStatuses
                }
            }
        }
    }

    fun createFine(request: DendaCreateRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.createFine(request)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_fine_created)
                    loadFines()
                    onSuccess()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun updateFine(id: Int, request: DendaUpdateRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.updateFine(id, request)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_fine_updated)
                    loadFines()
                    onSuccess()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun payFine(id: Int, tanggalBayar: String? = null, keterangan: String? = null) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.payFine(id, tanggalBayar = tanggalBayar, keterangan = keterangan)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_fine_paid)
                    loadFines()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun deleteFine(id: Int) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.deleteFine(id)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_fine_deleted)
                    loadFines()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun saveFinesReport(format: String) {
        val fines = (_uiState.value as? UiState.Content)?.data ?: run {
            _feedback.value = UiText.StringResource(R.string.err_no_fines_to_export)
            return
        }
        val userId = sessionManager.getUser()?.idAnggota ?: return
        val content = if (format == "json") {
            json.encodeToString(fines)
        } else {
            FormatArsip.formatLaporanDendaTxt(fines)
        }
        archiveManager.saveArchive(userId, "laporan_denda", format, content)
            .onSuccess { _feedback.value = UiText.StringResource(R.string.msg_fines_report_saved, it.nama) }
            .onFailure { _feedback.value = UiText.StringResource(R.string.err_archive_save_failed) }
    }

    fun clearFeedback() {
        _feedback.value = null
    }
}

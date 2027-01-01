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

class PeminjamanViewModel(
    private val repository: RepositoryLybraria,
    private val archiveManager: LocalArchiveManager,
    private val sessionManager: SessionManager,
    private val json: Json
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<DataPeminjaman>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<DataPeminjaman>>> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow<String?>(null)
    val statusFilter: StateFlow<String?> = _statusFilter.asStateFlow()

    private val _totalCount = MutableStateFlow(0)
    val totalCount: StateFlow<Int> = _totalCount.asStateFlow()

    private val _statusCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val statusCounts: StateFlow<Map<String, Int>> = _statusCounts.asStateFlow()

    private val _activeMembers = MutableStateFlow<List<DataAnggota>>(emptyList())
    val activeMembers: StateFlow<List<DataAnggota>> = _activeMembers.asStateFlow()

    private val _availableBooks = MutableStateFlow<List<DataBuku>>(emptyList())
    val availableBooks: StateFlow<List<DataBuku>> = _availableBooks.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _feedback = MutableStateFlow<UiText?>(null)
    val feedback: StateFlow<UiText?> = _feedback.asStateFlow()

    private var loansLoadJob: Job? = null

    init {
        loadLoans()
    }

    fun loadDirectLoanOptions() {
        viewModelScope.launch {
            val memRes = repository.getMembers(statusAkun = "AKTIF")
            if (memRes is HasilApi.Sukses) _activeMembers.value = memRes.data

            val bookRes = repository.getBooks(availableOnly = true)
            if (bookRes is HasilApi.Sukses) _availableBooks.value = bookRes.data
        }
    }

    fun onSearchChange(query: String) {
        _searchQuery.value = query
        loadLoans(debounceMs = 180L)
    }

    fun onStatusFilterChange(status: String?) {
        _statusFilter.value = status
        loadLoans()
    }

    fun loadLoans(debounceMs: Long = 0L) {
        loansLoadJob?.cancel()
        loansLoadJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            _uiState.value = UiState.Loading
            when (val res = repository.getLoans(_searchQuery.value, null)) {
                is HasilApi.Sukses -> {
                    val allLoans = res.data
                    _totalCount.value = allLoans.size
                    _statusCounts.value = allLoans.groupingBy { it.statusPeminjaman.uppercase() }.eachCount()
                    val activeFilter = _statusFilter.value
                    val filtered = if (activeFilter == null) {
                        allLoans
                    } else {
                        allLoans.filter { it.statusPeminjaman.equals(activeFilter, ignoreCase = true) }
                    }
                    _uiState.value = if (filtered.isEmpty()) {
                        UiState.Empty(UiText.StringResource(R.string.empty_loans))
                    } else {
                        UiState.Content(filtered)
                    }
                }
                is HasilApi.Gagal -> _uiState.value = UiState.Error(res.pesan)
            }
        }
    }

    fun createDirectLoan(
        idAnggota: Int,
        idBuku: Int,
        jumlah: Int,
        tanggalPinjam: String? = null,
        tanggalJatuhTempo: String? = null,
        catatan: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val req = PeminjamanCreateRequest(
                idAnggota = idAnggota,
                idBuku = idBuku,
                jumlah = jumlah,
                tanggalPinjam = tanggalPinjam,
                tanggalJatuhTempo = tanggalJatuhTempo,
                catatan = catatan
            )
            when (val res = repository.createLoan(req)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_direct_loan_created, res.data.kodePeminjaman)
                    loadLoans()
                    onSuccess()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun approveLoan(id: Int, catatan: String? = null) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.approveLoan(id, PeminjamanApproveRequest(catatan = catatan))) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_loan_approved, res.data.kodePeminjaman)
                    loadLoans()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun rejectLoan(id: Int, catatan: String?) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.rejectLoan(id, catatan)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_loan_rejected, res.data.kodePeminjaman)
                    loadLoans()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun cancelLoan(id: Int, catatan: String? = null) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.cancelLoan(id, catatan)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_loan_cancelled, res.data.kodePeminjaman)
                    loadLoans()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun returnLoan(id: Int, tanggalKembali: String?, catatan: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.returnLoan(id, tanggalKembali, catatan)) {
                is HasilApi.Sukses -> {
                    _feedback.value = if (res.data.idDenda != null) {
                        UiText.StringResource(R.string.msg_loan_returned_with_fine)
                    } else {
                        UiText.StringResource(R.string.msg_loan_returned)
                    }
                    loadLoans()
                    onSuccess()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun deleteLoan(id: Int) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.deleteLoan(id)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_loan_deleted)
                    loadLoans()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun saveLoanReceipt(loan: DataPeminjaman, format: String) {
        val userId = sessionManager.getUser()?.idAnggota ?: return
        val content = if (format == "json") {
            json.encodeToString(loan)
        } else {
            FormatArsip.formatBuktiPeminjamanTxt(loan)
        }
        archiveManager.saveArchive(userId, "bukti_${loan.kodePeminjaman}", format, content)
            .onSuccess { _feedback.value = UiText.StringResource(R.string.msg_receipt_saved, it.nama) }
            .onFailure { _feedback.value = UiText.StringResource(R.string.err_archive_save_failed) }
    }

    fun saveAllLoansReport(format: String) {
        val loans = (_uiState.value as? UiState.Content)?.data ?: run {
            _feedback.value = UiText.StringResource(R.string.err_no_loans_to_export)
            return
        }
        val userId = sessionManager.getUser()?.idAnggota ?: return
        val content = if (format == "json") {
            json.encodeToString(loans)
        } else {
            FormatArsip.formatLaporanPeminjamanTxt(loans)
        }
        archiveManager.saveArchive(userId, "riwayat_peminjaman", format, content)
            .onSuccess { _feedback.value = UiText.StringResource(R.string.msg_loans_report_saved, it.nama) }
            .onFailure { _feedback.value = UiText.StringResource(R.string.err_archive_save_failed) }
    }

    fun clearFeedback() {
        _feedback.value = null
    }
}

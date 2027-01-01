package com.izaya.lybraria.uicontroller.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.AnggotaCreateRequest
import com.izaya.lybraria.modeldata.AnggotaUpdateRequest
import com.izaya.lybraria.modeldata.DataAnggota
import com.izaya.lybraria.modeldata.UiText
import com.izaya.lybraria.repositori.HasilApi
import com.izaya.lybraria.repositori.RepositoryLybraria
import com.izaya.lybraria.uicontroller.view.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AnggotaViewModel(
    private val repository: RepositoryLybraria
) : ViewModel() {

    private val _membersState = MutableStateFlow<UiState<List<DataAnggota>>>(UiState.Loading)
    val membersState: StateFlow<UiState<List<DataAnggota>>> = _membersState.asStateFlow()

    private val _profileState = MutableStateFlow<UiState<DataAnggota>>(UiState.Loading)
    val profileState: StateFlow<UiState<DataAnggota>> = _profileState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow<String?>(null)
    val statusFilter: StateFlow<String?> = _statusFilter.asStateFlow()

    private val _totalCount = MutableStateFlow(0)
    val totalCount: StateFlow<Int> = _totalCount.asStateFlow()

    private val _statusCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val statusCounts: StateFlow<Map<String, Int>> = _statusCounts.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _feedback = MutableStateFlow<UiText?>(null)
    val feedback: StateFlow<UiText?> = _feedback.asStateFlow()

    private var membersLoadJob: Job? = null

    fun loadProfile() {
        viewModelScope.launch {
            _profileState.value = UiState.Loading
            when (val res = repository.getMyProfile()) {
                is HasilApi.Sukses -> _profileState.value = UiState.Content(res.data)
                is HasilApi.Gagal -> _profileState.value = UiState.Error(res.pesan)
            }
        }
    }

    fun onSearchChange(query: String) {
        _searchQuery.value = query
        loadMembers(debounceMs = 180L)
    }

    fun onStatusFilterChange(status: String?) {
        _statusFilter.value = status
        loadMembers()
    }

    fun loadMembers(debounceMs: Long = 0L) {
        membersLoadJob?.cancel()
        membersLoadJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            _membersState.value = UiState.Loading
            when (val res = repository.getMembers(_searchQuery.value, null)) {
                is HasilApi.Sukses -> {
                    val allMembers = res.data
                    _totalCount.value = allMembers.size
                    _statusCounts.value = allMembers.groupingBy { it.statusAkun.uppercase() }.eachCount()
                    val activeFilter = _statusFilter.value
                    val filtered = if (activeFilter == null) {
                        allMembers
                    } else {
                        allMembers.filter { it.statusAkun.equals(activeFilter, ignoreCase = true) }
                    }
                    _membersState.value = if (filtered.isEmpty()) {
                        UiState.Empty(UiText.StringResource(R.string.empty_members))
                    } else {
                        UiState.Content(filtered)
                    }
                }
                is HasilApi.Gagal -> _membersState.value = UiState.Error(res.pesan)
            }
        }
    }

    fun createMember(request: AnggotaCreateRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.createMember(request)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_member_created, res.data.namaLengkap)
                    loadMembers()
                    onSuccess()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun updateMember(id: Int, request: AnggotaUpdateRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.updateMember(id, request)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_member_updated, res.data.namaLengkap)
                    loadMembers()
                    onSuccess()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun deleteMember(id: Int) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.deleteMember(id)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_member_deleted)
                    loadMembers()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }

    fun clearFeedback() {
        _feedback.value = null
    }
}

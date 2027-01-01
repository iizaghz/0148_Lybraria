package com.izaya.lybraria.uicontroller.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.DataKategori
import com.izaya.lybraria.modeldata.KategoriRequest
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

class KategoriViewModel(
    private val repository: RepositoryLybraria
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<DataKategori>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<DataKategori>>> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _feedback = MutableStateFlow<UiText?>(null)
    val feedback: StateFlow<UiText?> = _feedback.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadCategories()
    }

    fun onSearchChange(query: String) {
        _searchQuery.value = query
        loadCategories(debounceMs = 180L)
    }

    fun loadCategories(debounceMs: Long = 0L) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            _uiState.value = UiState.Loading
            when (val res = repository.getCategories(_searchQuery.value)) {
                is HasilApi.Sukses -> {
                    _uiState.value = if (res.data.isEmpty()) {
                        UiState.Empty(UiText.StringResource(R.string.empty_categories))
                    } else {
                        UiState.Content(res.data)
                    }
                }
                is HasilApi.Gagal -> _uiState.value = UiState.Error(res.pesan)
            }
        }
    }

    fun createCategory(nama: String, deskripsi: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.createCategory(KategoriRequest(nama, deskripsi))) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_category_created, res.data.namaKategori)
                    loadCategories()
                    onSuccess()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun updateCategory(id: Int, nama: String, deskripsi: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.updateCategory(id, KategoriRequest(nama, deskripsi))) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_category_updated, res.data.namaKategori)
                    loadCategories()
                    onSuccess()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun deleteCategory(id: Int) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.deleteCategory(id)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_category_deleted)
                    loadCategories()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }
}

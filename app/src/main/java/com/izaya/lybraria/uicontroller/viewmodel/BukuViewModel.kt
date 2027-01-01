package com.izaya.lybraria.uicontroller.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.*
import com.izaya.lybraria.repositori.HasilApi
import com.izaya.lybraria.repositori.RepositoryLybraria
import com.izaya.lybraria.uicontroller.view.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BukuViewModel(
    private val repository: RepositoryLybraria
) : ViewModel() {

    private val _booksState = MutableStateFlow<UiState<List<DataBuku>>>(UiState.Loading)
    val booksState: StateFlow<UiState<List<DataBuku>>> = _booksState.asStateFlow()

    private val _categories = MutableStateFlow<List<DataKategori>>(emptyList())
    val categories: StateFlow<List<DataKategori>> = _categories.asStateFlow()

    private val _allBookCodes = MutableStateFlow<List<String>>(emptyList())
    val allBookCodes: StateFlow<List<String>> = _allBookCodes.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    val selectedCategoryId: StateFlow<Int?> = _selectedCategoryId.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _feedback = MutableStateFlow<UiText?>(null)
    val feedback: StateFlow<UiText?> = _feedback.asStateFlow()

    private var booksLoadJob: Job? = null

    init {
        refreshAll()
    }

    fun refreshAll() {
        loadCategories()
        loadBooks()
        if (_searchQuery.value.isNotBlank() || _selectedCategoryId.value != null) {
            loadAllBookCodes()
        }
    }

    private fun loadAllBookCodes() {
        viewModelScope.launch {
            val res = repository.getBooks("", null)
            if (res is HasilApi.Sukses) {
                _allBookCodes.value = res.data.map { it.kodeBuku }
            }
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            val res = repository.getCategories()
            if (res is HasilApi.Sukses) {
                _categories.value = res.data
            }
        }
    }

    fun onSearchChange(query: String) {
        _searchQuery.value = query
        loadBooks(debounceMs = 180L)
    }

    fun onCategorySelected(categoryId: Int?) {
        _selectedCategoryId.value = categoryId
        loadBooks()
    }

    fun loadBooks(debounceMs: Long = 0L) {
        booksLoadJob?.cancel()
        booksLoadJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            _booksState.value = UiState.Loading
            when (val res = repository.getBooks(_searchQuery.value, _selectedCategoryId.value)) {
                is HasilApi.Sukses -> {
                    if (_searchQuery.value.isBlank() && _selectedCategoryId.value == null) {
                        _allBookCodes.value = res.data.map { it.kodeBuku }
                    }
                    _booksState.value = if (res.data.isEmpty()) {
                        UiState.Empty(UiText.StringResource(R.string.empty_books))
                    } else {
                        UiState.Content(res.data)
                    }
                }
                is HasilApi.Gagal -> _booksState.value = UiState.Error(res.pesan)
            }
        }
    }

    fun createBook(request: BukuRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.createBook(request)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_book_created, res.data.judul)
                    refreshAll()
                    onSuccess()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun updateBook(id: Int, request: BukuRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.updateBook(id, request)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_book_updated, res.data.judul)
                    refreshAll()
                    onSuccess()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun deleteBook(id: Int) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val res = repository.deleteBook(id)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_book_deleted)
                    refreshAll()
                }
                is HasilApi.Gagal -> _feedback.value = res.pesan
            }
            _isSubmitting.value = false
        }
    }

    fun requestLoan(bookId: Int, jumlah: Int, catatan: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val req = PeminjamanCreateRequest(idBuku = bookId, jumlah = jumlah, catatan = catatan)
            when (val res = repository.createLoan(req)) {
                is HasilApi.Sukses -> {
                    _feedback.value = UiText.StringResource(R.string.msg_loan_requested, res.data.kodePeminjaman)
                    loadBooks()
                    onSuccess()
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

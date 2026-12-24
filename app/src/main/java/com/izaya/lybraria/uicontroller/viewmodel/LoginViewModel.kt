package com.izaya.lybraria.uicontroller.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.UiText
import com.izaya.lybraria.repositori.HasilApi
import com.izaya.lybraria.repositori.RepositoryLybraria
import com.izaya.lybraria.repositori.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val identifier: String = "",
    val password: String = "",
    val identifierError: UiText? = null,
    val passwordError: UiText? = null,
    val generalError: UiText? = null,
    val isLoading: Boolean = false,
    val baseUrl: String = ""
)

class LoginViewModel(
    private val repository: RepositoryLybraria,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState(baseUrl = sessionManager.getBaseUrl()))
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onIdentifierChange(value: String) {
        val sanitized = value.filter { !it.isWhitespace() && !it.isISOControl() }.take(150)
        _uiState.update { it.copy(identifier = sanitized, identifierError = null, generalError = null) }
    }

    fun onPasswordChange(value: String) {
        val sanitized = value.filter { !it.isISOControl() }.take(72)
        _uiState.update { it.copy(password = sanitized, passwordError = null, generalError = null) }
    }

    fun updateBaseUrl(url: String): Boolean {
        val trimmed = url.trim()
        val valid = (trimmed.startsWith("http://") || trimmed.startsWith("https://")) &&
            trimmed.length > 10 &&
            trimmed.none { it.isWhitespace() }
        if (valid) {
            sessionManager.saveBaseUrl(trimmed)
            _uiState.update { it.copy(baseUrl = sessionManager.getBaseUrl(), generalError = null) }
        }
        return valid
    }

    fun submitLogin() {
        val state = _uiState.value
        val idTrimmed = state.identifier.trim()
        val idErr = if (idTrimmed.isEmpty()) UiText.StringResource(R.string.err_identifier_required) else null
        val pwErr = when {
            state.password.isEmpty() -> UiText.StringResource(R.string.err_password_required)
            state.password.length > 72 -> UiText.StringResource(R.string.err_password_max)
            else -> null
        }

        if (idErr != null || pwErr != null) {
            _uiState.update { it.copy(identifierError = idErr, passwordError = pwErr) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            when (val res = repository.login(idTrimmed, state.password)) {
                is HasilApi.Sukses -> {
                    _uiState.update { it.copy(isLoading = false, password = "") }
                }
                is HasilApi.Gagal -> {
                    _uiState.update { it.copy(isLoading = false, generalError = res.pesan) }
                }
            }
        }
    }
}

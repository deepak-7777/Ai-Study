package com.aistudyos.app.presentation.auth.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudyos.app.core.common.models.Result
import com.aistudyos.app.core.common.models.UiState
import com.aistudyos.app.domain.model.User
import com.aistudyos.app.domain.usecase.auth.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<User>>(UiState.Idle)
    val loginState: StateFlow<UiState<User>> = _loginState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = UiState.Loading
            _loginState.value = when (val result = loginUseCase(email, password)) {
                is Result.Success -> UiState.Success(result.data)
                is Result.Error   -> UiState.Error(result.exception.message)
                else -> UiState.Error("Unexpected error")
            }
        }
    }

    fun googleLogin(idToken: String) {
        Log.d("GOOGLE", "ViewModel googleLogin reached")
        viewModelScope.launch {
            _loginState.value = UiState.Loading

            val result = loginUseCase.googleLogin(idToken)
            Log.d("GOOGLE", "UseCase returned: $result")

            _loginState.value = when (result) {
                is Result.Success -> UiState.Success(result.data)
                is Result.Error -> UiState.Error(result.exception.message)
                else -> UiState.Error("Google login failed")
            }
        }
    }

}

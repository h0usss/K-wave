package com.cdlzrn.kwave.presentation.viewmodel

import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.Graph.saveUserId
import com.cdlzrn.kwave.data.model.UserRegistrationData
import com.cdlzrn.kwave.data.repository.AuthRepository
import com.cdlzrn.kwave.data.repository.UserRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
class AuthViewModel(
    private val authRepository: AuthRepository = Graph.authRepository,
    private val userRepository: UserRepository = Graph.userRepository
): ViewModel() {

    var oneTimeEvent by mutableStateOf(Channel<AuthEvent>(Channel.BUFFERED))
        private set
    fun onGoogleClick(){
        viewModelScope.launch {
            val authUri = authRepository.getGoogleAuthUri()
            oneTimeEvent.send(AuthEvent.LaunchAuthIntent(authUri))
        }
    }
    fun onAppleClick(){
        viewModelScope.launch {
            val authUri = authRepository.getAppleAuthUri()
            oneTimeEvent.send(AuthEvent.LaunchAuthIntent(authUri))
        }
    }


    val login = TextFieldState("")
    val password = TextFieldState("")
    fun onLoginClick(){
        viewModelScope.launch {
            val userId = authRepository.isCorrectUserData(
                login = login.text.toString(),
                password = password.text.toString()
            )

            if (userId != -1L){
                saveUserId(userId)
                oneTimeEvent.send(AuthEvent.NavigateToMain)
            }
            else changeErrorVisible(true)
        }
    }

    var errorVisible by mutableStateOf(false )
        private set
    fun changeErrorVisible(value: Boolean) { errorVisible = value }

    val name = TextFieldState("")
    var date by mutableStateOf("Дата рождения*")
        private set

    fun onDateSelected(millis: Long) {
        val formatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        date = formatter.format(Date(millis))
    }

    val mail = TextFieldState("")
    val phone = TextFieldState("")
    val registerPassword = TextFieldState("")

    var isAgreeUserAgreement by mutableStateOf(false)
        private set
    fun changeAgreeUserAgreement(value: Boolean) { isAgreeUserAgreement = value }

    suspend fun createUser(): Long {
        val newUser = UserRegistrationData(
            name = name.text.toString().trim(),
            dateOfBirth = date,
            mail = mail.text.toString().trim(),
            phone = phone.text.toString(),
            password = registerPassword.text.toString().trim()
        )

        return userRepository.createUser(newUser)
    }

    fun getUserAgreementUrl(): String { return authRepository.getUserAgreementUrl() }
}

sealed class AuthEvent {
    data class LaunchAuthIntent(val uri: Uri) : AuthEvent()
    object NavigateToMain : AuthEvent()
    object NavigateToInterest : AuthEvent()
}

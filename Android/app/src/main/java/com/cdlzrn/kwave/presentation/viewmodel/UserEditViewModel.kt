package com.cdlzrn.kwave.presentation.viewmodel

import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.text.input.TextFieldState
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.data.entity.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

enum class PhoneVerificationState {
    PHONE_INPUT,
    CODE_INPUT,
    VERIFIED
}

@RequiresApi(Build.VERSION_CODES.O)
class UserEditViewModel : ViewModel() {

    val name = TextFieldState("")
    val description = TextFieldState("")
    val nickName = TextFieldState("")
    val email = TextFieldState("")
    val phone = TextFieldState("+7")

    private val _dateOfBirth = MutableStateFlow(LocalDate.now())
    val dateOfBirth: StateFlow<LocalDate> = _dateOfBirth.asStateFlow()

    private val _avatarUri = MutableStateFlow<String?>(null)
    val avatarUri: StateFlow<String?> = _avatarUri.asStateFlow()

    private val _nickChangeAllowed = MutableStateFlow(true)
    val nickChangeAllowed: StateFlow<Boolean> = _nickChangeAllowed.asStateFlow()

    private val _phoneVerificationState = MutableStateFlow(PhoneVerificationState.PHONE_INPUT)
    val phoneVerificationState: StateFlow<PhoneVerificationState> = _phoneVerificationState.asStateFlow()

    private val _phoneError = MutableStateFlow<String?>(null)
    val phoneError: StateFlow<String?> = _phoneError.asStateFlow()

    private val _isArtist = MutableStateFlow(false)
    val isArtist: StateFlow<Boolean> = _isArtist.asStateFlow()

    private var currentEntity: UserEntity? = null
    private var savedFilePath: String? = null
    private var saveFileJob: Job? = null
    private var verifiedPhone: String? = null

    fun loadUser(userId: Long) {
        viewModelScope.launch {
            val entity = Graph.userRepository.getUserEntityById(userId) ?: return@launch
            currentEntity = entity
            _isArtist.value = entity.isArtist
            name.edit { replace(0, length, entity.name) }
            description.edit { replace(0, length, entity.description) }
            nickName.edit { replace(0, length, entity.nickName) }
            email.edit { replace(0, length, entity.mail ?: "") }
            val phoneDigits = entity.phone?.filter { it.isDigit() } ?: ""
            phone.edit { replace(0, length, formatPhoneForDisplay(phoneDigits).ifBlank { "7" }) }
            _dateOfBirth.value = entity.dateOfBirth
            _avatarUri.value = entity.avatarUri
            _phoneVerificationState.value = PhoneVerificationState.PHONE_INPUT
            _phoneError.value = null
            verifiedPhone = null
            savedFilePath = null
            saveFileJob = null

            updateNickChangeAllowed()
        }
    }

    private fun updateNickChangeAllowed() {
        val lastChange = currentEntity?.lastNickChangeDate ?: run {
            _nickChangeAllowed.value = true
            return
        }
        val daysSinceLastChange = (System.currentTimeMillis() - lastChange) / (1000 * 60 * 60 * 24)
        _nickChangeAllowed.value = daysSinceLastChange >= 60
    }

    fun clearPhoneError() {
        _phoneError.value = null
    }

    fun updatePhone(value: String) {
        if (_phoneVerificationState.value != PhoneVerificationState.PHONE_INPUT) return
        _phoneError.value = null
        phone.edit { replace(0, length, value) }
    }

    fun verifyPhoneFormat() {
        val phoneText = phone.text.toString()
        val digits = phoneText.filter { it.isDigit() }
        if (digits.length != 11) {
            _phoneError.value = "Введите номер полностью"
            return
        }
        val currentPhoneDigits = currentEntity?.phone?.filter { it.isDigit() } ?: ""
        if (digits == currentPhoneDigits) {
            _phoneError.value = "Номер уже используется"
            return
        }
        verifiedPhone = digits
        _phoneVerificationState.value = PhoneVerificationState.CODE_INPUT
        _phoneError.value = null
        phone.edit { replace(0, length, "") }
    }

    fun verifyCode(code: String) {
        if (code.length != 4 || code.any { !it.isDigit() }) {
            _phoneError.value = "Введите 4-значный код"
            return
        }
        if (code == "0000") {
            _phoneVerificationState.value = PhoneVerificationState.VERIFIED
            _phoneError.value = null
            phone.edit { replace(0, length, formatPhoneForDisplay(verifiedPhone ?: "")) }
        } else {
            _phoneError.value = "Неверный код"
        }
    }

    private fun formatPhoneForDisplay(digits: String): String {
        return if (digits.startsWith("7") && digits.length == 11) {
            val rest = digits.drop(1)
            "+7 (${rest.take(3)}) ${rest.substring(3, 6)}-${rest.substring(6, 8)}-${rest.drop(8)}"
        } else {
            digits
        }
    }

    fun updateDateOfBirth(value: LocalDate) { _dateOfBirth.value = value }

    fun handleImageUri(uri: Uri) {
        _avatarUri.value = uri.toString()
        saveFileJob?.cancel()
        saveFileJob = viewModelScope.launch {
            val path = withContext(Dispatchers.IO) {
                try {
                    val inputStream = Graph.context.contentResolver.openInputStream(uri)
                        ?: return@withContext null
                    val avatarDir = File(Graph.context.filesDir, "avatars")
                    avatarDir.mkdirs()
                    val file = File(avatarDir, "avatar_${System.currentTimeMillis()}.jpg")
                    file.outputStream().use { output ->
                        inputStream.copyTo(output)
                    }
                    inputStream.close()
                    file.absolutePath
                } catch (_: Exception) {
                    null
                }
            }
            savedFilePath = path
        }
    }

    fun save() {
        viewModelScope.launch {
            val entity = currentEntity ?: return@launch
            val now = System.currentTimeMillis()
            val nickText = nickName.text.toString()
            val nickChanged = entity.nickName != nickText

            saveFileJob?.join()

            val savedAvatarUri = if (savedFilePath != null) {
                savedFilePath
            } else {
                val current = _avatarUri.value
                if (current?.startsWith("content://") == true) {
                    withContext(Dispatchers.IO) {
                        try {
                            val uri = current.toUri()
                            val inputStream = Graph.context.contentResolver.openInputStream(uri)
                                ?: return@withContext entity.avatarUri
                            val avatarDir = File(Graph.context.filesDir, "avatars")
                            avatarDir.mkdirs()
                            val file = File(avatarDir, "avatar_${System.currentTimeMillis()}.jpg")
                            file.outputStream().use { output -> inputStream.copyTo(output) }
                            inputStream.close()
                            file.absolutePath
                        } catch (_: Exception) {
                            entity.avatarUri
                        }
                    }
                } else {
                    current
                }
            }
            savedFilePath = null
            saveFileJob = null
            _avatarUri.value = savedAvatarUri

            val savedPhone = when (_phoneVerificationState.value) {
                PhoneVerificationState.VERIFIED -> verifiedPhone
                else -> currentEntity?.phone?.filter { it.isDigit() }?.takeIf { it.startsWith("7") && it.length == 11 }
            }

            val updated = entity.copy(
                name = name.text.toString(),
                description = description.text.toString(),
                nickName = nickText.ifBlank { entity.nickName },
                mail = email.text.toString().ifBlank { null },
                phone = savedPhone,
                dateOfBirth = _dateOfBirth.value,
                avatarUri = savedAvatarUri,
                lastNickChangeDate = if (nickChanged) now else entity.lastNickChangeDate,
            )
            Graph.userRepository.updateUserEntity(updated)
            currentEntity = updated
            if (nickChanged) {
                _nickChangeAllowed.value = false
            }
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            val userId = Graph.authUserIdLong
            if (userId == -1L) return@launch
            Graph.userRepository.deleteUserById(userId)
            Graph.deleteUserId()
        }
    }
}

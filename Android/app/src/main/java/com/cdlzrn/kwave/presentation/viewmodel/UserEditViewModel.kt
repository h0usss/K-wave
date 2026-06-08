package com.cdlzrn.kwave.presentation.viewmodel

import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.text.input.TextFieldState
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

    private var currentEntity: UserEntity? = null
    private var savedFilePath: String? = null
    private var saveFileJob: Job? = null

    fun loadUser(userId: Long) {
        viewModelScope.launch {
            val entity = Graph.userRepository.getUserEntityById(userId) ?: return@launch
            currentEntity = entity
            name.edit { replace(0, length, entity.name) }
            description.edit { replace(0, length, entity.description) }
            nickName.edit { replace(0, length, entity.nickName ?: "") }
            email.edit { replace(0, length, entity.mail ?: "") }
            phone.edit { replace(0, length, entity.phone ?: "+7") }
            _dateOfBirth.value = entity.dateOfBirth
            _avatarUri.value = entity.avatarUri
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

    fun updatePhone(value: String) {
        val digits = value.filter { it.isDigit() }
        if (digits.startsWith("7")) {
            val formatted = buildString {
                append("+7")
                val rest = digits.drop(1).take(10)
                if (rest.isNotEmpty()) {
                    append(" (")
                    append(rest.take(3))
                    if (rest.length > 3) {
                        append(") ")
                        append(rest.substring(3, minOf(6, rest.length)))
                        if (rest.length > 6) {
                            append("-")
                            append(rest.substring(6, minOf(8, rest.length)))
                            if (rest.length > 8) {
                                append("-")
                                append(rest.substring(8, minOf(10, rest.length)))
                            }
                        }
                    }
                }
            }
            if (formatted.length <= 18) {
                phone.edit { replace(0, length, formatted) }
            }
        } else if (digits.isEmpty()) {
            phone.edit { replace(0, length, "+7") }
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
                            val uri = Uri.parse(current)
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

            val updated = entity.copy(
                name = name.text.toString(),
                description = description.text.toString(),
                nickName = nickText.ifBlank { entity.nickName },
                mail = email.text.toString().ifBlank { null },
                phone = phone.text.toString().takeIf { it.length > 2 },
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

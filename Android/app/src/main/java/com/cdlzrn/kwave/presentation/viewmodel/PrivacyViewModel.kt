package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.data.entity.PrivacySettingsEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
class PrivacyViewModel : ViewModel() {

    private val dao = Graph.db.privacySettingsDao()
    private val userId = Graph.authUserIdLong

    private val _settingsMap = MutableStateFlow<Map<String, String>>(emptyMap())
    val settingsMap: StateFlow<Map<String, String>> = _settingsMap.asStateFlow()

    private val settingToColumn: Map<String, (PrivacySettingsEntity, String) -> PrivacySettingsEntity> = mapOf(
        "Номер телефона" to { e, v -> e.copy(phoneVisibility = v) },
        "Фото профиля" to { e, v -> e.copy(photoVisibility = v) },
        "Описание профиля" to { e, v -> e.copy(descriptionVisibility = v) },
        "День рождения" to { e, v -> e.copy(birthdayVisibility = v) },
        "Личные сообщения" to { e, v -> e.copy(messagesVisibility = v) },
        "Приглашения в чаты" to { e, v -> e.copy(chatInvitesVisibility = v) },
        "Пересылка сообщений" to { e, v -> e.copy(messageForwardingVisibility = v) },
        "Сохраненное" to { e, v -> e.copy(savedVisibility = v) },
        "Мои посты" to { e, v -> e.copy(postsVisibility = v) },
        "Репост моих постов" to { e, v -> e.copy(repostVisibility = v) }
    )

    private val entityToMap: (PrivacySettingsEntity) -> Map<String, String> = { e ->
        mapOf(
            "Номер телефона" to e.phoneVisibility,
            "Фото профиля" to e.photoVisibility,
            "Описание профиля" to e.descriptionVisibility,
            "День рождения" to e.birthdayVisibility,
            "Личные сообщения" to e.messagesVisibility,
            "Приглашения в чаты" to e.chatInvitesVisibility,
            "Пересылка сообщений" to e.messageForwardingVisibility,
            "Сохраненное" to e.savedVisibility,
            "Мои посты" to e.postsVisibility,
            "Репост моих постов" to e.repostVisibility
        )
    }

    private val allSettingNames = settingToColumn.keys.toList()

    init {
        viewModelScope.launch {
            dao.getByUserId(userId).collect { entity ->
                _settingsMap.value = if (entity != null) {
                    entityToMap(entity)
                } else {
                    allSettingNames.associateWith { "Все" }
                }
            }
        }
    }

    fun getSettingValue(settingName: String): String {
        return _settingsMap.value[settingName] ?: "Все"
    }

    fun updateSetting(settingName: String, value: String) {
        val updater = settingToColumn[settingName] ?: return
        viewModelScope.launch {
            val current = dao.getByUserIdOnce(userId)
            val entity = current?.let { updater(it, value) }
                ?: PrivacySettingsEntity(userId = userId).let { updater(it, value) }
            dao.upsert(entity)
        }
    }
}

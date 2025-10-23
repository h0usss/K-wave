package com.cdlzrn.kwave

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import com.cdlzrn.kwave.data.dataStore.SessionManager
import com.cdlzrn.kwave.data.database.AppDataBase
import com.cdlzrn.kwave.data.repository.AuthRepository
import com.cdlzrn.kwave.data.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

@RequiresApi(Build.VERSION_CODES.O)
object Graph {
    val applicationScope = CoroutineScope(SupervisorJob())

    lateinit var db: AppDataBase
        private set
    lateinit var session: SessionManager
        private set

    val authRepository by lazy {
        AuthRepository(
            userDao = db.userDao()
        )
    }
    val userRepository by lazy {
        UserRepository(
            userDao = db.userDao(),
            followDao = db.followDao(),
        )
    }

    var authUserIdFlow = MutableStateFlow(-1L)
        private set

    val authUserIdLong: Long
        get() = authUserIdFlow.value


    private fun getAuthUserIdFlowInternal(): Flow<Long> {
        return session.userId
            .map { userIdValue ->
                userIdValue?.toLongOrNull() ?: 0L
            }
            .onEach { id ->
                authUserIdFlow.value = id
            }
    }

    suspend fun saveUserId(userId: Long) {
        if (!::session.isInitialized) {
            throw IllegalStateException("Graph must be initialized via provide() before calling saveUserId.")
        }
        session.saveUserId(userId)
        authUserIdFlow.value = userId
    }

    fun provide(context: Context){
        db = AppDataBase.getDataBase(context, applicationScope)
        session = SessionManager().init(context.applicationContext)
    }
}
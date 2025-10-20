package com.cdlzrn.kwave.data.repository

import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.net.toUri
import com.cdlzrn.kwave.data.dao.UserDao
import com.cdlzrn.kwave.data.mapper.toUserEntity
import com.cdlzrn.kwave.data.model.UserRegistrationData
import org.mindrot.jbcrypt.BCrypt

@RequiresApi(Build.VERSION_CODES.O)
class AuthRepository(
    private val userDao: UserDao
) {

    suspend fun createUser(newUser: UserRegistrationData){
        val user = toUserEntity(newUser)
        userDao.create(user)
    }

    fun getGoogleAuthUri(): Uri = "https://www.youtube.com/watch?v=dQw4w9WgXcQ".toUri()
    fun getAppleAuthUri(): Uri = "https://www.youtube.com/watch?v=dQw4w9WgXcQ".toUri()
    fun getUserAgreementUrl(): String = "https://www.youtube.com/watch?v=dQw4w9WgXcQ"

    suspend fun isCorrectUserData(login: String, password: String): Boolean{
        val user =
            userDao.getUserByEmail(login)
            ?: userDao.getUserByPhone(login)
            ?: userDao.getUserByNickName(login)
        if (user == null) return false

        return BCrypt.checkpw(password, user.passwordHash)
    }
}
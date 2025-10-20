package com.cdlzrn.kwave

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import com.cdlzrn.kwave.data.database.AppDataBase
import com.cdlzrn.kwave.data.repository.AuthRepository

@RequiresApi(Build.VERSION_CODES.O)
object Graph {
    lateinit var db: AppDataBase
        private set


    val authRepository by lazy {
        AuthRepository(
            userDao = db.userDao()
        )
    }

    fun provide(context: Context){
        db = AppDataBase.getDataBase(context)
    }
}
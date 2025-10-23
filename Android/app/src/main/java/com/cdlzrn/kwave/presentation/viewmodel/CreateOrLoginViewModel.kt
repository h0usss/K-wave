package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.data.repository.UserRepository
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
class CreateOrLoginViewModel(
    private val userRepository: UserRepository = Graph.userRepository
): ViewModel() {

    fun fillDataBase() {
        viewModelScope.launch {
            userRepository.getUserById(0L)
        }
    }
}
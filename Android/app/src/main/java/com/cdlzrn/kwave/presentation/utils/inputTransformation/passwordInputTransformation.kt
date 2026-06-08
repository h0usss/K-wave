package com.cdlzrn.kwave.presentation.utils.inputTransformation

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.text.input.insert

fun passwordInputTransformation(): InputTransformation {
    val badList = listOf(':', ';', ' ', '\"', '\'')
    return InputTransformation {
        val ans = this.toString().filter { it !in badList }
        if (ans.length < length) {
            delete(0, length)
            insert(0, ans)
        }
    }
}


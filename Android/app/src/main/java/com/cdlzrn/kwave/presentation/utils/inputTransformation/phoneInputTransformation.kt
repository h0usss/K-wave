package com.cdlzrn.kwave.presentation.utils.inputTransformation

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.text.input.insert

fun phoneInputTransformation(): InputTransformation {
    return InputTransformation {
        var digitsOnly = this.toString().filter { it.isDigit() }

        if (digitsOnly.isEmpty()) {
            if (this.length > 0) {
                delete(0, length)
            }
            return@InputTransformation
        }

        if (!digitsOnly.startsWith("7")) {
            digitsOnly = "7$digitsOnly"
        }

        if (digitsOnly.length > 11) {
            digitsOnly = digitsOnly.take(11)
        }

        val formatted = buildString {
            append("+7")
            if (digitsOnly.length > 1) {
                val rest = digitsOnly.drop(1)
                if (rest.length <= 3) {
                    append(" ($rest")
                } else if (rest.length <= 6) {
                    append(" (${rest.take(3)}) ${rest.drop(3)}")
                } else if (rest.length <= 8) {
                    append(" (${rest.take(3)}) ${rest.substring(3, 6)}-${rest.drop(6)}")
                } else {
                    append(" (${rest.take(3)}) ${rest.substring(3, 6)}-${rest.substring(6, 8)}-${rest.drop(8)}")
                }
            }
        }

        if (this.toString() != formatted) {
            delete(0, length)
            insert(0, formatted)
        }
    }
}
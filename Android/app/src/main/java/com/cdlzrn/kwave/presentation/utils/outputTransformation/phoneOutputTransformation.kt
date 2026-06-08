package com.cdlzrn.kwave.presentation.utils.outputTransformation

import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.insert

fun phoneOutputTransformation(): OutputTransformation {
    return OutputTransformation {
        if (length > 0) insert(0, "+7")
    }
}
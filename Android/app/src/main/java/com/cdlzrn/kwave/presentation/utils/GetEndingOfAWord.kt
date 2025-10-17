package com.cdlzrn.kwave.presentation.utils

fun GetEndingOfAWord(num: Int): String{
    val lastNum = num % 10

    if (num in 11..14) return "ов"

    return when(lastNum){
        1 -> ""
        in 2..4 -> "а"
        else -> "ов"
    }
}

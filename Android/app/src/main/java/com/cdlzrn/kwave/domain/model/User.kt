package com.cdlzrn.kwave.domain.model

import java.time.LocalDateTime

data class User(
    val id: Long,
    val name: String,
    val dateOfBirth: LocalDateTime,
    val mail: String,
    val phone: String,
)
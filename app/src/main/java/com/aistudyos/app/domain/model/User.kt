package com.aistudyos.app.domain.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String?,
    val about: String?,
    val avatarUrl: String?
)
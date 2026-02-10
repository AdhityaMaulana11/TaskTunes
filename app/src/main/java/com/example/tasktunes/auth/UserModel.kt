package com.example.tasktunes.auth

data class UserModel(
    val email: String,
    val username: String,
    val password: String,
    val profileImagePath: String? = null
)
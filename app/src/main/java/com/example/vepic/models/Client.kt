package com.example.vepic.models

data class Client(
    val id: String = java.util.UUID.randomUUID().toString(),
    val fullName: String,
    val phone: String,
    val injuries: String = "",
    val goal: String = "",
    val wishes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
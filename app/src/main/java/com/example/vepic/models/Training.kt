package com.example.vepic.models

data class Training(
    val id: String = java.util.UUID.randomUUID().toString(),
    val clientId: String,
    val clientName: String = "",
    val date: Long,
    val type: String,
    val groupName: String = ""
)
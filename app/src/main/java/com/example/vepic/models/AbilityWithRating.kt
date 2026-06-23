package com.example.vepic.models

data class AbilityWithRating(
    val id: Int,
    val name: String,
    var rating: Int = 0  // 0 = не оценено, 1-5 = оценка
)
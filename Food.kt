package com.example.fooddeliveryapp.model

data class Food(
    val name: String,
    val price: String,
    val category: String = "All",
    val image: Int = 0
)

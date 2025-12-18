package com.example.firebasehomework

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Product(
    val name: String = "",
    val price: Double = 0.0,
    val stock: Int = 0
)


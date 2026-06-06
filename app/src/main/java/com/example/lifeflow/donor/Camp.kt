package com.example.lifeflow.donor

data class Camp(
    val bankName: String,
    val address: String,
    val time: String,
    val date: String,
    val status: String   // "URGENT" or "NORMAL"
)
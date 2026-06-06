package com.example.lifeflow.bank

data class InventoryModel(
    val bloodType: String,   // must match Firestore field
    val component: String,
    val units: Int
)
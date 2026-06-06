package com.example.lifeflow.bank

data class RequestItem(
    val origin: String,        // userId or name (from Firestore)
    val bloodGroup: String,    // maps from Firestore "bloodType"
    val urgency: String,       // computed (URGENT / NORMAL)
    val notifyCount: Int       // unitsRequired OR donor count
)
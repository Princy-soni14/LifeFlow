package com.example.lifeflow.bank

data class Transfer(
    val movement: String,   // From / To
    val direction: String,  // INBOUND / OUTBOUND
    val units: String,      // e.g. "4u A+ RBC"
    val status: String,     // APPROVED / PENDING / REJECTED
    val time: String        // formatted time
)
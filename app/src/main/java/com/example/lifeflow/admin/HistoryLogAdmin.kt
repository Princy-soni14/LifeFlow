package com.example.lifeflow.admin

data class HistoryLogAdmin(
    val entryClass: String,    // e.g. STOCK, TRANSFER
    val subClass: String,      // e.g. PROCESS, APPROVED
    val description: String,   // main description
    val auth: String,          // user / system info
    val timestamp: String      // formatted time
)
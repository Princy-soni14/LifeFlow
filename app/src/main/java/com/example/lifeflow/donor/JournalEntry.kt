package com.example.lifeflow.donor

data class JournalEntry(
    val date: String,
    val activity: String,
    val sourceHub: String,
    val load: String
)
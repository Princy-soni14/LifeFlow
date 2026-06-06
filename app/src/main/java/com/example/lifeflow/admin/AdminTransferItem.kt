package com.example.lifeflow.admin

data class AdminTransferItem(
    val from: String,
    val to: String,
    val payload: String,
    val initiator: String,
    val status: String
)
package com.example.lifeflow.bank

data class InventoryCardItem(
    val bloodGroup: String,   // e.g. "A+", "B-", "O+"
    var wholeBlood: Int,
    var rbc: Int,
    var platelet: Int,
    var plasma: Int
) {
    val total: Int
        get() = wholeBlood + rbc + platelet + plasma
}
package com.example.lostfound

// One lost or found item. Every item uses the same picture (R.drawable.item_picture).
data class Item(
    val id: String,
    val title: String,
    val phone: String,
    val location: String,
    val isReturned: Boolean = false
)

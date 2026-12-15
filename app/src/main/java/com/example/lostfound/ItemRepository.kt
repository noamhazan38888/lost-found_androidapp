package com.example.lostfound

import androidx.compose.runtime.mutableStateListOf

// The in-memory "database". It is a singleton, so every Activity sees the same list.
// The data is lost when the app closes.
object ItemRepository {

    // A state list, so Compose redraws the screen when an item is added, changed or removed.
    val items = mutableStateListOf<Item>()

    fun findById(id: String): Item? {
        return items.find { it.id == id }
    }

    fun idExists(id: String): Boolean {
        return findById(id) != null
    }

    fun addItem(item: Item) {
        items.add(item)
    }

    // Replaces the item that has originalId with updatedItem (which may have a new id).
    fun updateItem(originalId: String, updatedItem: Item) {
        val index = items.indexOfFirst { it.id == originalId }
        if (index != -1) {
            items[index] = updatedItem
        }
    }

    fun deleteItem(id: String) {
        items.removeAll { it.id == id }
    }

    fun toggleReturned(id: String) {
        val index = items.indexOfFirst { it.id == id }
        if (index != -1) {
            val item = items[index]
            items[index] = item.copy(isReturned = !item.isReturned)
        }
    }
}

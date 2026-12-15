package com.example.lostfound

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

class EditItemActivity : ComponentActivity() {

    companion object {
        const val EXTRA_ITEM_ID = "item_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // The ORIGINAL id. We use it to find the item, even if the user changes the id.
        val originalId = intent.getStringExtra(EXTRA_ITEM_ID) ?: ""
        val item = ItemRepository.findById(originalId)
        if (item == null) {
            finish()
            return
        }

        setContent {
            MaterialTheme {
                EditItemScreen(
                    originalId = originalId,
                    item = item,
                    onSaved = { newId -> openDetailsAfterSave(newId) },
                    onDeleted = { openListAfterDelete() },
                    // Cancel: close without saving, the model is not changed.
                    onCancel = { finish() }
                )
            }
        }
    }

    // CLEAR_TOP closes the old details screen (which still has the old id)
    // and opens a new one with the new id.
    private fun openDetailsAfterSave(newId: String) {
        val intent = Intent(this, ItemDetailsActivity::class.java)
        intent.putExtra(ItemDetailsActivity.EXTRA_ITEM_ID, newId)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }

    // The item is gone, so close the details screen too and go back to the list.
    private fun openListAfterDelete() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }
}

@Composable
fun EditItemScreen(
    originalId: String,
    item: Item,
    onSaved: (String) -> Unit,
    onDeleted: () -> Unit,
    onCancel: () -> Unit
) {
    // The fields start with the current values of the item.
    // rememberSaveable keeps what the user typed when the screen is rotated.
    var title by rememberSaveable { mutableStateOf(item.title) }
    var id by rememberSaveable { mutableStateOf(item.id) }
    var phone by rememberSaveable { mutableStateOf(item.phone) }
    var location by rememberSaveable { mutableStateOf(item.location) }
    var isReturned by rememberSaveable { mutableStateOf(item.isReturned) }
    var errorText by rememberSaveable { mutableStateOf("") }

    val emptyIdError = stringResource(R.string.error_empty_id)
    val idUsedError = stringResource(R.string.error_id_used)
    val emptyTitleError = stringResource(R.string.error_empty_title)

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                // Scroll, so the buttons can still be reached in landscape.
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(R.string.edit_title),
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.title_field)) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = id,
                onValueChange = { id = it },
                label = { Text(stringResource(R.string.id_field)) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(stringResource(R.string.phone_field)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text(stringResource(R.string.location_field)) },
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isReturned, onCheckedChange = { isReturned = it })
                Text(text = stringResource(R.string.returned_label))
            }

            if (errorText.isNotEmpty()) {
                Text(text = errorText, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.size(16.dp))
            Row {
                Button(onClick = {
                    val newId = id.trim()
                    if (newId.isEmpty()) {
                        errorText = emptyIdError
                    } else if (newId != originalId && ItemRepository.idExists(newId)) {
                        // Keeping the same id is fine. A different id must not belong to another item.
                        errorText = idUsedError
                    } else if (title.trim().isEmpty()) {
                        errorText = emptyTitleError
                    } else {
                        val updatedItem = Item(
                            id = newId,
                            title = title.trim(),
                            phone = phone.trim(),
                            location = location.trim(),
                            isReturned = isReturned
                        )
                        ItemRepository.updateItem(originalId, updatedItem)
                        onSaved(newId)
                    }
                }) {
                    Text(text = stringResource(R.string.save_button))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onCancel) {
                    Text(text = stringResource(R.string.cancel_button))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        ItemRepository.deleteItem(originalId)
                        onDeleted()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = stringResource(R.string.delete_button))
                }
            }
        }
    }
}

package com.example.lostfound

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

class NewItemActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                NewItemScreen(
                    // After saving, close this screen and go back to the list.
                    onSaved = { finish() },
                    // Back: close without saving, the model is not changed.
                    onBackClick = { finish() }
                )
            }
        }
    }
}

@Composable
fun NewItemScreen(onSaved: () -> Unit, onBackClick: () -> Unit) {
    // rememberSaveable keeps what the user typed when the screen is rotated.
    var title by rememberSaveable { mutableStateOf("") }
    var id by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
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
                text = stringResource(R.string.new_item_title),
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

            if (errorText.isNotEmpty()) {
                Text(text = errorText, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.size(16.dp))
            Row {
                Button(onClick = {
                    val newId = id.trim()
                    if (newId.isEmpty()) {
                        errorText = emptyIdError
                    } else if (ItemRepository.idExists(newId)) {
                        errorText = idUsedError
                    } else if (title.trim().isEmpty()) {
                        errorText = emptyTitleError
                    } else {
                        ItemRepository.addItem(
                            Item(
                                id = newId,
                                title = title.trim(),
                                phone = phone.trim(),
                                location = location.trim()
                            )
                        )
                        onSaved()
                    }
                }) {
                    Text(text = stringResource(R.string.save_button))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onBackClick) {
                    Text(text = stringResource(R.string.back_button))
                }
            }
        }
    }
}

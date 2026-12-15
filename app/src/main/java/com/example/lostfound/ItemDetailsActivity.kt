package com.example.lostfound

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

class ItemDetailsActivity : ComponentActivity() {

    companion object {
        const val EXTRA_ITEM_ID = "item_id"
    }

    private var itemId = ""

    // True while the edit screen is opening, so a fast double tap does not open it twice.
    private var isOpening = false

    // The item shown on screen. It is loaded again in onResume.
    private var item by mutableStateOf<Item?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        itemId = intent.getStringExtra(EXTRA_ITEM_ID) ?: ""
        setContent {
            MaterialTheme {
                ItemDetailsScreen(
                    item = item,
                    onEditClick = { openEdit() },
                    onBackClick = { finish() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isOpening = false
        // Reload from the model, so we show the current data after an edit.
        item = ItemRepository.findById(itemId)
    }

    private fun openEdit() {
        if (isOpening) return
        isOpening = true
        val intent = Intent(this, EditItemActivity::class.java)
        intent.putExtra(EditItemActivity.EXTRA_ITEM_ID, itemId)
        startActivity(intent)
    }
}

@Composable
fun ItemDetailsScreen(item: Item?, onEditClick: () -> Unit, onBackClick: () -> Unit) {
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
                text = stringResource(R.string.details_title),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.size(8.dp))

            if (item == null) {
                Text(text = stringResource(R.string.item_not_found))
            } else {
                Image(
                    painter = painterResource(R.drawable.item_picture),
                    contentDescription = stringResource(R.string.item_picture_description),
                    modifier = Modifier.size(120.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(text = stringResource(R.string.details_title_value, item.title))
                Text(text = stringResource(R.string.details_id_value, item.id))
                Text(text = stringResource(R.string.details_phone_value, item.phone))
                Text(text = stringResource(R.string.details_location_value, item.location))
                if (item.isReturned) {
                    Text(text = stringResource(R.string.details_status_returned))
                } else {
                    Text(text = stringResource(R.string.details_status_not_returned))
                }
            }

            Spacer(modifier = Modifier.size(16.dp))
            Row {
                // Back is always shown, so the user can leave even if the item was not found.
                Button(onClick = onBackClick) {
                    Text(text = stringResource(R.string.back_button))
                }
                if (item != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = onEditClick) {
                        Text(text = stringResource(R.string.edit_button))
                    }
                }
            }
        }
    }
}

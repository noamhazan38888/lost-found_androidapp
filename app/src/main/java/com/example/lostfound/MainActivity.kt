package com.example.lostfound

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    // True while a screen is opening, so a fast double tap does not open it twice.
    private var isOpening = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                ItemsListScreen(
                    onItemClick = { item -> openDetails(item.id) },
                    onNewItemClick = { openNewItem() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // We are back on this screen, so taps may open screens again.
        isOpening = false
    }

    private fun openDetails(itemId: String) {
        if (isOpening) return
        isOpening = true
        val intent = Intent(this, ItemDetailsActivity::class.java)
        intent.putExtra(ItemDetailsActivity.EXTRA_ITEM_ID, itemId)
        startActivity(intent)
    }

    private fun openNewItem() {
        if (isOpening) return
        isOpening = true
        startActivity(Intent(this, NewItemActivity::class.java))
    }
}

@Composable
fun ItemsListScreen(onItemClick: (Item) -> Unit, onNewItemClick: () -> Unit) {
    // ItemRepository.items is a state list, so this screen always shows the current data,
    // also after we come back from another screen.
    val items = ItemRepository.items

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.items_title),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.size(8.dp))
            Button(onClick = onNewItemClick) {
                Text(text = stringResource(R.string.new_item_button))
            }
            Spacer(modifier = Modifier.size(8.dp))

            if (items.isEmpty()) {
                Text(text = stringResource(R.string.no_items))
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(items, key = { it.id }) { item ->
                    ItemRow(
                        item = item,
                        onClick = { onItemClick(item) },
                        onReturnedClick = { ItemRepository.toggleReturned(item.id) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun ItemRow(item: Item, onClick: () -> Unit, onReturnedClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.item_picture),
            contentDescription = stringResource(R.string.item_picture_description),
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.title, style = MaterialTheme.typography.titleMedium)
            Text(text = stringResource(R.string.item_id_label, item.id))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Checkbox(
                checked = item.isReturned,
                onCheckedChange = { onReturnedClick() }
            )
            Text(
                text = stringResource(R.string.returned_label),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

package com.example.web.newui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.web.data.*
import kotlinx.serialization.json.JsonObject
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.*


@Composable
fun BooksScreen(viewModel: BooksViewModel) {
    val state = viewModel.state.collectAsState().value
    val currentQuery by viewModel.query.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // Search row (text field + Search + Clear)
        var text by remember { mutableStateOf(currentQuery) }

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Search books") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors()
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.searchBooks(text) },
                modifier = Modifier.weight(1f)
            ) { Text("Search") }

            OutlinedButton(
                onClick = {
                    text = ""                 // clear field
                    viewModel.clearSearch()   // reload all books (*)
                },
                modifier = Modifier.weight(1f)
            ) { Text("Clear") }
        }

        Spacer(Modifier.height(8.dp))

        // Content area – give it the rest of the height so the list scrolls
        Box(Modifier.weight(1f)) {
            when (state) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Error: ${state.message}")
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { viewModel.searchBooks(text) }) { Text("Retry") }
                    }
                }
                is UiState.Success -> BookList(state.data) // your working LazyColumn
            }
        }
    }
}

@Composable
private fun BookList(response: FinnaResponse) {
    // ✅ The LazyColumn should be the root scrollable layout
    LazyColumn(
        modifier = Modifier
            .fillMaxSize(), // fills screen, so scrolling works
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            items = response.records,
            key = { (it as? JsonObject)?.idOrNull() ?: it.hashCode() }
        ) { rec ->
            val obj = rec as JsonObject
            val title = obj.titleOrNull() ?: "(no title)"
            val authors = obj.authorNames().joinToString(", ")
            val year = obj.yearOrNull()
            val publisher = obj.publisherOrNull()
            val summary = obj.summaryOrNull()
            val thumb = obj.thumbUrlOrNull()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    if (thumb != null) {
                        AsyncImage(
                            model = thumb,
                            contentDescription = null,
                            modifier = Modifier
                                .size(64.dp)
                                .padding(end = 12.dp)
                        )
                    }

                    // ✅ Column for text only, not another BookList
                    Column(Modifier.weight(1f)) {
                        // Title
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Authors
                        if (authors.isNotBlank()) {
                            Text(
                                text = authors,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Year • Publisher
                        val yearPublisher =
                            listOfNotNull(year, publisher).joinToString(" • ")
                        if (yearPublisher.isNotBlank()) {
                            Text(
                                text = yearPublisher,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Summary
                        if (!summary.isNullOrBlank()) {
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

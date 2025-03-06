package com.mahmood.documentopenerapp.presentation.viewer_screens.JsonViewerScreen

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

class JsonUriLoader(private val context: Context) {
    suspend fun loadJsonFromUri(uri: Uri): String = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.lineSequence().joinToString("\n")
                }
            } ?: throw Exception("Failed to open input stream for URI: $uri")
        } catch (e: Exception) {
            throw Exception("Error loading JSON from URI: ${e.message}")
        }
    }
}

// Composable UI components
@Composable
fun JsonViewerWidget(
    mainList: List<JsonItem>,
    searchText: String,
    modifier: Modifier = Modifier
) {
    val horizontalScrollState = rememberScrollState()

    Column {
        LazyColumn(
            modifier = modifier
                .horizontalScroll(horizontalScrollState)
                .fillMaxWidth()
        ) {
            items(mainList, key = { it.hashCode() }) {
                JsonItemWidget(
                    item = it,
                    searchText = searchText,
                    onToggleExpand = { it.toggleExpanded() }
                )
            }
        }
    }
}

@Composable
private fun JsonItemWidget(item: JsonItem, searchText: String, onToggleExpand: (JsonItem) -> Unit) {
    Row(
        modifier = Modifier.defaultMinSize(minHeight = 32.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HighlightedText(text = item.textLeft.toString(), searchText = searchText)
        if (item.showButton) {
            val rotation by animateFloatAsState(if (item.expanded) 0f else -90f)
            Icon(
                imageVector = Icons.Outlined.ArrowDropDown,
                contentDescription = "expand",
                tint = Color(0xFF00B0FF),
                modifier = Modifier
                    .rotate(rotation)
                    .size(32.dp)
                    .clickable { onToggleExpand(item) }
            )
        }
        HighlightedText(text = item.textRight.toString(), searchText = searchText)
    }
}

@Composable
fun HighlightedText(text: String, searchText: String) {
    if (searchText.isEmpty() || !text.contains(searchText, ignoreCase = true)) {
        Text(text)
    } else {
        val startIndex = text.indexOf(searchText, ignoreCase = true)
        val endIndex = startIndex + searchText.length

        val annotatedString = buildAnnotatedString {
            append(text.substring(0, startIndex)) // Before highlight
            withStyle(style = SpanStyle(background = Color.Yellow, color = Color.Black)) {
                append(text.substring(startIndex, endIndex)) // Highlighted part
            }
            append(text.substring(endIndex)) // After highlight
        }
        Text(annotatedString)
    }
}


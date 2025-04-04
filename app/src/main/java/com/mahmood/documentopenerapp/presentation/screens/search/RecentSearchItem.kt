package com.mahmood.documentopenerapp.presentation.screens.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.domain.model.FileInfo

@Composable
fun RecentSearchItem(
    query: String,
    onSearchClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSearchClick() }
            .padding( vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { onSearchClick() }) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = "Search again",
                tint = Color(0xFF374151),
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = query,
            modifier = Modifier.weight(1f),
            fontSize = 19.sp,
            color = Color(0xFF161E2E)
        )

        IconButton(onClick = { onDeleteClick() }) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = "Delete",
                tint = Color(0xFF374151),
                modifier = Modifier.size(24.dp)

            )
        }
    }
}


// Component for search result items
@Composable
fun SearchResultItem(
    fileInfo: FileInfo,
    onClick: () -> Unit
) {
    val fileIcon = when (fileInfo.mimeType) {
        "application/pdf" -> R.drawable.pdf_files_doc
        "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> R.drawable.docx_files_doc
        "application/vnd.ms-powerpoint", "application/vnd.openxmlformats-officedocument.presentationml.presentation" -> R.drawable.ppt_files_doc
        "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" -> R.drawable.xls_files_docs
        "text/plain" -> R.drawable.txt_files_doc
        "image/jpeg", "image/png", "image/webp" -> R.drawable.img_to_pdf_tool
        "image/gif" -> R.drawable.gif_files_doc
        "application/json" -> R.drawable.json_files_doc
        "video/mp4" -> R.drawable.video_files_doc
        else -> R.drawable.all_files_doc
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(fileIcon),
            contentDescription = "File Icon",
            modifier = Modifier
                .width(40.dp)
                .height(50.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = fileInfo.name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
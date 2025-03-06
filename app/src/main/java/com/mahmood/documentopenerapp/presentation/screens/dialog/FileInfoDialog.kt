package com.mahmood.documentopenerapp.presentation.screens.dialog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmood.documentopenerapp.domain.model.FileInfo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileInfoScreen(
    fileInfo: FileInfo,
    onDismiss: () -> Unit,
    updateLastViewed: (String) -> Unit
) {
    // Update last viewed time when this composable loads
    LaunchedEffect(Unit) {
        updateLastViewed(fileInfo.uri.toString())
    }

    BasicAlertDialog(
        onDismissRequest = { onDismiss() }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                ,
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
            ) {
                Text(
                    text = "Info",
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color(0xFF1C1E21)
                )
                Spacer(modifier = Modifier.height(16.dp))

                InfoRow(label = "Name", value = fileInfo.name)
                InfoRow(label = "Path", value = fileInfo.path ?: fileInfo.uri.toString())
                InfoRow(label = "Size", value = buildString {
                    val sizeInBytes = fileInfo.size
                    if (sizeInBytes > 1024 * 1024) {  // If size is greater than 1MB
                        append(String.format("%.2f", sizeInBytes / (1024.0 * 1024.0)))
                        append(" MB")
                    } else {  // Size is less than 1MB
                        append(String.format("%.2f", sizeInBytes / 1024.0))
                        append(" KB")
                    }
                })
                InfoRow(
                    label = "Last Modified", value = SimpleDateFormat(
                        "dd/MM/yy HH:mm",
                        Locale.getDefault()
                    ).format(Date(fileInfo.lastModified))
                )
                InfoRow(label = "Last Viewed", value = fileInfo.lastViewed?.let {
                    SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault()).format(Date(it))
                } ?: "Never")

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { onDismiss() },
                    modifier = Modifier
                        .fillMaxWidth()
                        ,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0554B9))
                ) {
                    Text("OK", color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                        )
                }
            }
        }
    }
}


@Composable
fun InfoRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF4B4B4B)
        )
        Text(
            text = value,
            fontSize = 12.sp,

            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF000000)
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

//@Preview(showBackground = true)
//@Composable
//fun FileInfoScreenPreview() {
//    MaterialTheme {
//        FileInfoScreen()
//    }
//}
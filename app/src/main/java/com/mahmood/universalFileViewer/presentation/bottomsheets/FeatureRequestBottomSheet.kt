package com.mahmood.universalFileViewer.presentation.bottomsheets

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.mahmood.universalFileViewer.R

// Import vector asset resources

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureRequestModalBottomSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit
) {
    if (isVisible) {
        val sheetState = rememberModalBottomSheetState()
        val scope = rememberCoroutineScope()

        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = Color.White,
        ) {
            FeatureRequestScreen(
                onLaterClick = {
                    scope.launch {
                        sheetState.hide()
                        onDismiss()
                    }
                },
                onSubmitClick = {
                    // Handle submit action
                    scope.launch {
                        sheetState.hide()
                        onDismiss()
                    }
                }
            )
        }
    }
}

@Composable
fun FeatureRequestScreen(
    onLaterClick: () -> Unit = {},
    onSubmitClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()

            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top "Later" button
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopEnd
        ) {
            Text(
                text = "Later",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0x924B4B4B),
                modifier = Modifier.clickable { onLaterClick() },
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Image
        Image(
            painter = painterResource(id = R.drawable.feature_request_image),
            contentDescription = "Feature Request Image",
            modifier = Modifier
                .width(292.dp)
                .height(252.dp)
                .padding(bottom = 16.dp),
        )

        // Title
        Text(
            text = "What other features do you want?",
            style = MaterialTheme.typography.headlineSmall,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Subtitle
        Text(
            text = "We'll be adding the features you want",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0x924B4B4B),
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Feature Buttons - Wrapping rows inside Box for centering
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally)
            ) {
                FeatureButton(text = "Merge", iconId = R.drawable.ic_edit)
                FeatureButton(text = "Create a new File", iconId = R.drawable.ic_edit)
            }
        }

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(26.dp, Alignment.CenterHorizontally)
            ) {
                FeatureButton(text = "Split", iconId = R.drawable.ic_edit)
                FeatureButton(text = "Word to PDF", iconId = R.drawable.ic_edit)
            }
        }

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally)
            ) {
                FeatureButton(text = "Edit Text", iconId = R.drawable.ic_edit)
                FeatureButton(text = "Others", iconId = R.drawable.ic_edit)
            }
        }

        // Submit Button
        Button(
            onClick = onSubmitClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0554B9)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = "Submit",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bottom padding to avoid content being cut off
    }
}


@Composable
fun FeatureButton(text: String, iconId: Int) {


    Card(
        modifier = Modifier
            .width(120.dp)
            .height(57.dp),
        elevation = CardDefaults.cardElevation(
            5.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        ) {

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp), // Optional padding for spacing
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(2.dp))
            Image(
                painter = painterResource(id = iconId),
                contentDescription = null,
            )
            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = text,
                fontSize = 16.sp,
                color = Color.Black,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

}

@Preview(showBackground = true)
@Composable
fun FeatureRequestScreenPreview() {
    MaterialTheme {
        FeatureRequestScreen()
    }
}
package com.mahmood.universalFileViewer.presentation.bottomsheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmood.universalFileViewer.R
import com.mahmood.universalFileViewer.domain.model.LanguageItem
import com.mahmood.universalFileViewer.domain.usecase.LocaleHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageBottomSheet(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentLangCode = remember { mutableStateOf(LocaleHelper.getLanguageCode(context)) }

    val languages = listOf(
        LanguageItem("id", "Indonesia", R.drawable.ic_indonesia),
        LanguageItem("en", "English", R.drawable.ic_us),
        LanguageItem("th", "Thailand", R.drawable.ic_thailand),
        LanguageItem("uk", "Ukraine", R.drawable.ic_ukraine),
        LanguageItem("zh", "Chinese", R.drawable.ic_chinese),
        LanguageItem("au", "Australia", R.drawable.ic_australia)
    )

    if (isVisible) {
        val sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true // This ensures the sheet opens fully
        )

        val scope = rememberCoroutineScope()
        val selectedLanguage = remember { mutableStateOf(languages.find { it.code == currentLangCode.value } ?: languages[0]) }

        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = Color.White,
        ) {
            LazyColumn(modifier = Modifier.padding(16.dp)) {
                items(languages) { language ->
                    LanguageBottomSheetRow(
                        isSelected = language.code == selectedLanguage.value.code,
                        item = language,
                        onClick = {
                            selectedLanguage.value = language
                        },
                    )
                }
            }
            Button(
                onClick = {
                    // Apply the selected language and recreate activity
                    scope.launch {
                        delay(300) // Short delay for smooth transition
                        onDismiss()

                        // Apply language change and restart the app
                        if (selectedLanguage.value.code != currentLangCode.value) {
                            LocaleHelper.applyLanguageAndRecreateApp(context, selectedLanguage.value.code)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFFFFF)),
                border = BorderStroke(width = 2.dp, color = Color(0xFF0554B9)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.submit),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0554B9),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

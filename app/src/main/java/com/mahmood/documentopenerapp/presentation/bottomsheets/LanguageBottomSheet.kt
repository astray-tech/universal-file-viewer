package com.mahmood.documentopenerapp.presentation.bottomsheets

import android.app.Activity
import android.content.Intent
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
import com.cherry.lib.doc.office.common.borders.Border
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.domain.model.LanguageItem
import com.mahmood.documentopenerapp.domain.usecase.LocaleHelper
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
        LanguageItem("id", R.string.language_indonesia, R.drawable.ic_indonesia),
        LanguageItem("en", R.string.language_english, R.drawable.ic_us),
        LanguageItem("th", R.string.language_thailand, R.drawable.ic_thailand),
        LanguageItem("uk", R.string.language_ukraine, R.drawable.ic_ukraine),
        LanguageItem("zh",R.string.chinese,R.drawable.ic_chinese),
        LanguageItem("au",R.string.australia,R.drawable.ic_australia)
    )

    if (isVisible) {
        val sheetState = rememberModalBottomSheetState()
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
                    // Apply the selected language
                    LocaleHelper.setLocale(context, selectedLanguage.value.code)

                    // Show a loading indicator

                    // Use a coroutine to delay the recreation slightly
                    scope.launch {
                        delay(300) // Short delay for smooth transition

                        onDismiss()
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

package com.mahmood.documentopenerapp.presentation.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.presentation.navigation.Screens
import com.mahmood.documentopenerapp.presentation.topbar.CenterAlignedTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(modifier: Modifier = Modifier,
                   navController: NavHostController
                   ) {
    var isDarkThemeEnabled by remember { mutableStateOf(true) }
    var keepScreenOn by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            CenterAlignedTopBar(
                title = "Settings"
            )
        },
        containerColor = Color(0xFFE7F3FF)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(scrollState)
        ) {
            Text(
                text = "General",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            )
            SettingsSection(

            ) {
                SettingsItem(
                    icon = R.drawable.ic_keep_screen_on,
                    text = "Keep screen on",
                    trailingContent = {
                        Image(painter = painterResource(
                            id = if (keepScreenOn) R.drawable.switch_on
                            else R.drawable.switch_off
                        ),
                            contentDescription = "",
                            modifier = Modifier.clickable {
                                keepScreenOn = !keepScreenOn
                            }
                        )

                    }
                )
                SettingsItem(icon = R.drawable.ic_scan_setting, text = "Scan settings",
                    onClick = {
                        navController.navigate(Screens.ScanSettings.route)
                    })
                SettingsItem(icon = R.drawable.ic_file_manager, text = "File Manager")
                SettingsItem(icon = R.drawable.ic_share_app, text = "Share App")
            }

            Text(
                text = "Display",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            )
            SettingsSection() {
                SettingsItem(
                    icon = R.drawable.ic_dark_mode,
                    text = "Dark Mode",
                    trailingContent = {
                        Image(painter = painterResource(
                            id = if (isDarkThemeEnabled) R.drawable.switch_on
                            else R.drawable.switch_off
                        ),
                            contentDescription = "",
                            modifier = Modifier.clickable {
                                isDarkThemeEnabled = !isDarkThemeEnabled
                            }
                        )
//                        Switch(
//                            checked = isDarkThemeEnabled,
//                            onCheckedChange = { isDarkThemeEnabled = it }
//                        )
                    }
                )
                SettingsItem(icon = R.drawable.ic_language, text = "Language")
            }
            Text(
                text = "Help",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            )
            SettingsSection(

            ) {
                SettingsItem(icon = R.drawable.ic_faq, text = "FAQ")
                SettingsItem(icon = R.drawable.ic_request_new_feature, text = "Request new feature")
                SettingsItem(icon = R.drawable.ic_about, text = "About")
            }
            Spacer(modifier = Modifier.height(58.dp))

        }
    }
}
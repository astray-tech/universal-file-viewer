package com.mahmood.universalFileViewer.presentation.screens.settings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.view.WindowManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mahmood.universalFileViewer.R
import com.mahmood.universalFileViewer.domain.usecase.shareApp
import com.mahmood.universalFileViewer.objects.OnboardingDataStore
import com.mahmood.universalFileViewer.presentation.bottomsheets.FeatureRequestModalBottomSheet
import com.mahmood.universalFileViewer.presentation.bottomsheets.LanguageBottomSheet
import com.mahmood.universalFileViewer.presentation.navigation.Screens
import kotlinx.coroutines.flow.first


fun Context.getActivity(): Activity? {
    var currentContext = this
    while (currentContext is ContextWrapper) {
        if (currentContext is Activity) {
            return currentContext
        }
        currentContext = currentContext.baseContext
    }
    return null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    isAdVisible: Boolean
) {

    val keep_screen_on = stringResource(R.string.keep_screen_on)
    val file_manager = stringResource(R.string.file_manager)
    val share_app = stringResource(R.string.share_app)
    val dark_mode = stringResource(R.string.dark_mode)
    val language = stringResource(R.string.language)
    val faq = stringResource(R.string.faq)
    val request_new_feature = stringResource(R.string.request_new_feature)
    val about = stringResource(R.string.about)
    val context = LocalContext.current
    val currentView = LocalView.current
    var showFeatureSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var isDarkThemeEnabled by remember { mutableStateOf(true) }
    var keepScreenOn by remember { mutableStateOf(false) }
    val general = stringResource(R.string.general)
    val display = stringResource(R.string.display)
    val help = stringResource(R.string.help)
    val scrollState = rememberScrollState()
    LaunchedEffect(Unit) {
        keepScreenOn = OnboardingDataStore.getKeepScreenOn(context).first()
    }

    LaunchedEffect(keepScreenOn) {
        val window = context.getActivity()?.window
        if (keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        OnboardingDataStore.setKeepScreenOn(context, keepScreenOn)
    }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFFFFFF)
                ),
                title = {
                    Text(
                        stringResource(R.string.settings),
                        fontSize = 24.sp,
                        color = Color.Black,
                    )
                },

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
                text = general,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
                color = Color.Black

            )
            SettingsSection(

            ) {
                SettingsItem(
                    icon = R.drawable.ic_keep_screen_on,
                    text = keep_screen_on,
                    trailingContent = {
                        Image(
                            painter = painterResource(
                                id = if (keepScreenOn) R.drawable.switch_on
                                else R.drawable.switch_off
                            ),
                            contentDescription = if (keepScreenOn) "Screen will stay on" else "Screen may turn off",
                            modifier = Modifier.clickable {
                                keepScreenOn = !keepScreenOn
                            }
                        )
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
//                SettingsItem(icon = R.drawable.ic_scan_setting, text = "Scan settings",
//                    onClick = {
//                        navController.navigate(Screens.ScanSettings.route)
//                    })
                SettingsItem(icon = R.drawable.ic_file_manager, text = file_manager, onClick = {
                    val intent = Intent(Intent.ACTION_GET_CONTENT)
                    intent.type = "*/*"  // For all file types
                    context.startActivity(Intent.createChooser(intent, "Choose File Manager"))
                })
                Spacer(modifier = Modifier.height(4.dp))

                SettingsItem(icon = R.drawable.ic_share_app, text = share_app, onClick = {
                    shareApp(context)
                })
            }

            Text(
                text = display,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
                color = Color.Black

            )
            SettingsSection() {
//                SettingsItem(
//                    icon = R.drawable.ic_dark_mode,
//                    text = dark_mode,
//                    trailingContent = {
//                        Image(painter = painterResource(
//                            id = if (isDarkThemeEnabled) R.drawable.switch_on
//                            else R.drawable.switch_off
//                        ),
//                            contentDescription = "",
//                            modifier = Modifier.clickable {
//                                isDarkThemeEnabled = !isDarkThemeEnabled
//                            }
//                        )
//
//                    }
//                )
                SettingsItem(icon = R.drawable.ic_language, text = language,
                    onClick = {
                        showLanguageSheet = true
                    }

                )
            }
            Text(
                text = help,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
                color = Color.Black
            )
            SettingsSection(

            ) {
                SettingsItem(icon = R.drawable.ic_faq, text = faq,
                    onClick = {
                        navController.navigate(Screens.FaqScreen.route)
                    }
                )
//                SettingsItem(
//                    icon = R.drawable.ic_request_new_feature,
//                    text = request_new_feature,
//                    onClick = {
//                        showFeatureSheet = true
//                    })
//                SettingsItem(icon = R.drawable.ic_about, text = about)
            }
//            Spacer(modifier = Modifier.height(if (isAdVisible) 58.dp else 58.dp))

        }
    }
    if (showFeatureSheet == true) {
        FeatureRequestModalBottomSheet(
            isVisible = true,
            onDismiss = {
                showFeatureSheet = false
            }
        )

    }
    if (showLanguageSheet == true) {
        LanguageBottomSheet(
            isVisible = true,
            onDismiss = {
                showLanguageSheet = false
            })
    }
}
package com.mahmood.universalFileViewer.presentation.screens.faq

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mahmood.universalFileViewer.R



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FAQScreen(navController: NavHostController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "FAQ", fontWeight = FontWeight.SemiBold,
                        fontSize = 28.sp,
                        color = Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back),
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Top App Bar


            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp)
            ) {
                item {
                    Text(
                        text = "File Editing and Viewing",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 24.sp,
                        color = Color(0xD34B4B4B),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                item {
                    ExpandableQuestionItem(
                        question = stringResource(R.string.faq_1),
                        answer = stringResource(R.string.faq_answer_1)
                    )
                }
                item {
                    ExpandableQuestionItem(
                        question = stringResource(R.string.faq_2),
                        answer = stringResource(R.string.faq_answer_2)
                    )
                }
                item {
                    ExpandableQuestionItem(
                        question = stringResource(R.string.faq_3),
                        answer = stringResource(R.string.faq_answer_3)
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "File Management",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 24.sp,
                        color = Color(0xD34B4B4B),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                item {
                    ExpandableQuestionItem(
                        question = stringResource(R.string.faq_4),
                        answer = stringResource(R.string.faq_answer_4)
                    )
                }
                item {
                    ExpandableQuestionItem(
                        question = stringResource(R.string.faq_5),
                        answer = stringResource(R.string.faq_answer_5)
                    )
                }
                item {
                    ExpandableQuestionItem(
                        question = stringResource(R.string.faq_6),
                        answer = stringResource(R.string.faq_answer_6)
                    )
                }
            }

            // Feedback Button
            Button(
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0554B9)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Feedback",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }

}


@Composable
fun ExpandableQuestionItem(question: String, answer: String) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(color = Color(0xFFE7F3FF), shape = RoundedCornerShape(8.dp)),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = question,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    color = Color.Black
                )
                Spacer(modifier = Modifier.width(16.dp))
                Icon(
                    painter = painterResource(id = R.drawable.arrow_down),
                    contentDescription = "Expand",
                    modifier = Modifier
                        .width(11.dp)
                        .height(19.dp)
                        .graphicsLayer {
                            rotationZ = if (expanded) 180f else 0f
                        },
                    tint = Color(0xFF1C1E21)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Text(
                    text = answer,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black
                )
            }
        }
    }
}




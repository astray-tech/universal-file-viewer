package com.mahmood.universalFileViewer.presentation.screens.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmood.universalFileViewer.R
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExitDialog(
    modifier: Modifier = Modifier, showDialog: MutableState<Boolean>, onConfirmExit: () -> Unit
) {


    if (showDialog.value) {

        BasicAlertDialog(
            onDismissRequest = {
                showDialog.value = false

            },
            modifier = modifier
                .clip(shape = RoundedCornerShape(16.dp))
                .background(color = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    stringResource(R.string.exit_text), style = TextStyle(
                        fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                )
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.width(16.dp))
                    OutlinedButton(
                        onClick = { showDialog.value = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White, contentColor = Color(0xFF0554B9)
                        ),
                        border = BorderStroke(1.dp, Color(0xFF0554B9)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Cancel", style = TextStyle(
                                fontSize = 20.sp, fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))

                    Button(
                        onClick = {
                            showDialog.value = false
                            onConfirmExit()
                        }, colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0554B9), contentColor = Color.White
                        ), shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f)

                    ) {
                        Text(
                            "Exit", style = TextStyle(
                                fontSize = 20.sp, fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))


                }
                Spacer(modifier = Modifier.height(20.dp))


            }
        }
    }
}
package com.mahmood.documentopenerapp.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmood.documentopenerapp.domain.model.HomeItem
import com.mahmood.documentopenerapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = Modifier
            .fillMaxSize().background(Color(0xFFFFFFFF))
            .padding(16.dp)
    ) {

        Spacer(modifier = Modifier.height(30.dp))
        // Search Bar
        OutlinedTextField(
            value = "",
            onValueChange = {},
            leadingIcon = {
                Icon(painter = painterResource(R.drawable.ic_search), contentDescription = "search")
            },
            trailingIcon = {
                Icon(painter = painterResource(R.drawable.ic_mic), contentDescription = "search")

            },
            placeholder = {
                Text("Search file, template, tool...",
                    color = Color(0xFF9CA1A7),
                    fontSize = 17.sp,
                    )
            },
            modifier = Modifier
                .fillMaxWidth()
                ,
            shape = RoundedCornerShape(30.dp),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = Color(0xFF232323),
                unfocusedBorderColor = Color(0xFFD7D9DC),
            )
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Document Section
        Text("Document",
            fontSize = 25.sp
            )
        Spacer(modifier = Modifier.height(16.dp))

        val documentItems = listOf(
            HomeItem("DOC", R.drawable.ic_doc),
            HomeItem("IMG", R.drawable.ic_img),
            HomeItem("PPT", R.drawable.ic_ppt),
            HomeItem("GIF", R.drawable.ic_gif),
            HomeItem("XLS", R.drawable.ic_xls),
            HomeItem("NOTE", R.drawable.ic_note),
            HomeItem("DOC", R.drawable.ic_code),
            HomeItem("TXT", R.drawable.ic_txt),
            HomeItem("TXT", R.drawable.ic_video),
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            items(documentItems.size) { index ->
                HomeItemCard(documentItems[index])
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Tools Section
        Text("Tools", fontSize = 25.sp)
        Spacer(modifier = Modifier.height(16.dp))

        val toolItems = listOf(
            HomeItem("IMG to PDF", R.drawable.ic_imgtopdf),
            HomeItem("Scan PDF", R.drawable.ic_scanpf),
            HomeItem("Edit DOC", R.drawable.ic_edtdoc),
            HomeItem("Add Text", R.drawable.ic_addtxt),
            HomeItem("IMG to PDF", R.drawable.ic_imgtopdf),
            HomeItem("Delete", R.drawable.ic_delete),
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(toolItems.size) { index ->
                HomeItemCard(toolItems[index])
            }
        }
    }
}
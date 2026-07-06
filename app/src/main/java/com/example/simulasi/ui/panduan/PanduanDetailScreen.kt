package com.example.simulasi.ui.panduan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.simulasi.ui.theme.GreyCardLight
import com.example.simulasi.ui.theme.GreyText
import com.example.simulasi.ui.theme.HeaderGradient

@Composable
fun PanduanDetailScreen(
    navController: NavHostController,
    category: String,
    title: String,
    viewModel: PanduanViewModel = viewModel()
) {
    val panduanList by viewModel.panduanList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val item = panduanList.firstOrNull { it.category == category && it.title == title }

    Column(modifier = Modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderGradient)
                .padding(20.dp)
        ) {
            Column {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Edukasi", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                Text(
                    title.ifEmpty { "Panduan" },
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(category, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                item == null -> {
                    Text(
                        "Panduan tidak ditemukan (mungkin sudah dihapus di Firebase).",
                        color = GreyText,
                        modifier = Modifier.padding(24.dp)
                    )
                }
                else -> {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        colors = CardDefaults.cardColors(containerColor = GreyCardLight),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            item.content,
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(20.dp),
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }
    }
}
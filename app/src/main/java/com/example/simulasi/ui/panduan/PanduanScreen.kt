package com.example.simulasi.ui.panduan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.simulasi.navigation.PanduanDetailRoute
import com.example.simulasi.ui.theme.GreyCardLight
import com.example.simulasi.ui.theme.GreyText
import com.example.simulasi.ui.theme.HeaderGradient

private val kategoriTabs = listOf("Pra Bencana", "Bencana", "Pasca Bencana")

@Composable
fun PanduanScreen(navController: NavHostController, viewModel: PanduanViewModel = viewModel()) {
    val panduanList by viewModel.panduanList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val filteredList = panduanList.filter { it.category == kategoriTabs[selectedTabIndex] }

    Column(modifier = Modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderGradient)
                .padding(20.dp)
        ) {
            Text(
                "Panduan Bencana",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

            TabRow(selectedTabIndex = selectedTabIndex) {
                kategoriTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                filteredList.isEmpty() -> {
                    Text(
                        "Belum ada panduan untuk kategori ini.\nTambahkan datanya di Firebase path \"panduan\".",
                        color = GreyText,
                        modifier = Modifier.fillMaxWidth().padding(24.dp)
                    )
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(filteredList) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .padding(bottom = 10.dp),
                                colors = CardDefaults.cardColors(containerColor = GreyCardLight),
                                shape = RoundedCornerShape(12.dp),
                                onClick = {
                                    navController.navigate(
                                        PanduanDetailRoute.createRoute(item.category, item.title)
                                    )
                                }
                            ) {
                                Box(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                                    Text(item.title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
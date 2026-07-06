package com.example.simulasi.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.HolidayVillage
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.simulasi.data.NodeSensorData
import com.example.simulasi.ui.theme.*

private val hariLabel = listOf("M", "T", "W", "T", "F", "S", "S")
private val riwayatPlaceholder = listOf(0.3, 0.5, 0.4, 0.7, 0.55, 0.9, 0.5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    val nodeDataMap by viewModel.nodeDataMap.collectAsState()
    val selectedNode by viewModel.selectedNode.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var dropdownExpanded by remember { mutableStateOf(false) }
    val currentData = nodeDataMap[selectedNode]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.HolidayVillage,
                    contentDescription = null,
                    tint = GradientGreenEnd,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("DESA SIGAP", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Sahabat Desa, Tangguh Hadapi Bencana",
                        fontSize = 9.sp,
                        color = GreyText
                    )
                }
            }

            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = it }
            ) {
                Row(
                    modifier = Modifier
                        .menuAnchor()
                        .clip(RoundedCornerShape(20.dp))
                        .background(GreyCardLight)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(selectedNode.ifEmpty { "Node" }, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    nodeDataMap.keys.forEach { nodeName ->
                        DropdownMenuItem(
                            text = { Text(nodeName) },
                            onClick = {
                                viewModel.selectNode(nodeName)
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            currentData == null -> {
                Text(
                    "Belum ada data sensor untuk node ini.\nPastikan Firebase Realtime Database sudah terisi.",
                    textAlign = TextAlign.Center,
                    color = GreyText,
                    modifier = Modifier.fillMaxWidth().padding(24.dp)
                )
            }
            else -> {
                MonitoringContent(selectedNode, currentData)
            }
        }
    }
}

@Composable
private fun MonitoringContent(nodeName: String, data: NodeSensorData) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(HeaderGradient)
            .padding(18.dp)
    ) {
        Column {
            Text("Monitoring", color = Color.White, fontSize = 14.sp)
            Text("$nodeName", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(14.dp))

            val riwayat = if (data.riwayatMingguan.isNotEmpty()) data.riwayatMingguan else riwayatPlaceholder
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                riwayat.forEachIndexed { index, value ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height((value * 50).dp.coerceAtLeast(6.dp))
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White.copy(alpha = 0.85f))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            hariLabel.getOrElse(index) { "" },
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(modifier = Modifier.fillMaxWidth()) {
        StatusCard(data = data, modifier = Modifier.fillMaxWidth())
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(modifier = Modifier.fillMaxWidth()) {
        RainCard(data = data, modifier = Modifier.weight(1f).padding(end = 6.dp))
        VibrationCard(data = data, modifier = Modifier.weight(1f).padding(start = 6.dp))
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(modifier = Modifier.fillMaxWidth()) {
        MetricCard(
            title = "Suhu",
            value = data.suhu,
            unit = "C",
            icon = Icons.Filled.Thermostat,
            iconColor = Color(0xFFEF6C00),
            status = deriveSuhuStatus(data.suhu),
            nodeName = "",
            modifier = Modifier.weight(1f).padding(end = 6.dp)
        )
        MetricCard(
            title = "Kelembapan",
            value = data.kelembapan,
            unit = "",
            icon = Icons.Filled.WaterDrop,
            iconColor = Color(0xFF1E88E5),
            status = deriveKelembapanStatus(data.kelembapan),
            nodeName = "",
            modifier = Modifier.weight(1f).padding(start = 6.dp)
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(HeaderGradient)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Klasifikasi Suara", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                data.klasifikasiSuara.ifEmpty { "Tidak terdeteksi suara aktivitas penebangan" },
                color = Color.White,
                fontSize = 12.sp
            )
        }
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Mic, contentDescription = null, tint = Color.White)
        }
    }

    Spacer(modifier = Modifier.height(20.dp))
}

@Composable
private fun RainCard(data: NodeSensorData, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = GreyCardLight),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Sensor Hujan", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            StatusBadge(text = data.sensorHujan.ifEmpty { "Tidak Hujan" })
            Spacer(modifier = Modifier.height(8.dp))
            Text("Durasi Hujan", fontSize = 12.sp, color = GreyText)
            Text(
                data.durasiHujan.ifEmpty { "-" },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            if (data.jamMulaiHujan.isNotEmpty() && data.jamSelesaiHujan.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text("${data.jamMulaiHujan} - ${data.jamSelesaiHujan}", fontSize = 11.sp, color = GreyText)
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { 0.6f },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = GradientBlueStart,
                    trackColor = GreyCard
                )
            }
        }
    }
}

@Composable
private fun VibrationCard(data: NodeSensorData, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = GreyCardLight),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp).fillMaxWidth()
        ) {
            Text("Sensor Getar", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
            StatusBadge(text = data.sensorGetar.ifEmpty { "Tidak Terdeteksi" })
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(GradientBlueStart.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Vibration, contentDescription = null, tint = GradientBlueStart)
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    unit: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    status: String,
    nodeName: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = GreyCardLight),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                buildString {
                    append(value.ifEmpty { "-" })
                    if (value.isNotEmpty()) append(unit)
                },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = iconColor
            )
            Spacer(modifier = Modifier.height(6.dp))
            StatusBadge(text = status)
        }
    }
}

@Composable
private fun StatusCard(
    data: NodeSensorData,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = GreyCardLight),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Spacer(modifier = Modifier.width(6.dp))
                Text("Status", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                buildString {
                    append(data.status.ifEmpty { "-" })
                },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun StatusBadge(text: String) {
    val (bg, fg) = when (text.lowercase()) {
        "normal" -> StatusAmanBg to StatusAman
        "waspada", "sedang hujan", "tinggi" -> StatusWaspadaBg to StatusWaspada
        "siaga", "awas" -> StatusSiagaBg to StatusSiaga
        else -> GreyCard to GreyText
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = fg)
    }
}

private fun deriveSuhuStatus(suhuRaw: String): String {
    val value = suhuRaw.replace(Regex("[^0-9.]"), "").toDoubleOrNull() ?: return "-"
    return if (value >= 32.0) "Tinggi" else "Normal"
}

private fun deriveKelembapanStatus(kelembapanRaw: String): String {
    val value = kelembapanRaw.replace(Regex("[^0-9.]"), "").toDoubleOrNull() ?: return "-"
    return if (value >= 85.0) "Tinggi" else "Normal"
}
package com.example.simulasi.ui.peta

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.simulasi.data.NodeSensorData
import com.example.simulasi.ui.theme.*

@Composable
fun PetaScreen(viewModel: PetaViewModel = viewModel()) {
    val nodeDataMap by viewModel.nodeDataMap.collectAsState()
    val context = LocalContext.current

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasLocationPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        OsmMapView(
            nodeDataMap = nodeDataMap,
            hasLocationPermission = hasLocationPermission,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
        )

        if (!hasLocationPermission) {
            Text(
                "Izin lokasi belum diberikan, posisi kamu tidak akan tampil di peta.",
                color = GreyText,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {

            LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                items(nodeDataMap.entries.toList()) { (nodeName, data) ->
                    NodeStatusListItem(
                        nodeName = nodeName,
                        data = data,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                if (nodeDataMap.isEmpty()) {
                    item {
                        Text(
                            "Belum ada data node dari Firebase.",
                            modifier = Modifier.padding(12.dp),
                            color = GreyText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                ActionButton(
                    text = "Jalur Evakuasi",
                    icon = Icons.Filled.DirectionsRun,
                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                ) {
                    Toast.makeText(context, "Menampilkan jalur evakuasi terdekat", Toast.LENGTH_SHORT).show()
                }
                ActionButton(
                    text = "Peta Offline",
                    icon = Icons.Filled.Map,
                    modifier = Modifier.weight(1f).padding(start = 6.dp)
                ) {
                    Toast.makeText(context, "Memuat peta offline...", Toast.LENGTH_SHORT).show()

                }
            }
        }
    }
}

@Composable
private fun NodeStatusListItem(nodeName: String, data: NodeSensorData, modifier: Modifier = Modifier) {
    val (bgColor, iconColor, icon) = when (data.status.lowercase()) {
        "normal", "aman" -> Triple(StatusAmanBg, StatusAman, Icons.Filled.Wifi)
        "waspada" -> Triple(StatusWaspadaBg, StatusWaspada, Icons.Filled.Warning)
        else -> Triple(StatusSiagaBg, StatusSiaga, Icons.Filled.Error) // siaga/awas
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(nodeName, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Status: ${data.status}", fontSize = 12.sp, color = iconColor)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = GreyText)
        }
    }
}

@Composable
private fun ActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(10.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, fontSize = 13.sp)
    }
}
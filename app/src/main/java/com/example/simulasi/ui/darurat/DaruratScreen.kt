package com.example.simulasi.ui.darurat

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.simulasi.data.Kontak
import com.example.simulasi.ui.theme.HeaderGradient
import com.example.simulasi.ui.theme.RedEmergency

@Composable
fun DaruratScreen(viewModel: DaruratViewModel = viewModel()) {
    val context = LocalContext.current
    val isSending by viewModel.isSending.collectAsState()

    val daftarKontak = listOf(
        Kontak("Kontak 1", "0800000001"),
        Kontak("Kontak 2", "0800000002"),
        Kontak("Kontak 3", "0800000003"),
        Kontak("Kontak 4", "0800000004")
    )

    Column(modifier = Modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderGradient)
                .padding(20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Darurat", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Hubungi kontak di bawah ini jika terdapat kondisi darurat. Pastikan kamu dan keluarga tetap aman ya!",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(daftarKontak) { kontak ->
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${kontak.nomorTelepon}"))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
                    ) {
                        Text(kontak.nama, fontSize = 15.sp, modifier = Modifier.padding(vertical = 6.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "Tekan Untuk Mengirimkan Kondisi Darurat",
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(RedEmergency)
                        .clickable(enabled = !isSending) {
                            viewModel.kirimKondisiDarurat(
                                onSuccess = { Toast.makeText(context, "Kondisi darurat terkirim ke posko!", Toast.LENGTH_SHORT).show() },
                                onError = { Toast.makeText(context, "Gagal mengirim, periksa koneksi internet.", Toast.LENGTH_SHORT).show() }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSending) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "Tombol Darurat",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}
package com.example.simulasi.ui.darurat

import androidx.lifecycle.ViewModel
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DaruratViewModel : ViewModel() {

    private val database = FirebaseDatabase.getInstance().reference.child("emergency_alerts")

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    fun kirimKondisiDarurat(onSuccess: () -> Unit, onError: () -> Unit) {
        _isSending.value = true
        val timestamp = System.currentTimeMillis()

        val data = mapOf(
            "timestamp" to timestamp,
            "status" to "DARURAT"
        )

        database.child(timestamp.toString()).setValue(data)
            .addOnSuccessListener {
                _isSending.value = false
                onSuccess()
            }
            .addOnFailureListener {
                _isSending.value = false
                onError()
            }
    }
}
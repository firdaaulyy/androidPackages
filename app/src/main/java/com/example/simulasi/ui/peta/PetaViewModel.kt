package com.example.simulasi.ui.peta

import androidx.lifecycle.ViewModel
import com.example.simulasi.data.NodeSensorData
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
class PetaViewModel : ViewModel() {

    private val database = FirebaseDatabase.getInstance().reference.child("nodes")

    private val _nodeDataMap = MutableStateFlow<Map<String, NodeSensorData>>(emptyMap())
    val nodeDataMap: StateFlow<Map<String, NodeSensorData>> = _nodeDataMap.asStateFlow()

    private val listener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            val map = mutableMapOf<String, NodeSensorData>()
            for (child in snapshot.children) {
                val nodeName = child.key ?: continue
                val data = child.getValue(NodeSensorData::class.java) ?: continue
                map[nodeName] = data
            }
            _nodeDataMap.value = map
        }

        override fun onCancelled(error: DatabaseError) {
        }
    }

    init {
        database.addValueEventListener(listener)
    }

    override fun onCleared() {
        super.onCleared()
        database.removeEventListener(listener)
    }
}
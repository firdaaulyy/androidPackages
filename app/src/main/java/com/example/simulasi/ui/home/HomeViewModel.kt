package com.example.simulasi.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.simulasi.data.NodeSensorData
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HomeViewModel : ViewModel() {

    private val database = FirebaseDatabase.getInstance().reference.child("nodes")

    private val _nodeDataMap = MutableStateFlow<Map<String, NodeSensorData>>(emptyMap())
    val nodeDataMap: StateFlow<Map<String, NodeSensorData>> = _nodeDataMap.asStateFlow()

    private val _selectedNode = MutableStateFlow("")
    val selectedNode: StateFlow<String> = _selectedNode.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val listener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            val map = mutableMapOf<String, NodeSensorData>()
            for (child in snapshot.children) {
                val nodeName = child.key ?: continue
                val data = child.getValue(NodeSensorData::class.java) ?: continue
                map[nodeName] = data
            }
            _nodeDataMap.value = map
            _isLoading.value = false

            if (map.isNotEmpty() && _selectedNode.value !in map.keys) {
                _selectedNode.value = map.keys.first()
            }
        }

        override fun onCancelled(error: DatabaseError) {
            _isLoading.value = false
        }
    }

    init {
        database.addValueEventListener(listener)
    }

    fun selectNode(nodeName: String) {
        _selectedNode.value = nodeName
    }

    override fun onCleared() {
        super.onCleared()
        database.removeEventListener(listener)
    }
}
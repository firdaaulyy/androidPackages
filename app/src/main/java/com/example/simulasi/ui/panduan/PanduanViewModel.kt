package com.example.simulasi.ui.panduan

import androidx.lifecycle.ViewModel
import com.example.simulasi.data.PanduanItem
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PanduanViewModel : ViewModel() {

    private val database = FirebaseDatabase.getInstance().reference.child("panduan")

    private val _panduanList = MutableStateFlow<List<PanduanItem>>(emptyList())
    val panduanList: StateFlow<List<PanduanItem>> = _panduanList.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val listener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            val list = mutableListOf<PanduanItem>()
            for (child in snapshot.children) {
                val item = child.getValue(PanduanItem::class.java) ?: continue
                list.add(item)
            }
            _panduanList.value = list
            _isLoading.value = false
        }

        override fun onCancelled(error: DatabaseError) {
            _isLoading.value = false
        }
    }

    init {
        database.addValueEventListener(listener)
    }

    fun filterByCategory(category: String): List<PanduanItem> {
        return _panduanList.value.filter { it.category == category }
    }

    override fun onCleared() {
        super.onCleared()
        database.removeEventListener(listener)
    }
}
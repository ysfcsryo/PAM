package com.example.catalaogcar.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.catalaogcar.data.entity.Car
import com.example.catalaogcar.ui.components.CarItem
import com.example.catalaogcar.viewmodel.CarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarListScreen(
    viewModel: CarViewModel,
    onNavigateToAdd: () -> Unit,
    onNavigateToDetail: (Car) -> Unit
) {
    val cars by viewModel.carsState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CARALOGUE") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdd,
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Mobil")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(cars) { car ->
                CarItem(
                    car = car,
                    onClick = { onNavigateToDetail(car) }
                )
            }
        }
    }
} 
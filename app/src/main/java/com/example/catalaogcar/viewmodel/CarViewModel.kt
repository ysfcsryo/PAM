package com.example.catalaogcar.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.catalaogcar.data.database.CarDatabase
import com.example.catalaogcar.data.entity.Car
import com.example.catalaogcar.repository.CarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class CarViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CarRepository
    private val _carsState = MutableStateFlow<List<Car>>(emptyList())
    val carsState: StateFlow<List<Car>> = _carsState

    private val _selectedCar = MutableStateFlow<Car?>(null)
    val selectedCar: StateFlow<Car?> = _selectedCar

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        val database = CarDatabase.getDatabase(application)
        repository = CarRepository(database.carDao())
        loadCars()
    }

    private fun loadCars() {
        viewModelScope.launch {
            try {
                repository.allCars
                    .catch { e -> 
                        _error.value = e.localizedMessage
                    }
                    .collect { cars ->
                        _carsState.value = cars
                    }
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }

    fun selectCar(car: Car) {
        _selectedCar.value = car
    }

    fun clearSelectedCar() {
        _selectedCar.value = null
    }

    fun addCar(car: Car) {
        viewModelScope.launch {
            try {
                repository.insertCar(car)
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Gagal menambahkan mobil: ${e.localizedMessage}"
                throw e
            }
        }
    }

    fun updateCar(car: Car) {
        viewModelScope.launch {
            try {
                repository.updateCar(car)
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Gagal memperbarui mobil: ${e.localizedMessage}"
                throw e
            }
        }
    }

    fun deleteCar(car: Car) {
        viewModelScope.launch {
            try {
                repository.deleteCar(car)
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Gagal menghapus mobil: ${e.localizedMessage}"
                throw e
            }
        }
    }
} 
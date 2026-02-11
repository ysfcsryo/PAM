package com.example.catalaogcar.repository

import com.example.catalaogcar.data.dao.CarDao
import com.example.catalaogcar.data.entity.Car
import kotlinx.coroutines.flow.Flow

class CarRepository(private val carDao: CarDao) {
    val allCars: Flow<List<Car>> = carDao.getAllCars()

    suspend fun getCarById(id: Int): Car? {
        return carDao.getCarById(id)
    }

    suspend fun insertCar(car: Car): Long {
        return carDao.insertCar(car)
    }

    suspend fun updateCar(car: Car) {
        carDao.updateCar(car)
    }

    suspend fun deleteCar(car: Car) {
        carDao.deleteCar(car)
    }
} 
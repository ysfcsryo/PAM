package com.example.catalaogcar.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cars")
data class Car(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val brand: String,
    val yearOfManufacture: Int,
    val price: Double,
    val imageUri: String? = null
) 
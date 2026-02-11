package com.example.catalaogcar.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.catalaogcar.data.dao.CarDao
import com.example.catalaogcar.data.entity.Car

@Database(entities = [Car::class], version = 3, exportSchema = false)
abstract class CarDatabase : RoomDatabase() {
    abstract fun carDao(): CarDao

    companion object {
        @Volatile
        private var INSTANCE: CarDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Create a new table without the imageUri column
                database.execSQL("""
                    CREATE TABLE cars_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        brand TEXT NOT NULL,
                        yearOfManufacture INTEGER NOT NULL,
                        price REAL NOT NULL
                    )
                """)

                // Copy the data
                database.execSQL("""
                    INSERT INTO cars_new (id, name, brand, yearOfManufacture, price)
                    SELECT id, name, brand, yearOfManufacture, price FROM cars
                """)

                // Remove the old table
                database.execSQL("DROP TABLE cars")

                // Rename the new table
                database.execSQL("ALTER TABLE cars_new RENAME TO cars")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add imageUri column to the cars table
                database.execSQL("ALTER TABLE cars ADD COLUMN imageUri TEXT")
            }
        }

        fun getDatabase(context: Context): CarDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CarDatabase::class.java,
                    "car_database"
                )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}


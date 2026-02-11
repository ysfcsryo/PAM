package com.example.catalaogcar.ui.components

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.catalaogcar.data.entity.Car
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.*

@Composable
fun CarForm(
    car: Car? = null,
    onSubmit: (Car) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf(car?.name ?: "") }
    var brand by remember { mutableStateOf(car?.brand ?: "") }
    var yearOfManufacture by remember { mutableStateOf(car?.yearOfManufacture?.toString() ?: "") }
    var price by remember { mutableStateOf(car?.price?.toString() ?: "") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(car?.imageUri?.let { Uri.parse(it) }) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val context = LocalContext.current

    // Function to save image to app's private storage
    fun saveImageToPrivateStorage(uri: Uri): Uri? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val fileName = "car_image_${System.currentTimeMillis()}.jpg"
            val outputFile = File(context.filesDir, fileName)

            inputStream?.use { input ->
                FileOutputStream(outputFile).use { output ->
                    input.copyTo(output)
                }
            }

            Uri.fromFile(outputFile)
        } catch (e: Exception) {
            Log.e("CarForm", "Error saving image: ${e.message}", e)
            null
        }
    }

    // Function to check if the image is JPG/JPEG
    fun isJpgImage(uri: Uri): Boolean {
        return try {
            val mimeType = context.contentResolver.getType(uri)
            Log.d("CarForm", "Image MIME type: $mimeType for URI: $uri")
            mimeType == "image/jpeg" || mimeType == "image/jpg"
        } catch (e: Exception) {
            Log.e("CarForm", "Error checking image type: ${e.message}", e)
            false
        }
    }

    // Image picker using Photo Picker API
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            try {
                Log.d("CarForm", "Selected image URI: $it")
                
                // Check if the image is JPG/JPEG
                if (!isJpgImage(it)) {
                    errorMessage = "Mohon pilih gambar format JPG saja"
                    showErrorDialog = true
                    return@let
                }

                // Save image to private storage
                val savedUri = saveImageToPrivateStorage(it)
                if (savedUri != null) {
                    selectedImageUri = savedUri
                    Log.d("CarForm", "Image saved successfully: $savedUri")
                } else {
                    errorMessage = "Gagal menyimpan gambar"
                    showErrorDialog = true
                }
            } catch (e: Exception) {
                Log.e("CarForm", "Error processing image: ${e.message}", e)
                errorMessage = "Gagal memproses gambar: ${e.localizedMessage}"
                showErrorDialog = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Image Selection Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = MaterialTheme.shapes.medium
                )
                .clickable {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            selectedImageUri?.let { uri ->
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(uri)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Gambar mobil yang dipilih",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = {
                        CircularProgressIndicator()
                    },
                    error = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Tambah gambar",
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Ketuk untuk memilih gambar JPG")
                        }
                    }
                )
            } ?: Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah gambar",
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Ketuk untuk memilih gambar JPG")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(50) },
            label = { Text("Nama Mobil") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        OutlinedTextField(
            value = brand,
            onValueChange = { brand = it.take(50) },
            label = { Text("Merek") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        OutlinedTextField(
            value = yearOfManufacture,
            onValueChange = { 
                val filtered = it.filter { it.isDigit() }
                if (filtered.length <= 4) {
                    yearOfManufacture = filtered
                }
            },
            label = { Text("Tahun Pembuatan") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        OutlinedTextField(
            value = price,
            onValueChange = { 
                if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                    price = it
                }
            },
            label = { Text("Harga") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text("Batal")
            }

            Button(
                onClick = {
                    try {
                        val yearInt = yearOfManufacture.toIntOrNull() ?: 0
                        val priceDouble = price.toDoubleOrNull() ?: 0.0

                        if (yearInt < 1900 || yearInt > 2100) {
                            errorMessage = "Mohon masukkan tahun yang valid antara 1900 dan 2100"
                            showErrorDialog = true
                            return@Button
                        }

                        if (priceDouble < 0) {
                            errorMessage = "Harga tidak boleh negatif"
                            showErrorDialog = true
                            return@Button
                        }

                        val newCar = Car(
                            id = car?.id ?: 0,
                            name = name.trim(),
                            brand = brand.trim(),
                            yearOfManufacture = yearInt,
                            price = priceDouble,
                            imageUri = selectedImageUri?.toString()
                        )
                        Log.d("CarForm", "Saving car with image URI: ${selectedImageUri?.toString()}")
                        onSubmit(newCar)
                    } catch (e: Exception) {
                        Log.e("CarForm", "Error creating car: ${e.message}", e)
                        errorMessage = "Gagal menyimpan mobil. Mohon periksa input Anda."
                        showErrorDialog = true
                    }
                },
                enabled = name.isNotBlank() && brand.isNotBlank() && 
                         yearOfManufacture.isNotBlank() && price.isNotBlank(),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            ) {
                Text(if (car == null) "Tambah Mobil" else "Perbarui")
            }
        }

        // Error Dialog
        if (showErrorDialog) {
            AlertDialog(
                onDismissRequest = { showErrorDialog = false },
                title = { Text("Error") },
                text = { Text(errorMessage) },
                confirmButton = {
                    Button(onClick = { showErrorDialog = false }) {
                        Text("OK")
                    }
                }
            )
        }
    }
} 
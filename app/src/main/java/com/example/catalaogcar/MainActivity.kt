package com.example.catalaogcar

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.catalaogcar.ui.components.CarForm
import com.example.catalaogcar.ui.screens.CarDetailScreen
import com.example.catalaogcar.ui.screens.CarListScreen
import com.example.catalaogcar.ui.theme.CatalaogCarTheme
import com.example.catalaogcar.viewmodel.CarViewModel
import com.example.catalaogcar.viewmodel.CarViewModelFactory

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: CarViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewModel with custom factory
        viewModel = ViewModelProvider(
            this,
            CarViewModelFactory(application)
        )[CarViewModel::class.java]

        setContent {
            CatalaogCarTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    AppNavigation(navController, viewModel)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(navController: NavHostController, viewModel: CarViewModel) {
    val context = LocalContext.current

    NavHost(navController = navController, startDestination = "carList") {
        composable("carList") {
            CarListScreen(
                viewModel = viewModel,
                onNavigateToAdd = { navController.navigate("addCar") },
                onNavigateToDetail = { car ->
                    viewModel.selectCar(car)
                    navController.navigate("carDetail")
                }
            )
        }

        composable("addCar") {
            CarForm(
                onSubmit = { car ->
                    try {
                        viewModel.addCar(car)
                        navController.navigateUp()
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Gagal menambahkan mobil: ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                onCancel = { navController.navigateUp() }
            )
        }

        composable("carDetail") {
            val selectedCar = viewModel.selectedCar.value
            if (selectedCar != null) {
                CarDetailScreen(
                    car = selectedCar,
                    viewModel = viewModel,
                    onNavigateBack = {
                        viewModel.clearSelectedCar()
                        navController.navigateUp()
                    }
                )
            } else {
                // If no car is selected, go back to list
                navController.navigateUp()
            }
        }
    }
}
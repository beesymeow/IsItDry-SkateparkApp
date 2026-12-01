package com.example.skateparkisitdry

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.skateparkisitdry.data.SkateparkRepository
import com.example.skateparkisitdry.data.testParks
import com.example.skateparkisitdry.ui.ParkDetailRoute
import com.example.skateparkisitdry.ui.ParkListScreen
import com.example.skateparkisitdry.ui.ParkScreen
import com.example.skateparkisitdry.ui.theme.SkateparkIsItDryTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkateparkIsItDryTheme {
                SkateparkApp()

            }
        }
    }
}

@Composable
fun SkateparkApp(
    navController: NavHostController = rememberNavController()
) {
    val application = LocalContext.current.applicationContext as SkateparkApplication
    val repository: SkateparkRepository = application.container.skateparkRepository

    NavHost(
        navController = navController,
        startDestination = ParkScreen.ParkList.name
    ) {
        composable(route = ParkScreen.ParkList.name){
            ParkListScreen(
                parks = repository.parks, // Gets list from repository
                onParkClick = { parkId ->
                    repository.selectPark(parkId) // Select park user clicked with corresponding id
                    navController.navigate(ParkScreen.ParkDetail.name)
                }
            )
        }

        composable(route = ParkScreen.ParkDetail.name){
            ParkDetailRoute()
        }
    }
}



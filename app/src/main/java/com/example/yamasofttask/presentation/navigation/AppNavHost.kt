package com.example.yamasofttask.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.yamasofttask.presentation.favorites.FavoritesScreen
import com.example.yamasofttask.presentation.garage.GarageScreen
import com.example.yamasofttask.presentation.places.PlacesScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.GARAGE
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Routes.GARAGE) {
            GarageScreen()
        }
        composable(Routes.PLACES) {
            PlacesScreen()
        }
        composable(Routes.FAVORITES) {
            FavoritesScreen()
        }
    }
}

package com.example.yamasofttask.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController, startDestination = Routes.Garage) {
//        composable(Routes.Garage) { GarageScreen() }
//        composable(Routes.Places) { PlacesScreen() }
//        composable(Routes.Favorites) { FavoritesScreen() }
    }
}

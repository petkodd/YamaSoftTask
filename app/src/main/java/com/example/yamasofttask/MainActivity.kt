package com.example.yamasofttask

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.yamasofttask.common.ui.theme.YamaProjectTheme
import com.example.yamasofttask.presentation.navigation.AppNavHost
import com.example.yamasofttask.presentation.navigation.Routes
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            YamaProjectTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = currentRoute == Routes.GARAGE,
                                onClick = { navController.navigate(Routes.GARAGE) },
                                icon = { Icon(painterResource(R.drawable.ic_garage), contentDescription = "Garage") },
                                label = { Text("Garage") }
                            )
                            NavigationBarItem(
                                selected = currentRoute == Routes.PLACES,
                                onClick = { navController.navigate(Routes.PLACES) },
                                icon = { Icon(painterResource(R.drawable.ic_places), contentDescription = "Places") },
                                label = { Text("Places") }
                            )
                            NavigationBarItem(
                                selected = currentRoute == Routes.FAVORITES,
                                onClick = { navController.navigate(Routes.FAVORITES) },
                                icon = { Icon(painterResource(R.drawable.ic_favorites), contentDescription = "Favorites") },
                                label = { Text("Favorites") }
                            )
                        }
                    }
                ) { padding ->
                    AppNavHost(
                        modifier = androidx.compose.ui.Modifier.padding(padding),
                        navController = navController
                    )
                }
            }
        }
    }
}

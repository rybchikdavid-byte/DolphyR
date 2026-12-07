package com.dolphy.reborn.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dolphy.reborn.ui.screens.AppearanceScreen
import com.dolphy.reborn.ui.screens.ChatScreen
import com.dolphy.reborn.ui.screens.HomeScreen
import com.dolphy.reborn.ui.screens.IconsScreen
import com.dolphy.reborn.ui.screens.ModSettingsScreen
import com.dolphy.reborn.ui.screens.NetworkScreen
import com.dolphy.reborn.ui.screens.PluginsScreen
import com.dolphy.reborn.ui.screens.TypographyScreen

@Composable
fun DolphyNavHost() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "home") {
        composable("home") { HomeScreen(nav) }
        composable("chat/{id}") { entry ->
            ChatScreen(nav, entry.arguments?.getString("id") ?: "1")
        }
        composable("settings") { ModSettingsScreen(nav) }
        composable("appearance") { AppearanceScreen(nav) }
        composable("typography") { TypographyScreen(nav) }
        composable("network") { NetworkScreen(nav) }
        composable("icons") { IconsScreen(nav) }
        composable("plugins") { PluginsScreen(nav) }
    }
}

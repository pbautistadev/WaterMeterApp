package com.pbautistadev.watermeterapp.core.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.gson.Gson
import com.pbautistadev.watermeterapp.WaterMeterApplication
import com.pbautistadev.watermeterapp.core.network.Command
import com.pbautistadev.watermeterapp.core.session.SessionManager
import com.pbautistadev.watermeterapp.feature.command.CommandScreen
import com.pbautistadev.watermeterapp.feature.device.DeviceScreen
import com.pbautistadev.watermeterapp.feature.home.HomeScreen
import com.pbautistadev.watermeterapp.feature.login.LoginScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val gson = Gson()

    val context = LocalContext.current
    val sessionManager = (context.applicationContext as WaterMeterApplication).sessionManager

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("device") {
            DeviceScreen(
                navController = navController,
                onDeviceSelected = {
                    navController.popBackStack()
                }
            )
        }

        composable("home") {
            HomeScreen(
                onCommandSelected = { command ->
                    val json = Uri.encode(gson.toJson(command))
                    navController.navigate("command/$json")
                },
                onLogout = {
                    sessionManager.clear()
                    navController.navigate("login") {
                        popUpTo(0)
                    }
                },
                onSettingsClick = {
                    navController.navigate("device")
                }
            )
        }

        composable(
            route = "command/{commandJson}",
            arguments = listOf(navArgument("commandJson") { type = NavType.StringType })
        ) { backStackEntry ->
            val commandJson = backStackEntry.arguments?.getString("commandJson")
            val command = Gson().fromJson(commandJson, Command::class.java)

            if (command != null) {
                CommandScreen(
                    navController = navController,
                    command = command
                )
            }
        }
    }
}
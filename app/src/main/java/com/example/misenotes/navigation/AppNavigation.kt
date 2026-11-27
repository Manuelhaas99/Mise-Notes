package com.example.misenotes.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.misenotes.ui.screens.MainScreen

@Composable
fun AppNavigation(
  modifier: Modifier = Modifier
){
  val navController = rememberNavController()

  NavHost(
    navController = navController,
    startDestination = AppsScreens.MainScreen,
    modifier = modifier
  ){
    composable<AppsScreens.MainScreen> {
      MainScreen(
        navController
      )
    }
  }
}
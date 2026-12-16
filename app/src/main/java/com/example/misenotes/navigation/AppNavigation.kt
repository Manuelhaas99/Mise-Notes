package com.example.misenotes.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.misenotes.ui.screens.MainScreen
import com.example.misenotes.ui.screens.NewRecipeScreen
import com.example.misenotes.ui.screens.RecipeDetailScreen
import com.example.misenotes.viewmodel.RecipesViewModel

@Composable
fun AppNavigation(
  modifier: Modifier = Modifier
){
  val navController = rememberNavController()
  val context = LocalContext.current
  val viewModel: RecipesViewModel = viewModel(
    factory = RecipesViewModel.Factory(context)
  )

  NavHost(
    navController = navController,
    startDestination = AppsScreens.MainScreen,
    modifier = modifier
  ){
    composable<AppsScreens.MainScreen> {
      MainScreen(
        viewModel = viewModel,
        onNew = dropUnlessResumed { navController.navigate(AppsScreens.NewRecipeScreen) }
      )
    }
    composable<AppsScreens.NewRecipeScreen> {
      NewRecipeScreen(
        viewModel = viewModel,
        onBack = dropUnlessResumed { navController.popBackStack() },
        onSaved = { navController.popBackStack() }
      )
    }

    composable<AppsScreens.RecipeDetailScreen> {
      RecipeDetailScreen(
        viewModel = viewModel,
      )
    }
  }
}

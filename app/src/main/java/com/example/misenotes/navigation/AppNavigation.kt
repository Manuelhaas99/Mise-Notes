package com.example.misenotes.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.misenotes.ui.screens.MainScreen
import com.example.misenotes.ui.screens.NewRecipeScreen
import com.example.misenotes.ui.screens.RecipeDetailScreen
import com.example.misenotes.viewmodel.NewRecipeViewModel
import com.example.misenotes.viewmodel.RecipeDetailViewModel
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
    composable<AppsScreens.MainScreen> { entry ->
      MainScreen(
        viewModel = viewModel,
        onNew = dropUnlessResumed { navController.navigate(AppsScreens.NewRecipeScreen) },
        onOpen = { recipeId ->
          // dropUnlessResumed takes no arguments, so guard by hand against double taps during the transition.
          if (entry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            navController.navigate(AppsScreens.RecipeDetailScreen(recipeId))
          }
        }
      )
    }
    composable<AppsScreens.NewRecipeScreen> {
      NewRecipeScreen(
        viewModel = viewModel(factory = NewRecipeViewModel.Factory(context)),
        onBack = dropUnlessResumed { navController.popBackStack() },
        onSaved = { navController.popBackStack() }
      )
    }

    composable<AppsScreens.RecipeDetailScreen> { entry ->
      val route = entry.toRoute<AppsScreens.RecipeDetailScreen>()
      RecipeDetailScreen(
        viewModel = viewModel(factory = RecipeDetailViewModel.Factory(context, route.recipeId)),
        recipeId = route.recipeId,
        onBack = dropUnlessResumed { navController.popBackStack() }
      )
    }
  }
}

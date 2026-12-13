package com.example.finalproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.finalproject.screens.AddEditTransactionScreen
import com.example.finalproject.screens.CategoryManagementScreen
import com.example.finalproject.screens.HomeScreen
import com.example.finalproject.screens.TransactionListScreen
import com.example.finalproject.ui.theme.FinalProjectTheme
import com.example.finalproject.viewmodel.FinanceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinalProjectTheme {
                FinanceApp()
            }
        }
    }
}

@Composable
fun FinanceApp() {
    val navController = rememberNavController()
    val viewModel: FinanceViewModel = viewModel()

    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onViewTransactions = { navController.navigate("transactions") },
                onManageCategories = { navController.navigate("categories") }
            )
        }

        composable("transactions") {
            TransactionListScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onAddTransaction = { navController.navigate("addEdit/-1") },
                onEditTransaction = { id -> navController.navigate("addEdit/$id") }
            )
        }

        composable(
            route = "addEdit/{transactionId}",
            arguments = listOf(navArgument("transactionId") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("transactionId") ?: -1L
            AddEditTransactionScreen(
                viewModel = viewModel,
                transactionId = if (id == -1L) null else id,
                onBack = { navController.popBackStack() }
            )
        }

        composable("categories") {
            CategoryManagementScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
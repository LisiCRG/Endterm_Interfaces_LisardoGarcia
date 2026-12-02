package com.dam.showstream.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dam.showstream.data.AppContainer
import kotlinx.coroutines.delay

@Composable
fun ShowStreamGraph(container: AppContainer) {
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    NavHost(navController = nav, startDestination = "splash") {
        composable("splash") {
            SplashScreen()
            LaunchedEffect(Unit) {
                delay(2_000)
                val next = if (container.authRepository.isLoggedIn()) "catalog" else "login"
                nav.navigate(next) { popUpTo("splash") { inclusive = true }; launchSingleTop = true }
            }
        }
        composable("login") {
            val vm: LoginViewModel = viewModel(factory = LoginViewModel.factory(container.authRepository))
            val state by vm.state.collectAsStateWithLifecycle()
            LoginScreen(state = state, onLogin = vm::login)
            LaunchedEffect(state.done) {
                if (state.done) nav.navigate("catalog") {
                    popUpTo("login") { inclusive = true }; launchSingleTop = true
                }
            }
        }
        composable("catalog") {
            val vm: CatalogViewModel = viewModel(factory = CatalogViewModel.factory(container.showsRepository))
            val state by vm.state.collectAsStateWithLifecycle()
            CatalogScreen(
                state = state,
                onRefresh = vm::refresh,
                onSelect = { id -> nav.navigate("detail/$id") },
                onLogout = {
                    // Logout es una acción de usuario, con navegación posterior al borrado.
                    // Se evita realizar suspend functions dentro del onClick.
                    scope.launch {
                        container.logout()
                        nav.navigate("login") { popUpTo("catalog") { inclusive = true }; launchSingleTop = true }
                    }
                }
            )
        }
        composable("detail/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { backStack ->
            val id = backStack.arguments?.getInt("id") ?: -1
            val vm: DetailViewModel = viewModel(factory = DetailViewModel.factory(container.showsRepository, id))
            val state by vm.state.collectAsStateWithLifecycle()
            DetailScreen(state = state, onBack = { nav.popBackStack() })
        }
    }
}

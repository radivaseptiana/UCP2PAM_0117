package com.example.ternakku.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.data.local.TokenStore
import com.example.ternakku.data.remote.ApiClient
import com.example.ternakku.data.remote.AuthApi
import com.example.ternakku.data.remote.AuthInterceptor
import com.example.ternakku.data.remote.HewanApi
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.auth.LoginScreen
import com.example.ternakku.ui.auth.RegisterScreen
import com.example.ternakku.ui.hewan.detail.HewanDetailScreen
import com.example.ternakku.ui.hewan.form.HewanFormScreen
import com.example.ternakku.ui.hewan.list.HewanListScreen
import okhttp3.OkHttpClient

private const val ROOT_ROUTE = "ternakku"
private const val AUTH_GRAPH = "auth_graph"
private const val HEWAN_GRAPH = "hewan_graph"
private const val LIST_ROUTE = "hewan"
private const val REFRESH_KEY = "hewan_refresh"

@Composable
fun TernakNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val token by TokenStore.token.collectAsState()
    val targetGraph = if (token == null) AUTH_GRAPH else HEWAN_GRAPH
    val startGraph = remember { targetGraph }
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentEntry?.destination

    val authRepository = remember {
        AuthRepository(ApiClient.create().create(AuthApi::class.java))
    }

    val hewanRepository = remember {
        val httpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor { TokenStore.token.value })
            .build()

        HewanRepository(ApiClient.create(httpClient).create(HewanApi::class.java))
    }

    LaunchedEffect(targetGraph, currentDestination) {
        val destination = currentDestination ?: return@LaunchedEffect
        if (destination.hierarchy.none { it.route == targetGraph }) {
            navController.navigate(targetGraph) {
                popUpTo(ROOT_ROUTE) { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    fun returnToHewanList() {
        val state = navController.getBackStackEntry(LIST_ROUTE).savedStateHandle
        state[REFRESH_KEY] = (state.get<Int>(REFRESH_KEY) ?: 0) + 1
        navController.popBackStack(LIST_ROUTE, inclusive = false)
    }

    NavHost(
        navController = navController,
        startDestination = startGraph,
        modifier = modifier,
        route = ROOT_ROUTE
    ) {
        navigation(startDestination = "login", route = AUTH_GRAPH) {
            composable("login") {
                LoginScreen(
                    repository = authRepository,
                    onRegister = { navController.navigate("register") }
                )
            }

            composable("register") {
                RegisterScreen(
                    repository = authRepository,
                    onRegistered = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        navigation(startDestination = LIST_ROUTE, route = HEWAN_GRAPH) {
            composable(LIST_ROUTE) { entry ->
                if (token == null) return@composable

                val refreshKey by entry.savedStateHandle
                    .getStateFlow(REFRESH_KEY, 0)
                    .collectAsState()

                HewanListScreen(
                    repository = hewanRepository,
                    refreshKey = refreshKey,
                    onDetail = { id -> navController.navigate("hewan/detail/$id") },
                    onTambah = { navController.navigate("hewan/form/0") },
                    onLogout = authRepository::logout
                )
            }

            composable(
                route = "hewan/detail/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                if (token == null) return@composable
                val id = entry.arguments?.getInt("id") ?: return@composable

                HewanDetailScreen(
                    id = id,
                    repository = hewanRepository,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate("hewan/form/$id") },
                    onDeleted = { returnToHewanList() }
                )
            }

            composable(
                route = "hewan/form/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                if (token == null) return@composable
                val id = entry.arguments?.getInt("id") ?: return@composable

                HewanFormScreen(
                    id = id.takeIf { it > 0 },
                    repository = hewanRepository,
                    onBack = { navController.popBackStack() },
                    onSaved = { returnToHewanList() }
                )
            }
        }
    }
}
package com.example.ternakku.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.data.local.SessionState
import com.example.ternakku.ui.auth.LoginScreen
import com.example.ternakku.ui.auth.RegisterScreen
import com.example.ternakku.ui.hewan.HewanAddScreen
import com.example.ternakku.ui.hewan.HewanDetailScreen
import com.example.ternakku.ui.hewan.HewanEditScreen
import com.example.ternakku.ui.hewan.HewanListScreen

@Composable
fun AppNavHost(
    sessionViewModel: SessionViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val session by sessionViewModel.sessionState.collectAsState()

    // Tunggu DataStore selesai dibaca supaya tidak sempat menampilkan layar yang salah.
    if (session is SessionState.Loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val navController = rememberNavController()
    val isLoggedIn = session is SessionState.LoggedIn

    // Layar awal ditentukan sekali saat NavHost pertama kali dibuat.
    val startDestination = remember { if (isLoggedIn) Routes.HEWAN_LIST else Routes.LOGIN }

    // Saat status sesi berubah (login / logout / token kadaluarsa), pindah layar.
    LaunchedEffect(isLoggedIn) {
        val currentRoute = navController.currentDestination?.route ?: return@LaunchedEffect
        val onAuthScreen = currentRoute == Routes.LOGIN || currentRoute == Routes.REGISTER

        if (isLoggedIn && onAuthScreen) {
            navController.navigateAndClearBackStack(Routes.HEWAN_LIST)
        } else if (!isLoggedIn && !onAuthScreen) {
            navController.navigateAndClearBackStack(Routes.LOGIN)
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onRegisterClick = { navController.navigate(Routes.REGISTER) },
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onLoginClick = { navController.popBackStack() },
                // Register dibuka dari login, jadi pop = kembali ke login.
                onRegisterSuccess = { navController.popBackStack() },
            )
        }

        composable(Routes.HEWAN_LIST) { entry ->
            // Pesan dari layar tambah (dikirim lewat savedStateHandle entry ini).
            val snackbarMessage by entry.savedStateHandle
                .getStateFlow<String?>(Routes.KEY_SNACKBAR, null)
                .collectAsState()
            // id hewan yang baru dihapus dari layar detail.
            val deletedHewanId by entry.savedStateHandle
                .getStateFlow<Int?>(Routes.KEY_DELETED_ID, null)
                .collectAsState()

            HewanListScreen(
                onHewanClick = { id -> navController.navigate(Routes.hewanDetail(id)) },
                onAddClick = { navController.navigate(Routes.HEWAN_ADD) },
                snackbarMessage = snackbarMessage,
                onSnackbarShown = { entry.savedStateHandle[Routes.KEY_SNACKBAR] = null },
                deletedHewanId = deletedHewanId,
                onDeletedHandled = { entry.savedStateHandle[Routes.KEY_DELETED_ID] = null },
            )
        }

        composable(
            route = Routes.HEWAN_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType }),
        ) { entry ->
            // Pesan dari layar edit (dikirim lewat savedStateHandle entry ini).
            val snackbarMessage by entry.savedStateHandle
                .getStateFlow<String?>(Routes.KEY_SNACKBAR, null)
                .collectAsState()

            HewanDetailScreen(
                onBack = { navController.popBackStack() },
                onEditClick = { id -> navController.navigate(Routes.hewanEdit(id)) },
                snackbarMessage = snackbarMessage,
                onSnackbarShown = { entry.savedStateHandle[Routes.KEY_SNACKBAR] = null },
                onDeleted = { id, message ->
                    // Titip pesan + id yang dihapus ke layar daftar, lalu kembali ke sana.
                    val listEntry = navController.getBackStackEntry(Routes.HEWAN_LIST)
                    listEntry.savedStateHandle[Routes.KEY_SNACKBAR] = message
                    listEntry.savedStateHandle[Routes.KEY_DELETED_ID] = id
                    navController.popBackStack(Routes.HEWAN_LIST, inclusive = false)
                },
            )
        }

        composable(Routes.HEWAN_ADD) {
            HewanAddScreen(
                onBack = { navController.popBackStack() },
                onSaved = { message ->
                    // Titip pesan ke layar daftar, lalu kembali ke sana.
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(Routes.KEY_SNACKBAR, message)
                    navController.popBackStack()
                },
            )
        }

        composable(
            route = Routes.HEWAN_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.IntType }),
        ) {
            HewanEditScreen(
                onBack = { navController.popBackStack() },
                onSaved = { message ->
                    // Titip pesan ke layar detail, lalu kembali ke sana.
                    // Detail memuat ulang datanya sendiri saat ON_RESUME.
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(Routes.KEY_SNACKBAR, message)
                    navController.popBackStack()
                },
            )
        }
    }
}

// Pindah ke route tujuan dan hapus semua layar sebelumnya dari back stack,
// jadi tombol back tidak bisa kembali ke layar login / data lama.
private fun NavHostController.navigateAndClearBackStack(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

package ua.kpi.pw06.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ua.kpi.pw06.ui.screens.AnimationScreen
import ua.kpi.pw06.ui.screens.FilesScreen
import ua.kpi.pw06.ui.screens.HomeScreen
import ua.kpi.pw06.ui.screens.MediaScreen
import ua.kpi.pw06.ui.screens.PdfScreen
import ua.kpi.pw06.ui.screens.ResourcesScreen
import ua.kpi.pw06.ui.theme.PW06Theme

object Routes {
    const val HOME = "home"
    const val ANIMATION = "animation"
    const val FILES = "files"
    const val MEDIA = "media"
    const val PDF = "pdf"
    const val RESOURCES = "resources"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val viewModel: AppViewModel = viewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    PW06Theme(darkTheme = state.darkUi) {
        NavHost(navController = navController, startDestination = Routes.HOME) {
            composable(Routes.HOME) {
                HomeScreen(
                    onAnimation = { navController.navigate(Routes.ANIMATION) },
                    onFiles = { navController.navigate(Routes.FILES) },
                    onMedia = { navController.navigate(Routes.MEDIA) },
                    onPdf = { navController.navigate(Routes.PDF) },
                    onResources = { navController.navigate(Routes.RESOURCES) }
                )
            }
            composable(Routes.ANIMATION) {
                AnimationScreen(viewModel) { navController.popBackStack() }
            }
            composable(Routes.FILES) {
                FilesScreen(viewModel) { navController.popBackStack() }
            }
            composable(Routes.MEDIA) {
                MediaScreen(viewModel) { navController.popBackStack() }
            }
            composable(Routes.PDF) {
                PdfScreen(viewModel) { navController.popBackStack() }
            }
            composable(Routes.RESOURCES) {
                ResourcesScreen(viewModel) { navController.popBackStack() }
            }
        }
    }
}

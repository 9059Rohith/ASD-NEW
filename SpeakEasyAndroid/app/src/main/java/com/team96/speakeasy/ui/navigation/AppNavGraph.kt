package com.team96.speakeasy.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.team96.speakeasy.ui.screens.*
import com.team96.speakeasy.viewmodel.AppViewModel

@Composable fun AppNavGraph() {
    val vm:AppViewModel=viewModel()
    if(!vm.ready){SplashScreen();return}
    val nav=rememberNavController()
    val start=remember { if(vm.user!=null)"home" else "welcome" }
    val ms=if(vm.reduced)0 else 160
    CompositionLocalProvider(LocalGarden provides vm) {
        NavHost(nav,start,enterTransition={fadeIn(tween(ms))},exitTransition={fadeOut(tween(ms))}) {
            composable("welcome"){OnboardingScreen(nav)}
            for(route in listOf("login","register","recover","edit")) composable(route){Account(nav,route)}
            composable("home"){HomeScreen(nav)}
            composable("learn"){LessonsScreen(nav)}
            composable("library"){Library(nav)}
            composable("practice/{id}"){ PracticeScreen(nav,it.arguments?.getString("id")?.toIntOrNull() ?: 1) }
            for(route in listOf("picture","listen","feelings")) composable(route){Game(nav,route)}
            composable("candle"){CandleGameScreen(nav)}
            composable("progress"){ProgressScreen(nav)}
            composable("rewards"){RewardsScreen(nav)}
            composable("family"){ProfileScreen(nav)}
            composable("settings"){Settings(nav)}
            composable("help"){Help(nav)}
        }
        LaunchedEffect(vm.expired) { if(vm.expired) nav.root("welcome") }
    }
}

package com.example.ecodaily.ui.theme

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*

sealed class EcoDestination(val route: String) {
    object Login : EcoDestination("login")
    object Hoy : EcoDestination("hoy")
    object Comunidad : EcoDestination("comunidad")
    object Impacto : EcoDestination("impacto")
    object Perfil : EcoDestination("perfil")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoDailyApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val showBars = currentRoute != EcoDestination.Login.route

    LaunchedEffect(isLoggedIn, currentRoute) {
        if (isLoggedIn == true && currentRoute == EcoDestination.Login.route) {
            navController.navigate(EcoDestination.Hoy.route) { popUpTo(0) }
        } else if (isLoggedIn == false && currentRoute != null && currentRoute != EcoDestination.Login.route) {
            navController.navigate(EcoDestination.Login.route) { popUpTo(0) }
        }
    }

    if (isLoggedIn == null) return

    Scaffold(
        topBar = {
            AnimatedVisibility(visible = showBars, enter = slideInVertically { -it }, exit = slideOutVertically { -it }) {
                EcoDailyTopAppBar { navController.navigate(EcoDestination.Perfil.route) }
            }
        },
        bottomBar = {
            AnimatedVisibility(visible = showBars, enter = slideInVertically { it }, exit = slideOutVertically { it }) {
                EcoDailyBottomNavBar(navController)
            }
        },
        containerColor = EcoColors.SkyClear
    ) { padding ->
        NavHost(navController, startDestination = EcoDestination.Login.route, modifier = Modifier.padding(padding)) {
            composable(EcoDestination.Login.route) { LoginScreen(authViewModel) }
            composable(EcoDestination.Hoy.route) { DashboardScreenUI() }
            composable(EcoDestination.Comunidad.route) { ComunidadScreenUI() }
            composable(EcoDestination.Impacto.route) { ImpactoScreenUI() }
            composable(EcoDestination.Perfil.route) { PerfilScreenUI(authViewModel) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoDailyTopAppBar(onProfileClick: () -> Unit) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = EcoColors.White),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp)).background(Brush.linearGradient(listOf(EcoColors.GreenLight, EcoColors.GreenPrimary))), contentAlignment = Alignment.Center) { Text("🌿", fontSize = 18.sp) }
                Column {
                    Text("EcoDaily", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EcoColors.GreenPrimary)
                    Text("Tu impacto, cada día", fontSize = 10.sp, color = Color.Gray)
                }
            }
        },
        actions = {
            IconButton(onClick = onProfileClick, modifier = Modifier.padding(end = 8.dp).size(40.dp).clip(CircleShape).background(EcoColors.GreenSurface)) {
                Icon(Icons.Filled.AccountCircle, null, tint = EcoColors.GreenPrimary, modifier = Modifier.size(28.dp))
            }
        }
    )
}

@Composable
fun EcoDailyBottomNavBar(navController: NavController) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    EcoDailyBottomNavBarContent(
        currentRoute = currentRoute,
        onNavigate = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    )
}

@Composable
fun EcoDailyBottomNavBarContent(currentRoute: String?, onNavigate: (String) -> Unit) {
    val items = listOf(
        Triple(EcoDestination.Hoy, "Hoy", Icons.Filled.Today to Icons.Outlined.Today),
        Triple(EcoDestination.Comunidad, "Comunidad", Icons.Filled.Groups to Icons.Outlined.Groups),
        Triple(EcoDestination.Impacto, "Impacto", Icons.Filled.Leaderboard to Icons.Outlined.Leaderboard),
        Triple(EcoDestination.Perfil, "Perfil", Icons.Filled.Person to Icons.Outlined.Person)
    )

    NavigationBar(containerColor = EcoColors.White, tonalElevation = 0.dp) {
        items.forEach { (dest, label, icons) ->
            val selected = currentRoute == dest.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(dest.route) },
                icon = { Icon(if (selected) icons.first else icons.second, null) },
                label = { Text(label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = EcoColors.GreenPrimary, selectedTextColor = EcoColors.GreenPrimary, indicatorColor = EcoColors.GreenSurface, unselectedIconColor = Color.Gray)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// PREVIEWS
// ─────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun TopAppBarPreview() {
    MaterialTheme {
        EcoDailyTopAppBar(onProfileClick = {})
    }
}

@Preview(showBackground = true)
@Composable
fun BottomNavBarPreview() {
    MaterialTheme {
        EcoDailyBottomNavBarContent(
            currentRoute = EcoDestination.Hoy.route,
            onNavigate = {}
        )
    }
}
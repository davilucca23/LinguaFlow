package com.linguaflow.app.presentation.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.linguaflow.app.presentation.navigation.BottomNavItem
import com.linguaflow.app.presentation.navigation.LinguaFlowNavHost
import com.linguaflow.app.presentation.navigation.Screen
import com.linguaflow.app.presentation.ui.theme.AuroraColors
import com.linguaflow.app.presentation.ui.theme.LinguaFlowTheme
import com.linguaflow.app.presentation.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        
        setContent {
            val viewModel: MainViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            
            // Keep splash screen while checking onboarding status
            splashScreen.setKeepOnScreenCondition {
                uiState.isLoading
            }
            
            LinguaFlowTheme(
                darkTheme = true, // Always use dark theme for Aurora Glass
                useAuroraGlass = true
            ) {
                if (!uiState.isLoading) {
                    LinguaFlowApp(
                        startDestination = if (uiState.hasCompletedOnboarding) {
                            Screen.Home.route
                        } else {
                            "onboarding_graph" // Nested navigation graph for onboarding
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LinguaFlowApp(
    startDestination: String
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    
    // Determine if bottom nav should be shown
    val showBottomNav = remember(navBackStackEntry) {
        when (navBackStackEntry?.destination?.route) {
            Screen.Home.route,
            Screen.Learn.route,
            Screen.Review.route,
            Screen.Profile.route -> true
            else -> false
        }
    }
    
    var selectedTab by remember { mutableStateOf(BottomNavItem.HOME) }
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Main content
        LinguaFlowNavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.fillMaxSize()
        )
        
        // Glass bottom navigation overlay
        if (showBottomNav) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                GlassBottomNavigationBar(
                    selectedTab = selectedTab,
                    onTabSelected = { item ->
                        selectedTab = item
                        navController.navigate(item.screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun GlassBottomNavigationBar(
    selectedTab: BottomNavItem,
    onTabSelected: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Glass background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .background(
                    color = AuroraColors.GlassWhite.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(24.dp)
                )
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            AuroraColors.GlassHighlight.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
        )
        
        // Nav items
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem.entries.forEach { item ->
                GlassNavItem(
                    item = item,
                    isSelected = selectedTab == item,
                    onClick = { onTabSelected(item) }
                )
            }
        }
    }
}

@Composable
private fun GlassNavItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (isSelected) AuroraColors.NeonCyan else AuroraColors.SoftWhite.copy(alpha = 0.6f)
    
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Icon with glow effect for selected
        Box(contentAlignment = Alignment.Center) {
            if (isSelected) {
                // Glow effect
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .blur(12.dp)
                        .background(
                            AuroraColors.NeonCyan.copy(alpha = 0.4f),
                            CircleShape
                        )
                )
            }
            
            Text(
                text = item.icon,
                fontSize = if (isSelected) 26.sp else 24.sp
            )
        }
        
        Text(
            text = item.title,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = contentColor
        )
    }
}

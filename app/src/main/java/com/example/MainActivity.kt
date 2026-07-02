package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.CreditViewModel
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: CreditViewModel = viewModel()
                var currentTab by remember { mutableStateOf(0) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            containerColor = Color(0xFFF3EDF7),
                            contentColor = Color(0xFF1D192B),
                            tonalElevation = 8.dp
                        ) {
                            NavigationBarItem(
                                selected = currentTab == 0,
                                onClick = { currentTab = 0 },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Calculate,
                                        contentDescription = "Kalkulator"
                                    )
                                },
                                label = {
                                    Text(
                                        "Kalkulator",
                                        fontWeight = if (currentTab == 0) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF1D192B),
                                    selectedTextColor = Color(0xFF1D192B),
                                    indicatorColor = Color(0xFFE8DEF8),
                                    unselectedIconColor = Color(0xFF49454F),
                                    unselectedTextColor = Color(0xFF49454F)
                                )
                            )

                            NavigationBarItem(
                                selected = currentTab == 1,
                                onClick = { currentTab = 1 },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Analytics,
                                        contentDescription = "Detail"
                                    )
                                },
                                label = {
                                    Text(
                                        "Detail",
                                        fontWeight = if (currentTab == 1) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF1D192B),
                                    selectedTextColor = Color(0xFF1D192B),
                                    indicatorColor = Color(0xFFE8DEF8),
                                    unselectedIconColor = Color(0xFF49454F),
                                    unselectedTextColor = Color(0xFF49454F)
                                )
                            )

                            NavigationBarItem(
                                selected = currentTab == 2,
                                onClick = { currentTab = 2 },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = "Riwayat"
                                    )
                                },
                                label = {
                                    Text(
                                        "Riwayat",
                                        fontWeight = if (currentTab == 2) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF1D192B),
                                    selectedTextColor = Color(0xFF1D192B),
                                    indicatorColor = Color(0xFFE8DEF8),
                                    unselectedIconColor = Color(0xFF49454F),
                                    unselectedTextColor = Color(0xFF49454F)
                                )
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentTab) {
                            0 -> CalculatorScreen(
                                viewModel = viewModel,
                                onNavigateToDetail = { currentTab = 1 }
                            )
                            1 -> DetailScreen(
                                viewModel = viewModel
                            )
                            2 -> HistoryScreen(
                                viewModel = viewModel,
                                onHistorySelected = { currentTab = 0 }
                            )
                        }
                    }
                }
            }
        }
    }
}

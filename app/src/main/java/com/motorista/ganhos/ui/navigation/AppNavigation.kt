package com.motorista.ganhos.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.motorista.ganhos.ui.calculadora.CalculadoraScreen
import com.motorista.ganhos.ui.config.ConfiguracaoScreen
import com.motorista.ganhos.ui.historico.HistoricoScreen

private enum class Aba(
    val rota: String,
    val titulo: String,
    val icone: ImageVector,
) {
    CALCULADORA("calculadora", "Calculadora", Icons.Filled.Calculate),
    HISTORICO("historico", "Histórico", Icons.AutoMirrored.Filled.List),
    CONFIGURACAO("configuracao", "Config", Icons.Filled.Settings),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rotaAtual = backStackEntry?.destination

    val abaAtual = Aba.entries.firstOrNull { aba ->
        rotaAtual?.hierarchy?.any { it.route == aba.rota } == true
    } ?: Aba.CALCULADORA

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(abaAtual.titulo) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        bottomBar = {
            NavigationBar {
                Aba.entries.forEach { aba ->
                    NavigationBarItem(
                        selected = abaAtual == aba,
                        onClick = {
                            navController.navigate(aba.rota) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(aba.icone, contentDescription = aba.titulo) },
                        label = { Text(aba.titulo) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Aba.CALCULADORA.rota,
            modifier = androidx.compose.ui.Modifier.padding(innerPadding),
        ) {
            composable(Aba.CALCULADORA.rota) { CalculadoraScreen() }
            composable(Aba.HISTORICO.rota) { HistoricoScreen() }
            composable(Aba.CONFIGURACAO.rota) { ConfiguracaoScreen() }
        }
    }
}

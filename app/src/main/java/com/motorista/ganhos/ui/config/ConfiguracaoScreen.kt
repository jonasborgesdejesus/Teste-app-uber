package com.motorista.ganhos.ui.config

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.motorista.ganhos.data.settings.Configuracao
import com.motorista.ganhos.ui.AppViewModelProvider
import com.motorista.ganhos.ui.components.CampoNumerico
import com.motorista.ganhos.util.textoParaDouble
import kotlinx.coroutines.launch

@Composable
fun ConfiguracaoScreen(
    modifier: Modifier = Modifier,
    viewModel: ConfiguracaoViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val config by viewModel.configuracao.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val escopo = rememberCoroutineScope()

    // Campos locais inicializados a partir da configuração salva.
    var precoCombustivel by remember(config) { mutableStateOf(config.precoCombustivel.toString().replace('.', ',')) }
    var consumo by remember(config) { mutableStateOf(config.consumoKmL.toString().replace('.', ',')) }
    var manutencao by remember(config) { mutableStateOf(config.custoManutencaoPorKm.toString().replace('.', ',')) }
    var ganhoMinimo by remember(config) { mutableStateOf(config.ganhoMinimoPorKm.toString().replace('.', ',')) }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Configure os dados do seu carro para o cálculo ficar exato.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            CampoNumerico(
                valor = precoCombustivel,
                aoMudar = { precoCombustivel = it },
                rotulo = "Preço do combustível",
                prefixo = "R$ ",
                sufixo = "/L",
            )
            CampoNumerico(
                valor = consumo,
                aoMudar = { consumo = it },
                rotulo = "Consumo médio do carro",
                sufixo = "km/L",
            )
            CampoNumerico(
                valor = manutencao,
                aoMudar = { manutencao = it },
                rotulo = "Custo de manutenção por km (opcional)",
                prefixo = "R$ ",
                sufixo = "/km",
            )
            CampoNumerico(
                valor = ganhoMinimo,
                aoMudar = { ganhoMinimo = it },
                rotulo = "Ganho mínimo por km (para 'valer a pena')",
                prefixo = "R$ ",
                sufixo = "/km",
            )

            Button(
                onClick = {
                    val nova = Configuracao(
                        precoCombustivel = textoParaDouble(precoCombustivel) ?: config.precoCombustivel,
                        consumoKmL = (textoParaDouble(consumo) ?: config.consumoKmL).coerceAtLeast(0.1),
                        custoManutencaoPorKm = textoParaDouble(manutencao) ?: 0.0,
                        ganhoMinimoPorKm = textoParaDouble(ganhoMinimo) ?: 0.0,
                    )
                    viewModel.salvar(nova)
                    escopo.launch { snackbarHostState.showSnackbar("Configuração salva") }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Salvar configuração")
            }
        }

        SnackbarHost(hostState = snackbarHostState)
    }
}

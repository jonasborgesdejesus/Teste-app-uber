package com.motorista.ganhos.ui.calculadora

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.motorista.ganhos.data.model.Plataforma
import com.motorista.ganhos.domain.ResultadoCalculo
import com.motorista.ganhos.ui.AppViewModelProvider
import com.motorista.ganhos.ui.components.CampoNumerico
import com.motorista.ganhos.ui.theme.VerdePositivo
import com.motorista.ganhos.ui.theme.VermelhoNegativo
import com.motorista.ganhos.util.formatarMoeda
import com.motorista.ganhos.util.formatarNumero

@Composable
fun CalculadoraScreen(
    modifier: Modifier = Modifier,
    viewModel: CalculadoraViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val config by viewModel.configuracao.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.mensagemSalvo) {
        if (uiState.mensagemSalvo) {
            snackbarHostState.showSnackbar("Corrida salva no histórico")
            viewModel.mensagemExibida()
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Plataforma", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Plataforma.entries.forEach { plataforma ->
                    FilterChip(
                        selected = uiState.plataforma == plataforma,
                        onClick = { viewModel.aoMudarPlataforma(plataforma) },
                        label = { Text(plataforma.exibicao) },
                    )
                }
            }

            CampoNumerico(
                valor = uiState.valor,
                aoMudar = viewModel::aoMudarValor,
                rotulo = "Valor da corrida",
                prefixo = "R$ ",
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoNumerico(
                    valor = uiState.kmBusca,
                    aoMudar = viewModel::aoMudarKmBusca,
                    rotulo = "Km até buscar",
                    sufixo = "km",
                    modifier = Modifier.weight(1f),
                )
                CampoNumerico(
                    valor = uiState.kmTrajeto,
                    aoMudar = viewModel::aoMudarKmTrajeto,
                    rotulo = "Km do trajeto",
                    sufixo = "km",
                    modifier = Modifier.weight(1f),
                )
            }

            CampoNumerico(
                valor = uiState.tempoMinutos,
                aoMudar = viewModel::aoMudarTempo,
                rotulo = "Tempo estimado (opcional)",
                sufixo = "min",
                apenasInteiro = true,
            )

            Text(
                text = "Usando combustível a ${formatarMoeda(config.precoCombustivel)}/L " +
                    "e consumo de ${formatarNumero(config.consumoKmL)} km/L. " +
                    "Ajuste em Configurações.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            uiState.resultado?.let { resultado ->
                Spacer(Modifier.height(4.dp))
                CartaoResultado(resultado)
                Button(
                    onClick = viewModel::salvarCorrida,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Salvar corrida")
                }
            }
        }

        SnackbarHost(hostState = snackbarHostState)
    }
}

@Composable
private fun CartaoResultado(resultado: ResultadoCalculo) {
    val corGanho = if (resultado.valeAPena) VerdePositivo else VermelhoNegativo

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = if (resultado.valeAPena) "Vale a pena 👍" else "Abaixo do seu mínimo 👎",
                color = corGanho,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Ganho líquido: ${formatarMoeda(resultado.ganhoLiquido)}",
                color = corGanho,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            LinhaResultado("Distância total", "${formatarNumero(resultado.kmTotal)} km")
            LinhaResultado("Combustível", formatarNumero(resultado.litrosConsumidos, 2) + " L")
            LinhaResultado("Custo de combustível", formatarMoeda(resultado.custoCombustivel))
            if (resultado.custoManutencao > 0) {
                LinhaResultado("Custo de manutenção", formatarMoeda(resultado.custoManutencao))
            }
            LinhaResultado("Custo total", formatarMoeda(resultado.custoTotal))
            LinhaResultado(
                "Ganho por km (líquido)",
                formatarMoeda(resultado.ganhoLiquidoPorKm) + "/km",
            )
            resultado.ganhoLiquidoPorHora?.let {
                LinhaResultado("Ganho por hora (líquido)", formatarMoeda(it) + "/h")
            }
        }
    }
}

@Composable
private fun LinhaResultado(rotulo: String, valor: String, cor: Color = Color.Unspecified) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(rotulo, style = MaterialTheme.typography.bodyMedium)
        Text(
            valor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = cor,
        )
    }
}

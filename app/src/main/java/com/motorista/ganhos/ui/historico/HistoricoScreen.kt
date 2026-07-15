package com.motorista.ganhos.ui.historico

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.motorista.ganhos.data.model.Corrida
import com.motorista.ganhos.data.model.Plataforma
import com.motorista.ganhos.ui.AppViewModelProvider
import com.motorista.ganhos.ui.theme.VerdePositivo
import com.motorista.ganhos.ui.theme.VermelhoNegativo
import com.motorista.ganhos.util.formatarDataHora
import com.motorista.ganhos.util.formatarMoeda
import com.motorista.ganhos.util.formatarNumero

@Composable
fun HistoricoScreen(
    modifier: Modifier = Modifier,
    viewModel: HistoricoViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        CartaoResumo(uiState.resumo)

        if (uiState.corridas.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Nenhuma corrida salva ainda.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(uiState.corridas, key = { it.id }) { corrida ->
                    ItemCorrida(corrida, aoDeletar = { viewModel.deletar(corrida) })
                }
            }
        }
    }
}

@Composable
private fun CartaoResumo(resumo: ResumoHistorico) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "Total líquido: ${formatarMoeda(resumo.totalLiquido)}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "${resumo.quantidade} corrida(s) · " +
                    "${formatarNumero(resumo.totalKm)} km · " +
                    "média ${formatarMoeda(resumo.mediaLiquidoPorKm)}/km",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "Bruto: ${formatarMoeda(resumo.totalBruto)}",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun ItemCorrida(corrida: Corrida, aoDeletar: () -> Unit) {
    val positivo = corrida.ganhoLiquido >= 0
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    Plataforma.porNome(corrida.plataforma).exibicao,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    formatarDataHora(corrida.dataHora),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "Corrida ${formatarMoeda(corrida.valorCorrida)} · " +
                        "${formatarNumero(corrida.kmTotal)} km · " +
                        "custo ${formatarMoeda(corrida.custoTotal)}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    formatarMoeda(corrida.ganhoLiquido),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (positivo) VerdePositivo else VermelhoNegativo,
                )
                Text(
                    "${formatarMoeda(corrida.ganhoLiquidoPorKm)}/km",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            IconButton(onClick = aoDeletar) {
                Icon(Icons.Filled.Delete, contentDescription = "Excluir corrida")
            }
        }
    }
}

package com.motorista.ganhos.ui.historico

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motorista.ganhos.data.model.Corrida
import com.motorista.ganhos.data.repository.CorridaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ResumoHistorico(
    val quantidade: Int = 0,
    val totalBruto: Double = 0.0,
    val totalLiquido: Double = 0.0,
    val totalKm: Double = 0.0,
) {
    val mediaLiquidoPorKm: Double get() = if (totalKm > 0) totalLiquido / totalKm else 0.0
}

data class HistoricoUiState(
    val corridas: List<Corrida> = emptyList(),
    val resumo: ResumoHistorico = ResumoHistorico(),
)

class HistoricoViewModel(
    private val corridaRepository: CorridaRepository,
) : ViewModel() {

    val uiState: StateFlow<HistoricoUiState> = corridaRepository.corridas
        .map { corridas ->
            HistoricoUiState(
                corridas = corridas,
                resumo = ResumoHistorico(
                    quantidade = corridas.size,
                    totalBruto = corridas.sumOf { it.valorCorrida },
                    totalLiquido = corridas.sumOf { it.ganhoLiquido },
                    totalKm = corridas.sumOf { it.kmTotal },
                ),
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoricoUiState())

    fun deletar(corrida: Corrida) = viewModelScope.launch {
        corridaRepository.deletar(corrida)
    }

    fun limparTudo() = viewModelScope.launch {
        corridaRepository.limparTudo()
    }
}

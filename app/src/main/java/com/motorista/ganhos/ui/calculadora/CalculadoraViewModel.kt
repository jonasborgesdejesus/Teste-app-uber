package com.motorista.ganhos.ui.calculadora

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motorista.ganhos.data.model.Corrida
import com.motorista.ganhos.data.model.Plataforma
import com.motorista.ganhos.data.repository.CorridaRepository
import com.motorista.ganhos.data.settings.Configuracao
import com.motorista.ganhos.data.settings.ConfiguracaoRepository
import com.motorista.ganhos.domain.CalculadoraGanhos
import com.motorista.ganhos.domain.EntradaCorrida
import com.motorista.ganhos.domain.ResultadoCalculo
import com.motorista.ganhos.util.textoParaDouble
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CalculadoraUiState(
    val plataforma: Plataforma = Plataforma.UBER,
    val valor: String = "",
    val kmBusca: String = "",
    val kmTrajeto: String = "",
    val tempoMinutos: String = "",
    val resultado: ResultadoCalculo? = null,
    val mensagemSalvo: Boolean = false,
)

class CalculadoraViewModel(
    private val corridaRepository: CorridaRepository,
    private val configuracaoRepository: ConfiguracaoRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculadoraUiState())
    val uiState: StateFlow<CalculadoraUiState> = _uiState.asStateFlow()

    val configuracao: StateFlow<Configuracao> = configuracaoRepository.configuracao
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Configuracao())

    fun aoMudarPlataforma(plataforma: Plataforma) = atualizar { it.copy(plataforma = plataforma) }
    fun aoMudarValor(valor: String) = atualizar { it.copy(valor = valor) }
    fun aoMudarKmBusca(km: String) = atualizar { it.copy(kmBusca = km) }
    fun aoMudarKmTrajeto(km: String) = atualizar { it.copy(kmTrajeto = km) }
    fun aoMudarTempo(tempo: String) = atualizar { it.copy(tempoMinutos = tempo) }

    private fun atualizar(transform: (CalculadoraUiState) -> CalculadoraUiState) {
        val novo = transform(_uiState.value).copy(mensagemSalvo = false)
        _uiState.value = novo.copy(resultado = calcular(novo))
    }

    private fun calcular(estado: CalculadoraUiState): ResultadoCalculo? {
        val valor = textoParaDouble(estado.valor) ?: return null
        val kmBusca = textoParaDouble(estado.kmBusca) ?: 0.0
        val kmTrajeto = textoParaDouble(estado.kmTrajeto) ?: 0.0
        if (valor <= 0.0 || (kmBusca + kmTrajeto) <= 0.0) return null

        val entrada = EntradaCorrida(
            valorCorrida = valor,
            kmBusca = kmBusca,
            kmTrajeto = kmTrajeto,
            tempoMinutos = estado.tempoMinutos.toIntOrNull() ?: 0,
        )
        return CalculadoraGanhos.calcular(entrada, configuracao.value.paraParametrosVeiculo())
    }

    fun salvarCorrida() {
        val estado = _uiState.value
        val resultado = estado.resultado ?: return
        val config = configuracao.value

        val corrida = Corrida(
            plataforma = estado.plataforma.name,
            valorCorrida = textoParaDouble(estado.valor) ?: 0.0,
            kmBusca = textoParaDouble(estado.kmBusca) ?: 0.0,
            kmTrajeto = textoParaDouble(estado.kmTrajeto) ?: 0.0,
            kmTotal = resultado.kmTotal,
            tempoMinutos = estado.tempoMinutos.toIntOrNull() ?: 0,
            precoCombustivel = config.precoCombustivel,
            consumoKmL = config.consumoKmL,
            custoManutencaoPorKm = config.custoManutencaoPorKm,
            custoTotal = resultado.custoTotal,
            ganhoLiquido = resultado.ganhoLiquido,
            ganhoLiquidoPorKm = resultado.ganhoLiquidoPorKm,
        )

        viewModelScope.launch {
            corridaRepository.salvar(corrida)
            _uiState.value = CalculadoraUiState(
                plataforma = estado.plataforma,
                mensagemSalvo = true,
            )
        }
    }

    fun mensagemExibida() = atualizar { it }
}

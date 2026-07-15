package com.motorista.ganhos.data.settings

import com.motorista.ganhos.domain.ParametrosVeiculo

/**
 * Configuração persistente do veículo/motorista. Os valores padrão servem como
 * ponto de partida razoável até que o usuário ajuste na tela de Configurações.
 */
data class Configuracao(
    val precoCombustivel: Double = 6.00,
    val consumoKmL: Double = 12.0,
    val custoManutencaoPorKm: Double = 0.0,
    val ganhoMinimoPorKm: Double = 1.50,
) {
    fun paraParametrosVeiculo(): ParametrosVeiculo = ParametrosVeiculo(
        precoCombustivel = precoCombustivel,
        consumoKmL = consumoKmL,
        custoManutencaoPorKm = custoManutencaoPorKm,
        ganhoMinimoPorKm = ganhoMinimoPorKm,
    )
}

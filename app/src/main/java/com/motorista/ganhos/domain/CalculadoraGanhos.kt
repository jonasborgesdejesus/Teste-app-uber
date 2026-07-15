package com.motorista.ganhos.domain

/**
 * Dados informados para uma corrida específica.
 *
 * @param valorCorrida valor oferecido pela plataforma (R$).
 * @param kmBusca distância percorrida para buscar o passageiro (km).
 * @param kmTrajeto distância do trajeto com o passageiro (km).
 * @param tempoMinutos duração total estimada da corrida em minutos (opcional).
 */
data class EntradaCorrida(
    val valorCorrida: Double,
    val kmBusca: Double,
    val kmTrajeto: Double,
    val tempoMinutos: Int = 0,
)

/**
 * Parâmetros do veículo/motorista usados no cálculo de custos.
 *
 * @param precoCombustivel preço do litro do combustível (R$/L).
 * @param consumoKmL consumo médio do carro (km rodados por litro).
 * @param custoManutencaoPorKm custo extra estimado por km (pneu, óleo, desgaste). Opcional.
 * @param ganhoMinimoPorKm ganho líquido mínimo por km para a corrida "valer a pena".
 */
data class ParametrosVeiculo(
    val precoCombustivel: Double,
    val consumoKmL: Double,
    val custoManutencaoPorKm: Double = 0.0,
    val ganhoMinimoPorKm: Double = 0.0,
)

/**
 * Resultado detalhado do cálculo de ganhos de uma corrida.
 */
data class ResultadoCalculo(
    val kmTotal: Double,
    val litrosConsumidos: Double,
    val custoCombustivel: Double,
    val custoManutencao: Double,
    val custoTotal: Double,
    val ganhoLiquido: Double,
    val ganhoBrutoPorKm: Double,
    val ganhoLiquidoPorKm: Double,
    val ganhoLiquidoPorHora: Double?,
    val valeAPena: Boolean,
)

/**
 * Calculadora pura (sem dependências de Android) que transforma o valor bruto de
 * uma corrida no ganho real, descontando combustível e manutenção.
 */
object CalculadoraGanhos {

    fun calcular(entrada: EntradaCorrida, veiculo: ParametrosVeiculo): ResultadoCalculo {
        val kmTotal = (entrada.kmBusca + entrada.kmTrajeto).coerceAtLeast(0.0)

        // Litros consumidos = distância total / consumo do carro (km por litro).
        val litros = if (veiculo.consumoKmL > 0.0) kmTotal / veiculo.consumoKmL else 0.0
        val custoCombustivel = litros * veiculo.precoCombustivel.coerceAtLeast(0.0)
        val custoManutencao = kmTotal * veiculo.custoManutencaoPorKm.coerceAtLeast(0.0)
        val custoTotal = custoCombustivel + custoManutencao

        val ganhoLiquido = entrada.valorCorrida - custoTotal
        val ganhoBrutoPorKm = if (kmTotal > 0.0) entrada.valorCorrida / kmTotal else 0.0
        val ganhoLiquidoPorKm = if (kmTotal > 0.0) ganhoLiquido / kmTotal else 0.0
        val ganhoLiquidoPorHora =
            if (entrada.tempoMinutos > 0) ganhoLiquido / (entrada.tempoMinutos / 60.0) else null

        val valeAPena = ganhoLiquidoPorKm >= veiculo.ganhoMinimoPorKm

        return ResultadoCalculo(
            kmTotal = kmTotal,
            litrosConsumidos = litros,
            custoCombustivel = custoCombustivel,
            custoManutencao = custoManutencao,
            custoTotal = custoTotal,
            ganhoLiquido = ganhoLiquido,
            ganhoBrutoPorKm = ganhoBrutoPorKm,
            ganhoLiquidoPorKm = ganhoLiquidoPorKm,
            ganhoLiquidoPorHora = ganhoLiquidoPorHora,
            valeAPena = valeAPena,
        )
    }
}

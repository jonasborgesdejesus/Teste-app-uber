package com.motorista.ganhos.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculadoraGanhosTest {

    private val veiculo = ParametrosVeiculo(
        precoCombustivel = 6.0,   // R$ 6,00 por litro
        consumoKmL = 10.0,        // 10 km por litro
        custoManutencaoPorKm = 0.0,
        ganhoMinimoPorKm = 1.5,
    )

    @Test
    fun `calcula custo de combustivel e ganho liquido`() {
        // 2 km busca + 8 km trajeto = 10 km -> 1 litro -> R$ 6,00 de combustível.
        val entrada = EntradaCorrida(valorCorrida = 20.0, kmBusca = 2.0, kmTrajeto = 8.0)

        val r = CalculadoraGanhos.calcular(entrada, veiculo)

        assertEquals(10.0, r.kmTotal, 0.001)
        assertEquals(1.0, r.litrosConsumidos, 0.001)
        assertEquals(6.0, r.custoCombustivel, 0.001)
        assertEquals(6.0, r.custoTotal, 0.001)
        assertEquals(14.0, r.ganhoLiquido, 0.001)
        assertEquals(1.4, r.ganhoLiquidoPorKm, 0.001)
    }

    @Test
    fun `inclui custo de manutencao quando informado`() {
        val comManutencao = veiculo.copy(custoManutencaoPorKm = 0.5)
        val entrada = EntradaCorrida(valorCorrida = 20.0, kmBusca = 0.0, kmTrajeto = 10.0)

        val r = CalculadoraGanhos.calcular(entrada, comManutencao)

        // Combustível 6,00 + manutenção (10 km * 0,5) 5,00 = 11,00
        assertEquals(5.0, r.custoManutencao, 0.001)
        assertEquals(11.0, r.custoTotal, 0.001)
        assertEquals(9.0, r.ganhoLiquido, 0.001)
    }

    @Test
    fun `marca vale a pena conforme ganho minimo por km`() {
        val boa = CalculadoraGanhos.calcular(
            EntradaCorrida(valorCorrida = 30.0, kmBusca = 0.0, kmTrajeto = 10.0), veiculo,
        )
        // Líquido 24,00 / 10 km = 2,40/km >= 1,50 -> vale a pena
        assertTrue(boa.valeAPena)

        val ruim = CalculadoraGanhos.calcular(
            EntradaCorrida(valorCorrida = 12.0, kmBusca = 0.0, kmTrajeto = 10.0), veiculo,
        )
        // Líquido 6,00 / 10 km = 0,60/km < 1,50 -> não vale
        assertFalse(ruim.valeAPena)
    }

    @Test
    fun `calcula ganho por hora quando ha tempo`() {
        val entrada = EntradaCorrida(
            valorCorrida = 26.0, kmBusca = 0.0, kmTrajeto = 10.0, tempoMinutos = 30,
        )
        val r = CalculadoraGanhos.calcular(entrada, veiculo)
        // Líquido 20,00 em 30 min -> R$ 40,00/hora
        assertEquals(40.0, r.ganhoLiquidoPorHora!!, 0.001)
    }

    @Test
    fun `ganho por hora e nulo sem tempo informado`() {
        val entrada = EntradaCorrida(valorCorrida = 26.0, kmBusca = 0.0, kmTrajeto = 10.0)
        assertNull(CalculadoraGanhos.calcular(entrada, veiculo).ganhoLiquidoPorHora)
    }
}

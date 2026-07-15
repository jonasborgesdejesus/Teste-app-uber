package com.motorista.ganhos.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Uma corrida registrada no histórico. Guardamos tanto os dados de entrada quanto
 * os valores já calculados (snapshot), para que o histórico não mude caso o
 * motorista altere depois o preço do combustível ou o consumo do carro.
 */
@Entity(tableName = "corridas")
data class Corrida(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val plataforma: String,
    val valorCorrida: Double,
    val kmBusca: Double,
    val kmTrajeto: Double,
    val kmTotal: Double,
    val tempoMinutos: Int,
    val precoCombustivel: Double,
    val consumoKmL: Double,
    val custoManutencaoPorKm: Double,
    val custoTotal: Double,
    val ganhoLiquido: Double,
    val ganhoLiquidoPorKm: Double,
    val dataHora: Long = System.currentTimeMillis(),
)

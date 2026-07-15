package com.motorista.ganhos.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val localeBR = Locale("pt", "BR")

/** Formata um valor como moeda em Real (ex.: R$ 12,50). */
fun formatarMoeda(valor: Double): String =
    NumberFormat.getCurrencyInstance(localeBR).format(valor)

/** Formata um número com casas decimais fixas usando vírgula (ex.: 8,5). */
fun formatarNumero(valor: Double, casas: Int = 1): String =
    String.format(localeBR, "%,.${casas}f", valor)

/**
 * Converte texto digitado em Double, ou null se inválido.
 * Aceita vírgula ou ponto como separador decimal (padrão em teclados no Brasil).
 */
fun textoParaDouble(texto: String): Double? =
    texto.trim().replace(',', '.').toDoubleOrNull()

private val formatoData = SimpleDateFormat("dd/MM/yyyy HH:mm", localeBR)

fun formatarDataHora(millis: Long): String = formatoData.format(Date(millis))

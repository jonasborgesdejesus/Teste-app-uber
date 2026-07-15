package com.motorista.ganhos.data.model

/**
 * Plataformas de corrida suportadas pelo app.
 */
enum class Plataforma(val exibicao: String) {
    UBER("Uber"),
    NOVENTA_NOVE("99"),
    INDRIVER("inDriver"),
    OUTRA("Outra");

    companion object {
        fun porNome(nome: String): Plataforma =
            entries.firstOrNull { it.name == nome } ?: OUTRA
    }
}

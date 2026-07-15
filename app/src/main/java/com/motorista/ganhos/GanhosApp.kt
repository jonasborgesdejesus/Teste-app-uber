package com.motorista.ganhos

import android.app.Application
import com.motorista.ganhos.data.local.AppDatabase
import com.motorista.ganhos.data.repository.CorridaRepository
import com.motorista.ganhos.data.settings.ConfiguracaoRepository

/**
 * Application que atua como container simples de dependências (sem framework de DI).
 */
class GanhosApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.obter(this) }
    val corridaRepository: CorridaRepository by lazy { CorridaRepository(database.corridaDao()) }
    val configuracaoRepository: ConfiguracaoRepository by lazy { ConfiguracaoRepository(this) }
}

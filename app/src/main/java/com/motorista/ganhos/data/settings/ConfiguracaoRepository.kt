package com.motorista.ganhos.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "configuracao")

/**
 * Guarda a configuração do veículo usando DataStore (Preferences).
 */
class ConfiguracaoRepository(private val context: Context) {

    private object Chaves {
        val PRECO_COMBUSTIVEL = doublePreferencesKey("preco_combustivel")
        val CONSUMO_KM_L = doublePreferencesKey("consumo_km_l")
        val CUSTO_MANUTENCAO_KM = doublePreferencesKey("custo_manutencao_km")
        val GANHO_MINIMO_KM = doublePreferencesKey("ganho_minimo_km")
    }

    val configuracao: Flow<Configuracao> = context.dataStore.data.map { prefs ->
        val padrao = Configuracao()
        Configuracao(
            precoCombustivel = prefs[Chaves.PRECO_COMBUSTIVEL] ?: padrao.precoCombustivel,
            consumoKmL = prefs[Chaves.CONSUMO_KM_L] ?: padrao.consumoKmL,
            custoManutencaoPorKm = prefs[Chaves.CUSTO_MANUTENCAO_KM] ?: padrao.custoManutencaoPorKm,
            ganhoMinimoPorKm = prefs[Chaves.GANHO_MINIMO_KM] ?: padrao.ganhoMinimoPorKm,
        )
    }

    suspend fun salvar(config: Configuracao) {
        context.dataStore.edit { prefs ->
            prefs[Chaves.PRECO_COMBUSTIVEL] = config.precoCombustivel
            prefs[Chaves.CONSUMO_KM_L] = config.consumoKmL
            prefs[Chaves.CUSTO_MANUTENCAO_KM] = config.custoManutencaoPorKm
            prefs[Chaves.GANHO_MINIMO_KM] = config.ganhoMinimoPorKm
        }
    }
}

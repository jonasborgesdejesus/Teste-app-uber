package com.motorista.ganhos.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.motorista.ganhos.GanhosApp
import com.motorista.ganhos.ui.calculadora.CalculadoraViewModel
import com.motorista.ganhos.ui.config.ConfiguracaoViewModel
import com.motorista.ganhos.ui.historico.HistoricoViewModel

/**
 * Fábrica central de ViewModels, ligando cada um aos repositórios do [GanhosApp].
 */
object AppViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            CalculadoraViewModel(
                corridaRepository = ganhosApp().corridaRepository,
                configuracaoRepository = ganhosApp().configuracaoRepository,
            )
        }
        initializer {
            HistoricoViewModel(corridaRepository = ganhosApp().corridaRepository)
        }
        initializer {
            ConfiguracaoViewModel(configuracaoRepository = ganhosApp().configuracaoRepository)
        }
    }
}

private fun CreationExtras.ganhosApp(): GanhosApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GanhosApp

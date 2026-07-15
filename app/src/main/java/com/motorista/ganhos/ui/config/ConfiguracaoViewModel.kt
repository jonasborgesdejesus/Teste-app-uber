package com.motorista.ganhos.ui.config

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motorista.ganhos.data.settings.Configuracao
import com.motorista.ganhos.data.settings.ConfiguracaoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ConfiguracaoViewModel(
    private val configuracaoRepository: ConfiguracaoRepository,
) : ViewModel() {

    val configuracao: StateFlow<Configuracao> = configuracaoRepository.configuracao
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Configuracao())

    fun salvar(config: Configuracao) = viewModelScope.launch {
        configuracaoRepository.salvar(config)
    }
}

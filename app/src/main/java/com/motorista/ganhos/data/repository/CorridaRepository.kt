package com.motorista.ganhos.data.repository

import com.motorista.ganhos.data.local.CorridaDao
import com.motorista.ganhos.data.model.Corrida
import kotlinx.coroutines.flow.Flow

class CorridaRepository(private val dao: CorridaDao) {

    val corridas: Flow<List<Corrida>> = dao.observarTodas()

    suspend fun salvar(corrida: Corrida): Long = dao.inserir(corrida)

    suspend fun deletar(corrida: Corrida) = dao.deletar(corrida)

    suspend fun limparTudo() = dao.limparTudo()
}

package com.motorista.ganhos.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.motorista.ganhos.data.model.Corrida
import kotlinx.coroutines.flow.Flow

@Dao
interface CorridaDao {

    @Insert
    suspend fun inserir(corrida: Corrida): Long

    @Delete
    suspend fun deletar(corrida: Corrida)

    @Query("SELECT * FROM corridas ORDER BY dataHora DESC")
    fun observarTodas(): Flow<List<Corrida>>

    @Query("DELETE FROM corridas")
    suspend fun limparTudo()
}

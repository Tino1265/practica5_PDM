package com.example.practica5_pdm

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PartidaDao {
    @Insert
    suspend fun insertarPartida(partida: Partida)
    @Update
    suspend fun actualizarPartida(partida: Partida)
    @Delete
    suspend fun eliminarPartida(partida: Partida)
    @Query("SELECT * from PartidaInfo WHERE id=:id")
    fun getPartida(id: Int): Flow<Partida>
    @Query("SELECT * from PartidaInfo")
    fun getAllPartidas(): Flow<List<Partida>>
    @Query("SELECT * FROM PartidaInfo ORDER BY matches DESC")
    fun getAllPartidasOrdenadas(): Flow<List<Partida>>
}
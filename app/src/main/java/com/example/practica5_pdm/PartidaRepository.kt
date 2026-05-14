package com.example.practica5_pdm

import kotlinx.coroutines.flow.Flow

class PartidaRepository(private  val partidaDao: PartidaDao) {
    suspend fun insertarPartida(partida: Partida){
        partidaDao.insertarPartida(partida)
    }
    suspend fun actualizarPartida(partida: Partida){
        partidaDao.actualizarPartida(partida)
    }
    suspend fun eliminarPartida(partida: Partida){
        partidaDao.eliminarPartida(partida)
    }
    fun getPartida(id: Int): Flow<Partida> {
        return partidaDao.getPartida(id)
    }
    fun getAllPartidas(): Flow<List<Partida>>{
        return partidaDao.getAllPartidas()
    }
    fun obtenerTodasLasPartidasOrdenadas(): Flow<List<Partida>>{
        return  partidaDao.getAllPartidasOrdenadas()
    }
}
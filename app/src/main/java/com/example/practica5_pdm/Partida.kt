package com.example.practica5_pdm

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "PartidaInfo")
data class Partida (
    @PrimaryKey(autoGenerate = true)
    val id:Int = 0,
    @ColumnInfo(name = "fecha")
    val fechaHora:Long = System.currentTimeMillis(),
    @ColumnInfo(name = "matches")
    val matchesEncontrados: Int,
    val columnas:Int,
    val renglones: Int
)
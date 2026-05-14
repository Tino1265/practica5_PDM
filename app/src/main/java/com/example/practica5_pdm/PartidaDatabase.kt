package com.example.practica5_pdm

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Partida::class], version = 1, exportSchema = false)
abstract class PartidaDatabase: RoomDatabase() {
    abstract fun partidaDao(): PartidaDao
    companion object{
        @Volatile
        private var instance: PartidaDatabase ?= null
        fun getDatabase(context: Context): PartidaDatabase{
            return instance ?: synchronized(this){
                Room.databaseBuilder(context,
                    PartidaDatabase::class.java,
                    "Partida_database").fallbackToDestructiveMigration().
                        build().also { instance = it }
            }
        }
    }
}
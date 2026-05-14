package com.example.practica5_pdm

data class Casilla(var valor: Int,var emparejado: Boolean = false,
    val seleccionada: Boolean = false, val fila: Int = 0, val columna: Int = 0): Comparable<Casilla>{
    override fun compareTo(other: Casilla): Int {
        return when {
            this.valor == other.valor -> 0
            this.valor + other.valor == 10->0
            else -> 1
        }
    }
    fun concordaCon(other: Casilla): Boolean = this.compareTo(other) == 0
    }
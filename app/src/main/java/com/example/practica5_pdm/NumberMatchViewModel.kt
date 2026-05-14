package com.example.practica5_pdm

import android.R
import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NumberMatchViewModel(application: Application): AndroidViewModel(application) {
    private val _filas = MutableStateFlow<String>("")
    private val _columnas = MutableStateFlow<String>("")
    val filas: StateFlow<String> = _filas.asStateFlow();
    val columnas: StateFlow<String> = _columnas.asStateFlow()
    fun modificarFilas(x: String){
        _filas.value = x;
    }
    fun modificarColumnas(x: String){
        _columnas.value = x;
    }
    private val _tablero = MutableStateFlow<List<List<Casilla>>>(emptyList())
    val tablero: StateFlow<List<List<Casilla>>> = _tablero.asStateFlow();
    private val _casillaSeleccionada = MutableStateFlow<Pair<Int, Int>?>(null)
    private val _matchesEncontrados = MutableStateFlow(0)
    val matchesEncontrados = _matchesEncontrados.asStateFlow()
    private val _matchesPendientes = MutableStateFlow(0);
    val matchesPendientes: StateFlow<Int> = _matchesPendientes.asStateFlow()
    private  val _juegoTerminado = MutableStateFlow(false)
    val juegoTerminado: StateFlow<Boolean> = _juegoTerminado.asStateFlow()
    private val _pista = MutableStateFlow<Pair<Pair<Int,Int>, Pair<Int,Int>>?>(null)
    val pista: StateFlow<Pair<Pair<Int,Int>, Pair<Int,Int>>?> = _pista.asStateFlow()
    private val historial = ArrayDeque<List<List<Casilla>>>()
    fun generarTablero(fila: Int, columna: Int) {
        val newTablero = List(fila) { i ->
            List(columna) { j ->
                Casilla(valor = (1..9).random(), fila = i, columna = j)
            }
        }
        _tablero.value = newTablero
        _matchesPendientes.value = contarMatchesDisponibles(newTablero)
        _matchesEncontrados.value = 0
        _juegoTerminado.value = false
        historial.clear()
    }

    private fun actualizarSeleccion(fila: Int, columna: Int, seleccionada: Boolean) {
        _tablero.value = _tablero.value.mapIndexed { i, filaLista ->
            filaLista.mapIndexed { j, casilla ->
                if (i == fila && j == columna) casilla.copy(seleccionada = seleccionada)
                else casilla
            }
        }
    }
    private fun eliminarPar(filaA: Int, colA: Int, filaB: Int, colB: Int) {
        _tablero.value = _tablero.value.mapIndexed { i, filaLista ->
            filaLista.mapIndexed { j, casilla ->
                if ((i == filaA && j == colA) || (i == filaB && j == colB))
                    casilla.copy(emparejado = true, seleccionada = false)
                else casilla
            }
        }
        _matchesPendientes.value = contarMatchesDisponibles(_tablero.value)
    }
    private fun sonAdyacentes(
        filaA: Int, colA: Int,
        filaB: Int, colB: Int,
        tablero: List<List<Casilla>>
    ): Boolean {
        val columnas = tablero[0].size
        val posA = filaA * columnas + colA
        val posB = filaB * columnas + colB
        if (posA == posB) return false

        val min = minOf(posA, posB)
        val max = maxOf(posA, posB)
        val plano = tablero.flatten()

        if (filaA == filaB) {
            for (i in min + 1 until max) {
                if (!plano[i].emparejado) return false
            }
            return true
        }

        if (colA == colB) {
            val filaMin = minOf(filaA, filaB)
            val filaMax = maxOf(filaA, filaB)
            for (f in filaMin + 1 until filaMax) {
                if (!tablero[f][colA].emparejado) return false
            }
            return true
        }

        val diffFila = Math.abs(filaA - filaB)
        val diffCol = Math.abs(colA - colB)
        if (diffFila == 1 && diffCol == 1) return true

        var hayNoEmparejadoEnMedio = false
        for (i in min + 1 until max) {
            if (!plano[i].emparejado) {
                hayNoEmparejadoEnMedio = true
                break
            }
        }
        if (!hayNoEmparejadoEnMedio) return true

        return false
    }
    fun deshacer() {
        if (historial.isNotEmpty()) {
            _tablero.value = historial.removeLast()
            _matchesEncontrados.value = (_matchesEncontrados.value - 1).coerceAtLeast(0)
            _matchesPendientes.value = contarMatchesDisponibles(_tablero.value)
            _juegoTerminado.value = false
        }
    }
    fun limpiarPista() { _pista.value = null }
    fun darPista() {
        val tablero = _tablero.value
        val plano = tablero.flatten().withIndex()
            .filter { !it.value.emparejado }
        for (a in plano) {
            for (b in plano) {
                if (a.index >= b.index) continue
                if (a.value.concordaCon(b.value)) {
                    val colCount = tablero[0].size
                    val filaA = a.index / colCount
                    val colA = a.index % colCount
                    val filaB = b.index / colCount
                    val colB = b.index % colCount
                    if (sonAdyacentes(filaA, colA, filaB, colB, tablero)) {
                        _pista.value = Pair(Pair(filaA, colA), Pair(filaB, colB))
                        return
                    }
                }
            }
        }
        _pista.value = null
    }
    fun seleccionarCasilla(fila: Int, columna: Int) {
        val tableroActual = _tablero.value
        if (tableroActual.isEmpty()) return
        val casilla = tableroActual[fila][columna]
        if (casilla.emparejado) return

        val seleccionActual = _casillaSeleccionada.value

        if (seleccionActual == null) {
            _casillaSeleccionada.value = Pair(fila, columna)
            actualizarSeleccion(fila, columna, true)
        } else {
            val (filaA, colA) = seleccionActual
            if (filaA == fila && colA == columna) {
                _casillaSeleccionada.value = null
                actualizarSeleccion(fila, columna, false)
                return
            }
            val casillaA = tableroActual[filaA][colA]
            val casillaB = tableroActual[fila][columna]

            if (casillaA.concordaCon(casillaB) &&
                sonAdyacentes(filaA, colA, fila, columna, tableroActual)) {

                historial.addLast(_tablero.value)
                eliminarPar(filaA, colA, fila, columna)
                _matchesEncontrados.value++
                _casillaSeleccionada.value = null
                verificarFinDeJuego()
            } else {
                actualizarSeleccion(filaA, colA, false)
                _casillaSeleccionada.value = Pair(fila, columna)
                actualizarSeleccion(fila, columna, true)
            }
        }
    }
    private fun contarMatchesDisponibles(tablero: List<List<Casilla>>): Int {
        if (tablero.isEmpty()) return 0
        val plano = tablero.flatten()
        val colCount = tablero[0].size
        var count = 0

        for (i in plano.indices) {
            if (plano[i].emparejado) continue
            for (j in i + 1 until plano.size) {
                if (plano[j].emparejado) continue
                val filaA = i / colCount
                val colA = i % colCount
                val filaB = j / colCount
                val colB = j % colCount
                if (plano[i].concordaCon(plano[j]) &&
                    sonAdyacentes(filaA, colA, filaB, colB, tablero)) {
                    count++
                }
            }
        }
        return count
    }
    private fun verificarFinDeJuego() {
        if (contarMatchesDisponibles(_tablero.value) == 0) {
            _juegoTerminado.value = true
            val partida = Partida(
                fechaHora = System.currentTimeMillis(),
                matchesEncontrados = _matchesEncontrados.value,
                columnas = _tablero.value[0].size,
                renglones = _tablero.value.size
            )
            nuevaPartida(partida)
        }
    }
    //database
    private val repository: PartidaRepository
    init {
        val db = PartidaDatabase.getDatabase(application)
        repository = PartidaRepository(db.partidaDao())
    }
    fun nuevaPartida(partida: Partida){
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertarPartida(partida)
        }
    }
    fun actualizarPartida(partida: Partida){
        viewModelScope.launch(Dispatchers.IO) {
            repository.actualizarPartida(partida)
        }
    }
    fun eliminarPartida(partida: Partida){
        viewModelScope.launch(Dispatchers.IO) {
            repository.eliminarPartida(partida)
        }
    }
    fun obtenerPartida(id: Int): StateFlow<Partida?>{
        return repository.getPartida(id)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
    }
    fun obtenerTodasLasPartidas(): StateFlow<List<Partida>>{
        return repository.getAllPartidas().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }
    fun obtenerPartidasPorFechas(): StateFlow<List<Partida>>{
        return repository.obtenerTodasLasPartidasOrdenadas().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

}



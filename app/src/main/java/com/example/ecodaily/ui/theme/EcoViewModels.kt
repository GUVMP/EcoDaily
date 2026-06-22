package com.example.ecodaily.ui.theme

import android.app.Application
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val ctx = app.applicationContext
    private val _isLoggedIn = MutableStateFlow<Boolean?>(null)
    val isLoggedIn: StateFlow<Boolean?> = _isLoggedIn.asStateFlow()

    init {
        viewModelScope.launch {
            ctx.dataStore.data.collect { prefs -> _isLoggedIn.value = prefs[PrefKeys.IS_LOGGED_IN] ?: false }
        }
    }
    fun login(email: String) {
        viewModelScope.launch {
            val username = email.substringBefore("@").replaceFirstChar { it.uppercase() }
            ctx.dataStore.edit { prefs ->
                prefs[PrefKeys.IS_LOGGED_IN] = true
                prefs[PrefKeys.USERNAME] = username
            }
        }
    }
    fun logout() {
        viewModelScope.launch { ctx.dataStore.edit { it.clear() } }
    }
}

class DashboardViewModel(app: Application) : AndroidViewModel(app) {
    private val ctx = app.applicationContext

    private val baseRetos = listOf(
        Reto(1, "Ducha de 5 minutos", "Reduce tu consumo de agua.", 100, RetoCategory.AGUA, aguaSalvada = 50),
        Reto(2, "Usa transporte público", "Sustituye el auto por metro.", 150, RetoCategory.MOVILIDAD, co2Evitado = 5),
        Reto(3, "Reciclar envases", "Separa vidrio, plástico y papel.", 80, RetoCategory.RESIDUOS, residuosReciclados = 2),
        Reto(4, "Apagar luces al salir", "Verifica que los cuartos queden sin luz.", 60, RetoCategory.ENERGIA, co2Evitado = 2),
        Reto(5, "Bolsa reutilizable", "Haz tus compras con bolsa de tela.", 70, RetoCategory.RESIDUOS, residuosReciclados = 1),
        Reto(6, "Cuida una planta", "Riega o cuida una planta.", 120, RetoCategory.NATURALEZA, co2Evitado = 1)
    )

    val retos: StateFlow<List<Reto>> = ctx.dataStore.data.map { prefs ->
        val completados = prefs[PrefKeys.COMPLETED_RETOS] ?: emptySet()
        baseRetos.map { reto -> reto.copy(completado = completados.contains(reto.id.toString())) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, baseRetos)

    val totalPoints = ctx.dataStore.data.map { it[PrefKeys.TOTAL_POINTS] ?: 0 }.stateIn(viewModelScope, SharingStarted.Lazily, 0)
    val userName = ctx.dataStore.data.map { it[PrefKeys.USERNAME] ?: "Innovador Verde" }.stateIn(viewModelScope, SharingStarted.Lazily, "Innovador Verde")

    fun toggleReto(retoId: Int, isChecked: Boolean) {
        val reto = baseRetos.find { it.id == retoId } ?: return
        viewModelScope.launch {
            ctx.dataStore.edit { prefs ->
                val completados = prefs[PrefKeys.COMPLETED_RETOS]?.toMutableSet() ?: mutableSetOf()
                val wasCompleted = completados.contains(retoId.toString())

                if (isChecked && !wasCompleted) {
                    completados.add(retoId.toString())
                    prefs[PrefKeys.TOTAL_POINTS] = (prefs[PrefKeys.TOTAL_POINTS] ?: 0) + reto.puntos
                    prefs[PrefKeys.TOTAL_WATER] = (prefs[PrefKeys.TOTAL_WATER] ?: 0) + reto.aguaSalvada
                    prefs[PrefKeys.TOTAL_CO2] = (prefs[PrefKeys.TOTAL_CO2] ?: 0) + reto.co2Evitado
                    prefs[PrefKeys.TOTAL_WASTE] = (prefs[PrefKeys.TOTAL_WASTE] ?: 0) + reto.residuosReciclados
                } else if (!isChecked && wasCompleted) {
                    completados.remove(retoId.toString())
                    prefs[PrefKeys.TOTAL_POINTS] = ((prefs[PrefKeys.TOTAL_POINTS] ?: 0) - reto.puntos).coerceAtLeast(0)
                    prefs[PrefKeys.TOTAL_WATER] = ((prefs[PrefKeys.TOTAL_WATER] ?: 0) - reto.aguaSalvada).coerceAtLeast(0)
                    prefs[PrefKeys.TOTAL_CO2] = ((prefs[PrefKeys.TOTAL_CO2] ?: 0) - reto.co2Evitado).coerceAtLeast(0)
                    prefs[PrefKeys.TOTAL_WASTE] = ((prefs[PrefKeys.TOTAL_WASTE] ?: 0) - reto.residuosReciclados).coerceAtLeast(0)
                }
                prefs[PrefKeys.COMPLETED_RETOS] = completados
            }
        }
    }
}

class ComunidadViewModel(app: Application) : AndroidViewModel(app) {
    private val ctx = app.applicationContext
    private val amigos = listOf(RankingEntry("f1", "Sofía Ramírez", 570, "🥇"), RankingEntry("f2", "Emilio Vega", 440, "🥉"), RankingEntry("f3", "Laura Castillo", 370, "🌿"), RankingEntry("f4", "Andrés Morales", 100, "🌍"))

    val ranking = combine(
        ctx.dataStore.data.map { it[PrefKeys.TOTAL_POINTS] ?: 0 },
        ctx.dataStore.data.map { it[PrefKeys.USERNAME] ?: "Tú" }
    ) { puntos, nombre ->
        val yo = RankingEntry("me", nombre.ifBlank { "Tú" }, puntos, "🥈", true)
        (amigos + yo).sortedByDescending { it.ecoPoints }
    }.stateIn(viewModelScope, SharingStarted.Lazily, amigos)
}
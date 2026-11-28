package com.example.practica12.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica12.data.NamedResource
import com.example.practica12.data.PokeRepository
import com.example.practica12.data.PokemonDetailResponse
import kotlinx.coroutines.launch

class PokeViewModel : ViewModel() {
    private val repository = PokeRepository()

    var types = mutableStateOf<List<NamedResource>>(emptyList())
        private set
    var pokemon = mutableStateOf<List<NamedResource>>(emptyList())
        private set
    var selectedPokemon = mutableStateOf<PokemonDetailResponse?>(null)
        private set
    var loading = mutableStateOf(false)
        private set
    var error = mutableStateOf<String?>(null)
        private set

    init {
        loadTypes()
    }

    fun loadTypes() {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            try {
                types.value = repository.getTypes().results
            } catch (_: Exception) {
                error.value = "No fue posible cargar los tipos. Verifica tu conexión."
            } finally {
                loading.value = false
            }
        }
    }

    fun loadPokemonByType(id: String) {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            pokemon.value = emptyList()
            try {
                pokemon.value = repository.getPokemonByType(id).pokemon.map { it.pokemon }
            } catch (_: Exception) {
                error.value = "No fue posible cargar los Pokémon de este tipo."
            } finally {
                loading.value = false
            }
        }
    }

    fun loadPokemonDetail(id: String) {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            selectedPokemon.value = null
            try {
                selectedPokemon.value = repository.getPokemonDetail(id)
            } catch (_: Exception) {
                error.value = "No fue posible cargar el detalle del Pokémon."
            } finally {
                loading.value = false
            }
        }
    }

    fun clearError() {
        error.value = null
    }
}

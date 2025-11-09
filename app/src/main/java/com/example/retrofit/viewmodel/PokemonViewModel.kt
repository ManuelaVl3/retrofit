package com.example.retrofit.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.retrofit.data.api.RetrofitInstance
import com.example.retrofit.data.model.PokemonBasic
import com.example.retrofit.data.model.PokemonDetail
import kotlinx.coroutines.launch

sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

class PokemonViewModel : ViewModel() {
    
    var pokemonListState by mutableStateOf<UiState<List<PokemonBasic>>>(UiState.Idle)
        private set
    
    var pokemonDetailState by mutableStateOf<UiState<PokemonDetail>>(UiState.Idle)
        private set
    
    init {
        loadPokemonList()
    }
    
    fun loadPokemonList(limit: Int = 50, offset: Int = 0) {
        viewModelScope.launch {
            pokemonListState = UiState.Loading
            try {
                val response = RetrofitInstance.pokeApiService.getPokemonList(limit, offset)
                pokemonListState = UiState.Success(response.results)
            } catch (e: Exception) {
                pokemonListState = UiState.Error(
                    e.message ?: "Error desconocido al cargar la lista de pokémon"
                )
            }
        }
    }
    
    fun loadPokemonDetail(name: String) {
        viewModelScope.launch {
            pokemonDetailState = UiState.Loading
            try {
                val detail = RetrofitInstance.pokeApiService.getPokemonDetail(name)
                pokemonDetailState = UiState.Success(detail)
            } catch (e: Exception) {
                pokemonDetailState = UiState.Error(
                    e.message ?: "Error desconocido al cargar los detalles del pokémon"
                )
            }
        }
    }
    
    fun clearPokemonDetail() {
        pokemonDetailState = UiState.Idle
    }
}


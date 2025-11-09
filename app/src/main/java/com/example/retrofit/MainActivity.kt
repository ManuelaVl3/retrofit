package com.example.retrofit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.retrofit.ui.screens.PokemonDetailScreen
import com.example.retrofit.ui.screens.PokemonListScreen
import com.example.retrofit.ui.theme.RetrofitTheme
import com.example.retrofit.viewmodel.PokemonViewModel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RetrofitTheme {
                PokemonApp()
            }
        }
    }
}


@Composable
fun PokemonApp(
    viewModel: PokemonViewModel = viewModel()
) {
    var selectedPokemon by remember { mutableStateOf<String?>(null) }
    
    if (selectedPokemon == null) {
        PokemonListScreen(
            uiState = viewModel.pokemonListState,
            onPokemonClick = { pokemonName ->
                selectedPokemon = pokemonName
                viewModel.loadPokemonDetail(pokemonName)
            },
            onRetry = {
                viewModel.loadPokemonList()
            }
        )
    } else {
        PokemonDetailScreen(
            uiState = viewModel.pokemonDetailState,
            onBackClick = {
                selectedPokemon = null
                viewModel.clearPokemonDetail()
            }
        )
    }
}
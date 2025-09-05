package com.example.ejemplo3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Retrofit
        val retrofit = Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val api = retrofit.create(PokemonApi::class.java)

        setContent {
            MaterialTheme {
                var pokemons by remember { mutableStateOf<List<Pokemon>>(emptyList()) }
                var isLoading by remember { mutableStateOf(true) }

                // Efecto que se lanza al inicio
                LaunchedEffect(Unit) {
                    api.getPokemons().enqueue(object : Callback<PokemonResponse> {
                        override fun onResponse(
                            call: Call<PokemonResponse>,
                            response: Response<PokemonResponse>
                        ) {
                            if (response.isSuccessful) {
                                pokemons = response.body()?.results ?: emptyList()
                                println(" Recibidos ${pokemons.size} pokemones")
                            } else {
                                println(" Error en la API: ${response.code()}")
                            }
                            isLoading = false
                        }

                        override fun onFailure(call: Call<PokemonResponse>, t: Throwable) {
                            println(" Falló la API: ${t.message}")
                            isLoading = false
                        }
                    })
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isLoading -> CircularProgressIndicator()
                            pokemons.isEmpty() -> Text("No se recibieron pokemones")
                            else -> LazyColumn(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                items(pokemons) { pokemon ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(8.dp),
                                        elevation = CardDefaults.cardElevation(4.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp)
                                        ) {
                                            Text(
                                                text = pokemon.name.replaceFirstChar { it.uppercase() },
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                            Text(
                                                text = pokemon.url,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
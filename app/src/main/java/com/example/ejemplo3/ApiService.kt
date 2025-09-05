package com.example.ejemplo3

import retrofit2.Call
import retrofit2.http.GET

interface PokemonApi {
    @GET("pokemon?limit=11")
    fun getPokemons(): Call<PokemonResponse>
}

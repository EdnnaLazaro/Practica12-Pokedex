package com.example.practica12.data
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PokeRepository {
    private val api = Retrofit.Builder()
        .baseUrl("https://pokeapi.co/api/v2/")
        .addConverterFactory(GsonConverterFactory.create())
        .build().create(PokeApi::class.java)
    suspend fun getTypes() = api.getTypes()
    suspend fun getPokemonByType(id: String) = api.getPokemonByType(id)
    suspend fun getPokemonDetail(id: String) = api.getPokemonDetail(id)
}

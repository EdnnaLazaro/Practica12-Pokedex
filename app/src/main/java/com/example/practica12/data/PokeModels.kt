package com.example.practica12.data
import com.google.gson.annotations.SerializedName

data class NamedResource(val name: String, val url: String)
data class TypeListResponse(val results: List<NamedResource>)
data class PokemonInType(val pokemon: NamedResource, val slot: Int)
data class TypeDetailResponse(val pokemon: List<PokemonInType>)
data class PokemonDetailResponse(
    val id: Int, val name: String, val height: Int, val weight: Int,
    val sprites: PokemonSprites, val types: List<PokemonType>, val stats: List<PokemonStat>
)
data class PokemonSprites(@SerializedName("other") val other: SpriteOther?)
data class SpriteOther(@SerializedName("official-artwork") val officialArtwork: OfficialArtwork?)
data class OfficialArtwork(@SerializedName("front_default") val frontDefault: String?)
data class PokemonType(val slot: Int, val type: NamedResource)
data class PokemonStat(@SerializedName("base_stat") val baseStat: Int, val stat: NamedResource)

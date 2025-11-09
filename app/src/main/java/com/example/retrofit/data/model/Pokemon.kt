package com.example.retrofit.data.model

import com.google.gson.annotations.SerializedName


data class PokemonListResponse(
    @SerializedName("count")
    val count: Int,
    @SerializedName("next")
    val next: String?,
    @SerializedName("previous")
    val previous: String?,
    @SerializedName("results")
    val results: List<PokemonBasic>
)

data class PokemonBasic(
    @SerializedName("name")
    val name: String,
    @SerializedName("url")
    val url: String
) {
    val id: Int
        get() = url.trimEnd('/').split("/").last().toInt()
}

data class PokemonDetail(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("height")
    val height: Int,
    @SerializedName("weight")
    val weight: Int,
    @SerializedName("sprites")
    val sprites: PokemonSprites,
    @SerializedName("types")
    val types: List<PokemonTypeSlot>,
    @SerializedName("abilities")
    val abilities: List<PokemonAbilitySlot>,
    @SerializedName("stats")
    val stats: List<PokemonStat>
)

data class PokemonSprites(
    @SerializedName("front_default")
    val frontDefault: String?,
    @SerializedName("other")
    val other: OtherSprites?
)

data class OtherSprites(
    @SerializedName("official-artwork")
    val officialArtwork: OfficialArtwork?
)

data class OfficialArtwork(
    @SerializedName("front_default")
    val frontDefault: String?
)

data class PokemonTypeSlot(
    @SerializedName("slot")
    val slot: Int,
    @SerializedName("type")
    val type: PokemonType
)

data class PokemonType(
    @SerializedName("name")
    val name: String
)

data class PokemonAbilitySlot(
    @SerializedName("ability")
    val ability: PokemonAbility,
    @SerializedName("is_hidden")
    val isHidden: Boolean
)

data class PokemonAbility(
    @SerializedName("name")
    val name: String
)

data class PokemonStat(
    @SerializedName("base_stat")
    val baseStat: Int,
    @SerializedName("stat")
    val stat: Stat
)

data class Stat(
    @SerializedName("name")
    val name: String
)


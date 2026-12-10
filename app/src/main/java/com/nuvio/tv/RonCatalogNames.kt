package com.nuvio.tv

/**
 * ron1n-tv: i nomi inglesi più comuni dei cataloghi degli addon, in italiano (righe della Home).
 * I nomi che non conosce restano come li manda l'addon; un titolo scelto a mano vince sempre.
 */
object RonCatalogNames {
    private val names = mapOf(
        "trending" to "Di tendenza",
        "trending movies" to "Film di tendenza",
        "trending series" to "Serie di tendenza",
        "trending shows" to "Serie di tendenza",
        "trending now" to "Di tendenza ora",
        "popular" to "Popolari",
        "popular movies" to "Film popolari",
        "popular series" to "Serie popolari",
        "popular shows" to "Serie popolari",
        "top rated" to "I più votati",
        "top rated movies" to "Film più votati",
        "top rated series" to "Serie più votate",
        "top" to "I migliori",
        "featured" to "In evidenza",
        "new" to "Novità",
        "new movies" to "Nuovi film",
        "new series" to "Nuove serie",
        "latest" to "Ultime uscite",
        "latest movies" to "Ultimi film",
        "latest series" to "Ultime serie",
        "upcoming" to "In arrivo",
        "now playing" to "Al cinema",
        "in theaters" to "Al cinema",
        "airing today" to "In onda oggi",
        "on the air" to "In onda",
        "recently added" to "Aggiunti di recente",
        "most watched" to "I più visti",
        "movies" to "Film",
        "series" to "Serie TV",
        "tv shows" to "Serie TV",
        "anime" to "Anime",
        "documentaries" to "Documentari",
        "kids" to "Bambini",
        "watchlist" to "Da guardare",
        "continue watching" to "Continua a guardare",
        "year" to "Anno",
        "language" to "Lingua",
        "genres" to "Generi"
    )

    fun it(name: String): String = names[name.trim().lowercase()] ?: name
}

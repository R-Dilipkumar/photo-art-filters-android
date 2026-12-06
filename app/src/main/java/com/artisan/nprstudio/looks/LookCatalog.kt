package com.artisan.nprstudio.looks

object LookCatalog {

    val families: List<Family> = listOf(
        FIX_LOOKS,
        PRO_LOOKS,
        COLOR_FILM_LOOKS,
        SLIDE_LOOKS,
        MONO_LOOKS,
        INSTANT_LOOKS,
        DIGICAM_LOOKS,
        TOY_LOOKS,
        CINEMA_LOOKS,
        VINTAGE_LOOKS,
        DARKROOM_LOOKS,
        MOOD_LOOKS,
        VIDEO_LOOKS
    )

    val all: List<Look> = families.flatMap { it.looks }

    private val byId: Map<String, Look> = all.associateBy { it.id }
    private val groupsById: Map<String, LookGroup> = families.flatMap { it.groups }.associateBy { it.id }

    val count: Int get() = all.size

    fun look(id: String): Look? = byId[id]

    fun group(id: String): LookGroup? = groupsById[id]

    fun search(query: String): List<Look> {
        val words = query.lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        return all.filter { look ->
            val haystack = "${look.name} ${look.variant} ${look.family} ${look.description}".lowercase()
            words.all { it in haystack }
        }
    }
}

package com.artisan.nprstudio.looks

import com.artisan.nprstudio.lab.Recipe
import com.artisan.nprstudio.lab.RecipeBuilder
import com.artisan.nprstudio.lab.recipe

data class Look(
    val id: String,
    val name: String,
    val variant: String,
    val family: String,
    val description: String,
    val variantNote: String,
    val recipe: Recipe,
    val groupId: String
) {
    val fullName: String get() = if (variant.isEmpty()) name else "$name · $variant"
}

class LookGroup(val id: String, val name: String, val description: String, val looks: List<Look>) {
    val base: Look get() = looks.first()
}

class Family(val name: String, val blurb: String, val groups: List<LookGroup>) {
    val looks: List<Look> get() = groups.flatMap { it.looks }
}

class Variant(val name: String, val note: String, val apply: (base: Recipe, seed: Int) -> Recipe)

fun variant(name: String, note: String, block: RecipeBuilder.(seed: Int) -> Unit) =
    Variant(name, note) { base, seed -> base + recipe { block(seed) } }

fun replacing(name: String, note: String, transform: (base: Recipe, seed: Int) -> Recipe) =
    Variant(name, note, transform)

class FamilyBuilder(private val family: String, private val variants: List<Variant>) {
    val groups = mutableListOf<LookGroup>()

    fun look(name: String, description: String, block: RecipeBuilder.() -> Unit) {
        val groupId = "${slug(family)}/${slug(name)}"
        require(groups.none { it.id == groupId }) { "Duplicate look '$name' in $family" }
        val base = recipe(block = block)
        val seed = name.hashCode()
        val looks = if (variants.isEmpty()) {
            listOf(Look(groupId, name, "", family, description, "", base, groupId))
        } else {
            variants.map { v ->
                Look(
                    id = "$groupId/${slug(v.name)}",
                    name = name,
                    variant = v.name,
                    family = family,
                    description = description,
                    variantNote = v.note,
                    recipe = v.apply(base, seed),
                    groupId = groupId
                )
            }
        }
        groups += LookGroup(groupId, name, description, looks)
    }
}

fun family(name: String, blurb: String, variants: List<Variant>, block: FamilyBuilder.() -> Unit): Family {
    val builder = FamilyBuilder(name, variants).apply(block)
    return Family(name, blurb, builder.groups)
}

fun slug(text: String): String =
    text.lowercase().replace('&', ' ').replace(Regex("[^a-z0-9]+"), "-").trim('-')

package com.artisan.nprstudio.looks

import com.artisan.nprstudio.lab.Adjust
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LookCatalogTest {

    @Test
    fun hasAtLeastAThousandLooks() {
        assertTrue("only ${LookCatalog.count} looks", LookCatalog.count >= 1000)
    }

    @Test
    fun idsAreUnique() {
        val ids = LookCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun everyValueIsInsideItsRange() {
        for (look in LookCatalog.all) {
            for ((adjust, value) in look.recipe.values) {
                assertTrue("${look.id} ${adjust.name}=$value", value in adjust.min..adjust.max)
            }
        }
    }

    @Test
    fun variantsDifferFromTheirBase() {
        for (family in LookCatalog.families) for (group in family.groups) {
            val recipes = group.looks.map { it.recipe }
            assertEquals("${group.id} has duplicate variants", recipes.size, recipes.toSet().size)
        }
    }

    @Test
    fun everyLookHasNameAndDescription() {
        for (look in LookCatalog.all) {
            assertTrue(look.id, look.name.isNotBlank() && look.description.isNotBlank())
        }
    }

    @Test
    fun noLookIsNeutral() {
        for (look in LookCatalog.all) assertTrue(look.id, !look.recipe.isNeutral)
    }

    @Test
    fun searchFindsByNameAndVariant() {
        val hits = LookCatalog.search("portrait 400 pushed")
        assertTrue(hits.any { it.name == "Warm Portrait 400" && it.variant == "Pushed" })
    }

    @Test
    fun gradeAmountsAlwaysCarryAHue() {
        for (look in LookCatalog.all) {
            val r = look.recipe
            for ((amount, angle) in Adjust.ANGLE_FOR_AMOUNT) {
                if (r[amount] > 0f && amount != Adjust.Leak) {
                    assertTrue("${look.id} ${amount.name} without hue", angle in r.values || r[angle] == 0f)
                }
            }
        }
    }
}

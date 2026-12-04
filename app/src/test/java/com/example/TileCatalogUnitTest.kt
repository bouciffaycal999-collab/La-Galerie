package com.example

import com.example.data.TileCatalogRepository
import com.example.data.local.FilterCategory
import com.example.data.local.TileModelEntity
import com.example.data.local.TileTypeConverters
import com.example.ui.FilterSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TileCatalogUnitTest {

    @Test
    fun parseDimensionPair_handlesVariousSeparatorsAndUnits() {
        assertEquals(60f to 120f, TileCatalogRepository.parseDimensionPair("60x120 cm"))
        assertEquals(80f to 80f, TileCatalogRepository.parseDimensionPair("80×80"))
        assertEquals(20f to 120f, TileCatalogRepository.parseDimensionPair("20 * 120"))
        assertEquals(0.5f, TileCatalogRepository.parseAspectRatio("60x120 cm")!!, 0.001f)
        assertNull(TileCatalogRepository.parseDimensionPair("invalid"))
    }

    @Test
    fun filterSelection_tracksCategoryValuesAccurately() {
        val initial = FilterSelection()
        assertFalse(initial.hasAnyFilter)

        val filtered = initial.copy(
            selectedDimension = "60x120 cm",
            selectedFinition = "Matte"
        )
        assertTrue(filtered.hasAnyFilter)
        assertEquals("60x120 cm", filtered.selectedValueFor(FilterCategory.DIMENSION))
        assertEquals("Matte", filtered.selectedValueFor(FilterCategory.FINITION))
        assertNull(filtered.selectedValueFor(FilterCategory.COLOR))
        assertNull(filtered.selectedValueFor(FilterCategory.FACTORY))
    }

    @Test
    fun tileModel_supportsUpToThreeFinitionsWithTypeConverter() {
        val converters = TileTypeConverters()
        val finitions = listOf("Matte", "Rectified", "Anti-Slip R11")
        val encoded = converters.fromStringList(finitions)
        assertEquals(finitions, converters.toStringList(encoded))

        val model = TileModelEntity(
            name = "BCRAM Luxe",
            dimension = "60x120",
            color = "Ivory",
            factory = "BCRAM",
            finition = "Matte • Rectified • Anti-Slip R11",
            finitions = finitions,
            croppedTilePath = "/tmp/sample.png"
        )
        assertEquals(3, model.effectiveFinitions().size)
        assertTrue(model.effectiveFinitions().contains("Rectified"))
    }
}

package dev.limber.core.body

import dev.limber.core.copy.Jargon
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BodyAreasTest {

    @Test
    fun artKeySuffixMapsToTheBodysOwnSide() {
        val left = assertNotNull(BodyAreas.fromArtKey("biceps_femoris_l"))
        assertEquals(Side.LEFT, left.side)
        assertEquals("Hamstring (outer)", left.name)
        assertEquals(Region.HAMSTRINGS, left.region)
        assertEquals(Side.RIGHT, assertNotNull(BodyAreas.fromArtKey("biceps_femoris_r")).side)
    }

    @Test
    fun unsuffixedArtKeysAreCenter() {
        val abs = assertNotNull(BodyAreas.fromArtKey("rectus_abdominis_1"))
        assertEquals(Side.CENTER, abs.side)
        assertEquals("Abs", abs.label)
    }

    @Test
    fun labelsCarrySide() {
        assertEquals("Calf (right)", assertNotNull(BodyAreas.byId("gastrocnemius_r")).label)
    }

    @Test
    fun overlayAreasExistOnBothSides() {
        for (base in listOf("lower_back", "hip_flexor", "lower_calf", "foot_sole")) {
            for (suffix in listOf("_l", "_r")) {
                val area = assertNotNull(BodyAreas.byId(base + suffix), "missing $base$suffix")
                assertNull(area.artKey, "$base$suffix should be an overlay")
            }
        }
    }

    @Test
    fun idsAreUnique() {
        val ids = BodyAreas.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun noUserVisibleNameUsesAnatomyJargon() {
        val offenders = (BodyAreas.all.map { it.name } + Region.entries.map { it.displayName })
            .filter { Jargon.find(it).isNotEmpty() }
        assertTrue(offenders.isEmpty(), "jargon in: $offenders")
    }

    @Test
    fun inRegionFiltersBySide() {
        val hamstrings = BodyAreas.inRegion(Region.HAMSTRINGS, Side.LEFT)
        assertTrue(hamstrings.isNotEmpty())
        assertTrue(hamstrings.all { it.region == Region.HAMSTRINGS && it.side == Side.LEFT })
    }

    @Test
    fun unknownKeysAreNull() {
        assertNull(BodyAreas.fromArtKey("underlayer"))
        assertNull(BodyAreas.byId("nope"))
    }
}

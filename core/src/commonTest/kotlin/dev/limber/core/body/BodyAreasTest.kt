package dev.limber.core.body

import dev.limber.core.copy.Jargon
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class BodyAreasTest {

    @Test
    fun artKeySuffixMapsToTheBodysOwnSide() {
        val left = assertNotNull(BodyAreas.fromArtKey("biceps_femoris_l"))
        assertEquals("hamstring_outer_l", left.id)
        assertEquals(Side.LEFT, left.side)
        assertEquals("Hamstring (outer)", left.name)
        assertEquals(Region.HAMSTRINGS, left.region)
        assertEquals(Side.RIGHT, assertNotNull(BodyAreas.fromArtKey("biceps_femoris_r")).side)
    }

    @Test
    fun absAreOneCenterArea() {
        val abs = assertNotNull(BodyAreas.byId("abs"))
        assertEquals(Side.CENTER, abs.side)
        assertEquals("Abs", abs.label)
        // The art splits the lower segments into halves; they still belong to the one area.
        for (key in listOf("rectus_abdominis_1", "rectus_abdominis_2_l", "rectus_abdominis_3_r", "rectus_abdominis_4_l")) {
            assertSame(abs, BodyAreas.fromArtKey(key), key)
        }
    }

    @Test
    fun midlineNeckAreasAreCenter() {
        for (key in listOf("sternohyoid", "platysma")) {
            val area = assertNotNull(BodyAreas.fromArtKey(key), key)
            assertEquals(Side.CENTER, area.side, key)
            assertTrue("(" !in area.label, "${area.label} should carry no side")
        }
    }

    @Test
    fun sameNameAndSideIsOneArea() {
        assertSame(BodyAreas.fromArtKey("external_oblique_1_l"), BodyAreas.fromArtKey("external_oblique_8_l"))
        assertSame(BodyAreas.fromArtKey("semimembranosus_1_r"), BodyAreas.fromArtKey("semitendinosus_r"))
    }

    @Test
    fun labelsAreUnique() {
        val labels = BodyAreas.all.map { it.label }
        assertEquals(labels.size, labels.toSet().size, "duplicate labels: ${labels.groupBy { it }.filterValues { it.size > 1 }.keys}")
    }

    @Test
    fun everyMuscleShapeInTheArtBelongsToExactlyOneArea() {
        val keys = BodyAreas.all.flatMap { it.artKeys }
        // 119 distinct muscle element ids in docs/prototypes/muscle-map (143 shapes; some appear in both views).
        assertEquals(119, keys.size)
        assertEquals(keys.size, keys.toSet().size)
    }

    @Test
    fun labelsCarrySide() {
        assertEquals("Calf (right)", assertNotNull(BodyAreas.byId("calf_r")).label)
        assertEquals("Biceps (inner, right)", assertNotNull(BodyAreas.byId("biceps_inner_r")).label)
        assertEquals("Abs", assertNotNull(BodyAreas.byId("abs")).label)
    }

    @Test
    fun overlayAreasExistOnBothSides() {
        for (base in listOf("lower_back", "hip_flexor", "lower_calf", "foot_sole")) {
            for (suffix in listOf("_l", "_r")) {
                val area = assertNotNull(BodyAreas.byId(base + suffix), "missing $base$suffix")
                assertTrue(area.artKeys.isEmpty(), "$base$suffix should be an overlay")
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
        assertEquals(listOf("Hamstring (outer)", "Hamstring (inner)"), hamstrings.map { it.name })
        assertTrue(hamstrings.all { it.side == Side.LEFT })
    }

    @Test
    fun unknownKeysAreNull() {
        assertNull(BodyAreas.fromArtKey("underlayer"))
        assertNull(BodyAreas.byId("nope"))
    }
}

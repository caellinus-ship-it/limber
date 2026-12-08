package dev.limber.core.stretch

import dev.limber.core.body.BodyAreas
import dev.limber.core.body.Region
import dev.limber.core.copy.Jargon
import dev.limber.core.figure.LimbSide
import dev.limber.core.figure.Rig
import dev.limber.core.figure.View
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StretchLibraryTest {

    private val all = StretchLibrary.all

    @Test
    fun idsAreUnique() {
        assertEquals(all.size, all.map { it.id }.toSet().size)
    }

    @Test
    fun namesAndCuesArePlainEnglish() {
        val offenders = all.flatMap { listOf(it.name, it.cue) }.filter { Jargon.find(it).isNotEmpty() }
        assertTrue(offenders.isEmpty(), "jargon in: $offenders")
    }

    @Test
    fun regionsListWhatEachStretchWorksInCatalogOrder() {
        for (s in all) {
            val expected = s.targets.mapNotNull { BodyAreas.byId(it)?.region }.toSet()
            assertEquals(expected, s.regions.toSet(), s.id)
            assertEquals(s.regions.sortedBy { it.ordinal }, s.regions, "${s.id} regions out of order")
        }
        val hamstring = StretchLibrary.byId("standing_hamstring")!!
        assertEquals(listOf(Region.HAMSTRINGS), hamstring.regions)
    }

    @Test
    fun equipmentLabelsArePlainLowercaseWords() {
        for (e in Equipment.entries) {
            assertTrue(e.label.isNotBlank() && e.label == e.label.lowercase(), "${e.name}: ${e.label}")
            assertTrue(Jargon.find(e.label).isEmpty(), "jargon in ${e.label}")
        }
    }

    @Test
    fun everyAreaIdExists() {
        val unknown = all.flatMap { s -> (s.targets + s.avoidIfPain).filter { BodyAreas.byId(it) == null }.map { "${s.id}: $it" } }
        assertTrue(unknown.isEmpty(), "unknown areas: $unknown")
        assertTrue(all.all { it.targets.isNotEmpty() })
    }

    @Test
    fun everyStretchHasAKeyframeAndSaneTiming() {
        for (s in all) {
            assertTrue(s.keyframes.isNotEmpty(), s.id)
            assertTrue(s.seconds in 10..120, "${s.id} seconds ${s.seconds}")
            assertTrue(s.keyframes.all { it.moveMs > 0 && it.holdMs >= 0 }, s.id)
        }
    }

    @Test
    fun holdStretchesEndInTheirHold() {
        for (s in all.filter { it.kind == StretchKind.HOLD }) assertTrue(s.keyframes.last().holdMs >= 1000, s.id)
    }

    @Test
    fun dynamicStretchesMove() {
        for (s in all.filter { it.kind == StretchKind.DYNAMIC }) assertTrue(s.keyframes.size >= 2, s.id)
    }

    @Test
    fun propsMatchEquipment() {
        val needs = mapOf(
            PropKind.BAND to setOf(Equipment.LOOP_BAND, Equipment.LONG_BAND, Equipment.STRAP, Equipment.TOWEL),
            PropKind.ROLLER to setOf(Equipment.FOAM_ROLLER),
            PropKind.BALL to setOf(Equipment.MASSAGE_BALL),
            PropKind.WALL to setOf(Equipment.WALL, Equipment.COUCH),
            PropKind.DOOR_FRAME to setOf(Equipment.DOORWAY),
            PropKind.STEP to setOf(Equipment.STEP, Equipment.CHAIR, Equipment.COUCH, Equipment.BED),
            PropKind.CHAIR to setOf(Equipment.CHAIR, Equipment.COUCH, Equipment.BED),
        )
        for (s in all) {
            for (p in s.props) {
                val accepted = needs[p.kind] ?: continue
                assertTrue(s.equipment.flatten().any { it in accepted }, "${s.id}: ${p.kind} prop without matching equipment")
            }
        }
    }

    @Test
    fun avoidIfPainCoversTargets() {
        for (s in all) assertTrue(s.avoidIfPain.containsAll(s.targets), s.id)
    }

    @Test
    fun kneesBendTheNaturalWayInSideViews() {
        for (s in all) {
            for ((i, k) in s.keyframes.withIndex()) {
                if (k.pose.view != View.SIDE) continue
                for (side in LimbSide.entries) {
                    val bend = Rig.kneeBend(k.pose, side)
                    assertTrue(bend in -5f..170f, "${s.id} keyframe $i knee ${side.name} bends $bend°")
                }
            }
        }
    }

    @Test
    fun byIdFindsStretches() {
        assertEquals(all.first(), StretchLibrary.byId(all.first().id))
    }

    @Test
    fun everyRegionHasAStretch() {
        val covered = all.flatMap { it.targets }.mapNotNull { BodyAreas.byId(it)?.region }.toSet()
        val missing = Region.entries.filter { it !in covered }
        assertTrue(missing.isEmpty(), "no stretch for: $missing")
    }

    @Test
    fun equipmentAlternativesAreAnyOf() {
        val band = StretchLibrary.byId("band_hamstring")!!
        assertTrue(band.canDoWith(setOf(Equipment.TOWEL)))
        assertTrue(band.canDoWith(setOf(Equipment.STRAP, Equipment.WALL)))
        assertFalse(band.canDoWith(emptySet()))
        assertTrue(StretchLibrary.byId("seated_forward_fold")!!.canDoWith(emptySet()))
    }
}

package dev.limber.core.body

/**
 * Every tappable area. Muscle names and regions are the plain-English table from
 * the prototype (`docs/prototypes/muscle-map/map_template.html`, `NAMES`), keyed
 * by the muscle art's element ids. Four areas that matter for stretching but
 * have no shape in the art are added as overlays (spec §6.2).
 */
object BodyAreas {

    private class Entry(val base: String, val region: Region, val name: String, val sided: Boolean)

    private val muscles = listOf(
        Entry("adductor_longus", Region.INNER_THIGH, "Groin", sided = true),
        Entry("pectineus", Region.INNER_THIGH, "Top of groin", sided = true),
        Entry("gracilis", Region.INNER_THIGH, "Inner thigh", sided = true),
        Entry("adductor_magnus", Region.INNER_THIGH, "Inner thigh (back)", sided = true),
        Entry("anterior_deltoid", Region.SHOULDERS, "Front of shoulder", sided = true),
        Entry("lateral_deltoid", Region.SHOULDERS, "Side of shoulder", sided = true),
        Entry("posterior_deltoid", Region.SHOULDERS, "Back of shoulder", sided = true),
        Entry("biceps_brachii_caput_breve", Region.BICEPS, "Biceps (inner)", sided = true),
        Entry("biceps_brachii_caput_longum", Region.BICEPS, "Biceps (outer)", sided = true),
        Entry("triceps_brachii_caput_laterale", Region.BACK_OF_ARM, "Back of arm (outer)", sided = true),
        Entry("triceps_brachii_caput_longum", Region.BACK_OF_ARM, "Back of arm (inner)", sided = true),
        Entry("triceps_brachii_caput_mediale", Region.BACK_OF_ARM, "Back of arm (above elbow)", sided = true),
        Entry("anconeus", Region.FOREARM, "Outside of elbow", sided = true),
        Entry("brachioradialis", Region.FOREARM, "Forearm (thumb side)", sided = true),
        Entry("extensor_carpi_radialis_longus", Region.FOREARM, "Forearm (top)", sided = true),
        Entry("extensor_carpi_ulnaris", Region.FOREARM, "Forearm (top)", sided = true),
        Entry("extensor_digitorum", Region.FOREARM, "Forearm (top)", sided = true),
        Entry("flexor_carpi_radialis", Region.FOREARM, "Forearm (palm side)", sided = true),
        Entry("flexor_digitorum_superficialis", Region.FOREARM, "Forearm (palm side)", sided = true),
        Entry("palmaris_longus", Region.FOREARM, "Forearm (palm side)", sided = true),
        Entry("pronator_teres", Region.FOREARM, "Inside of elbow", sided = true),
        Entry("pronator_quadratus", Region.FOREARM, "Wrist", sided = true),
        Entry("flexor_carpi_ulnaris", Region.FOREARM, "Forearm (pinky side)", sided = true),
        Entry("tibialis_anterior", Region.SHINS, "Shin", sided = true),
        Entry("extensor_digitorum_longus", Region.SHINS, "Shin (outer)", sided = true),
        Entry("extensor_hallucis_longus", Region.SHINS, "Shin (lower)", sided = true),
        Entry("fibularis_longus", Region.SHINS, "Outside of lower leg", sided = true),
        Entry("gastrocnemius", Region.CALVES, "Calf", sided = true),
        Entry("rectus_abdominis_1", Region.CORE, "Abs", sided = false),
        Entry("rectus_abdominis_2", Region.CORE, "Abs", sided = true),
        Entry("rectus_abdominis_3", Region.CORE, "Abs", sided = true),
        Entry("rectus_abdominis_4", Region.CORE, "Abs", sided = true),
        Entry("gluteus_maximus", Region.GLUTES_HIPS, "Glutes", sided = true),
        Entry("gluteus_medius_1", Region.GLUTES_HIPS, "Side of hip", sided = true),
        Entry("gluteus_medius_2", Region.GLUTES_HIPS, "Side of hip", sided = true),
        Entry("iliotibial_tract", Region.OUTER_THIGH, "Outer thigh (IT band)", sided = true),
        Entry("latissimus_dorsi", Region.BACK, "Side of back (lats)", sided = true),
        Entry("trapezius_upper", Region.NECK, "Neck into shoulder", sided = true),
        Entry("trapezius_middle", Region.UPPER_BACK, "Between shoulder blades", sided = true),
        Entry("trapezius_lower", Region.UPPER_BACK, "Below shoulder blades", sided = true),
        Entry("infraspinatus", Region.UPPER_BACK, "Shoulder blade", sided = true),
        Entry("pectoralis_major", Region.CHEST, "Chest", sided = true),
        Entry("platysma", Region.NECK, "Front of neck", sided = false),
        Entry("sternohyoid", Region.NECK, "Throat", sided = false),
        Entry("sternocleidomastoid", Region.NECK, "Side of neck", sided = true),
        Entry("rectus_femoris", Region.QUADS, "Front of thigh (middle)", sided = true),
        Entry("vastus_lateralis", Region.QUADS, "Front of thigh (outer)", sided = true),
        Entry("vastus_medialis", Region.QUADS, "Above the knee (inner)", sided = true),
        Entry("sartoris", Region.QUADS, "Front of thigh (diagonal)", sided = true),
        Entry("biceps_femoris", Region.HAMSTRINGS, "Hamstring (outer)", sided = true),
        Entry("semitendinosus", Region.HAMSTRINGS, "Hamstring (inner)", sided = true),
        Entry("semimembranosus_1", Region.HAMSTRINGS, "Hamstring (inner)", sided = true),
        Entry("semimembranosus_2", Region.HAMSTRINGS, "Hamstring (inner)", sided = true),
        Entry("external_oblique_1", Region.CORE, "Side abs", sided = true),
        Entry("external_oblique_2", Region.CORE, "Side abs", sided = true),
        Entry("external_oblique_3", Region.CORE, "Side abs", sided = true),
        Entry("external_oblique_4", Region.CORE, "Side abs", sided = true),
        Entry("external_oblique_5", Region.CORE, "Side abs", sided = true),
        Entry("external_oblique_6", Region.CORE, "Side abs", sided = true),
        Entry("external_oblique_7", Region.CORE, "Side abs", sided = true),
        Entry("external_oblique_8", Region.CORE, "Side abs", sided = true),
    )

    private val overlays = listOf(
        Entry("lower_back", Region.LOWER_BACK, "Lower back", sided = true),
        Entry("hip_flexor", Region.HIP_FLEXORS, "Hip flexor (front of hip)", sided = true),
        Entry("lower_calf", Region.CALVES, "Lower calf", sided = true),
        Entry("foot_sole", Region.FEET, "Bottom of the foot", sided = true),
    )

    val all: List<BodyArea> =
        muscles.flatMap { expand(it, inArt = true) } + overlays.flatMap { expand(it, inArt = false) }

    private val byId: Map<String, BodyArea> = all.associateBy { it.id }
    private val byArtKey: Map<String, BodyArea> = all.filter { it.artKey != null }.associateBy { it.artKey!! }

    fun byId(id: String): BodyArea? = byId[id]

    fun inRegion(region: Region, side: Side): List<BodyArea> = all.filter { it.region == region && it.side == side }

    /** Maps an art element id ("biceps_femoris_l") to its area; null for non-muscle shapes. */
    fun fromArtKey(artKey: String): BodyArea? = byArtKey[artKey]

    private fun expand(entry: Entry, inArt: Boolean): List<BodyArea> = if (entry.sided) {
        listOf("_l" to Side.LEFT, "_r" to Side.RIGHT).map { (suffix, side) ->
            val id = entry.base + suffix
            BodyArea(id, entry.region, entry.name, side, artKey = id.takeIf { inArt })
        }
    } else {
        listOf(BodyArea(entry.base, entry.region, entry.name, Side.CENTER, artKey = entry.base.takeIf { inArt }))
    }
}

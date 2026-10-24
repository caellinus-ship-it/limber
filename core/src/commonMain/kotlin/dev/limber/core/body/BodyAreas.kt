package dev.limber.core.body

/**
 * Every tappable area. Muscle names and regions are the plain-English table from
 * the prototype (`docs/prototypes/muscle-map/map_template.html`, `NAMES`), keyed
 * by the muscle art's element ids. An area is unique by name and side: where the
 * art splits one muscle into several shapes (side abs, inner hamstring, abs) they
 * all belong to the same area. Four areas that matter for stretching but have no
 * shape in the art are added as overlays (spec §6.2).
 *
 * Ids are stable (marks, injuries and routines store them): a slug of the name,
 * plus `_l`/`_r` for sided areas. Do not rename an id once it has shipped.
 */
object BodyAreas {

    /**
     * [art]: for sided entries, art ids without the `_l`/`_r` suffix; for midline
     * entries, the full art ids (some midline muscles are split in halves in the art).
     */
    private class Entry(val id: String, val region: Region, val name: String, val sided: Boolean, val art: List<String>)

    private val muscles = listOf(
        Entry("groin", Region.INNER_THIGH, "Groin", sided = true, art = listOf("adductor_longus")),
        Entry("top_of_groin", Region.INNER_THIGH, "Top of groin", sided = true, art = listOf("pectineus")),
        Entry("inner_thigh", Region.INNER_THIGH, "Inner thigh", sided = true, art = listOf("gracilis")),
        Entry("inner_thigh_back", Region.INNER_THIGH, "Inner thigh (back)", sided = true, art = listOf("adductor_magnus")),
        Entry("front_of_shoulder", Region.SHOULDERS, "Front of shoulder", sided = true, art = listOf("anterior_deltoid")),
        Entry("side_of_shoulder", Region.SHOULDERS, "Side of shoulder", sided = true, art = listOf("lateral_deltoid")),
        Entry("back_of_shoulder", Region.SHOULDERS, "Back of shoulder", sided = true, art = listOf("posterior_deltoid")),
        Entry("biceps_inner", Region.BICEPS, "Biceps (inner)", sided = true, art = listOf("biceps_brachii_caput_breve")),
        Entry("biceps_outer", Region.BICEPS, "Biceps (outer)", sided = true, art = listOf("biceps_brachii_caput_longum")),
        Entry("back_of_arm_outer", Region.BACK_OF_ARM, "Back of arm (outer)", sided = true, art = listOf("triceps_brachii_caput_laterale")),
        Entry("back_of_arm_inner", Region.BACK_OF_ARM, "Back of arm (inner)", sided = true, art = listOf("triceps_brachii_caput_longum")),
        Entry("back_of_arm_above_elbow", Region.BACK_OF_ARM, "Back of arm (above elbow)", sided = true, art = listOf("triceps_brachii_caput_mediale")),
        Entry("outside_of_elbow", Region.FOREARM, "Outside of elbow", sided = true, art = listOf("anconeus")),
        Entry("forearm_thumb_side", Region.FOREARM, "Forearm (thumb side)", sided = true, art = listOf("brachioradialis")),
        Entry("forearm_top", Region.FOREARM, "Forearm (top)", sided = true, art = listOf("extensor_carpi_radialis_longus", "extensor_carpi_ulnaris", "extensor_digitorum")),
        Entry("forearm_palm_side", Region.FOREARM, "Forearm (palm side)", sided = true, art = listOf("flexor_carpi_radialis", "flexor_digitorum_superficialis", "palmaris_longus")),
        Entry("inside_of_elbow", Region.FOREARM, "Inside of elbow", sided = true, art = listOf("pronator_teres")),
        Entry("wrist", Region.FOREARM, "Wrist", sided = true, art = listOf("pronator_quadratus")),
        Entry("forearm_pinky_side", Region.FOREARM, "Forearm (pinky side)", sided = true, art = listOf("flexor_carpi_ulnaris")),
        Entry("shin", Region.SHINS, "Shin", sided = true, art = listOf("tibialis_anterior")),
        Entry("shin_outer", Region.SHINS, "Shin (outer)", sided = true, art = listOf("extensor_digitorum_longus")),
        Entry("shin_lower", Region.SHINS, "Shin (lower)", sided = true, art = listOf("extensor_hallucis_longus")),
        Entry("outside_of_lower_leg", Region.SHINS, "Outside of lower leg", sided = true, art = listOf("fibularis_longus")),
        Entry("calf", Region.CALVES, "Calf", sided = true, art = listOf("gastrocnemius")),
        Entry("abs", Region.CORE, "Abs", sided = false, art = listOf("rectus_abdominis_1", "rectus_abdominis_2_l", "rectus_abdominis_2_r", "rectus_abdominis_3_l", "rectus_abdominis_3_r", "rectus_abdominis_4_l", "rectus_abdominis_4_r")),
        Entry("glutes", Region.GLUTES_HIPS, "Glutes", sided = true, art = listOf("gluteus_maximus")),
        Entry("side_of_hip", Region.GLUTES_HIPS, "Side of hip", sided = true, art = listOf("gluteus_medius_1", "gluteus_medius_2")),
        Entry("outer_thigh_it_band", Region.OUTER_THIGH, "Outer thigh (IT band)", sided = true, art = listOf("iliotibial_tract")),
        Entry("side_of_back_lats", Region.BACK, "Side of back (lats)", sided = true, art = listOf("latissimus_dorsi")),
        Entry("neck_into_shoulder", Region.NECK, "Neck into shoulder", sided = true, art = listOf("trapezius_upper")),
        Entry("between_shoulder_blades", Region.UPPER_BACK, "Between shoulder blades", sided = true, art = listOf("trapezius_middle")),
        Entry("below_shoulder_blades", Region.UPPER_BACK, "Below shoulder blades", sided = true, art = listOf("trapezius_lower")),
        Entry("shoulder_blade", Region.UPPER_BACK, "Shoulder blade", sided = true, art = listOf("infraspinatus")),
        Entry("chest", Region.CHEST, "Chest", sided = true, art = listOf("pectoralis_major")),
        Entry("front_of_neck", Region.NECK, "Front of neck", sided = false, art = listOf("platysma")),
        Entry("throat", Region.NECK, "Throat", sided = false, art = listOf("sternohyoid")),
        Entry("side_of_neck", Region.NECK, "Side of neck", sided = true, art = listOf("sternocleidomastoid")),
        Entry("front_of_thigh_middle", Region.QUADS, "Front of thigh (middle)", sided = true, art = listOf("rectus_femoris")),
        Entry("front_of_thigh_outer", Region.QUADS, "Front of thigh (outer)", sided = true, art = listOf("vastus_lateralis")),
        Entry("above_the_knee_inner", Region.QUADS, "Above the knee (inner)", sided = true, art = listOf("vastus_medialis")),
        Entry("front_of_thigh_diagonal", Region.QUADS, "Front of thigh (diagonal)", sided = true, art = listOf("sartoris")),
        Entry("hamstring_outer", Region.HAMSTRINGS, "Hamstring (outer)", sided = true, art = listOf("biceps_femoris")),
        Entry("hamstring_inner", Region.HAMSTRINGS, "Hamstring (inner)", sided = true, art = listOf("semitendinosus", "semimembranosus_1", "semimembranosus_2")),
        Entry("side_abs", Region.CORE, "Side abs", sided = true, art = listOf("external_oblique_1", "external_oblique_2", "external_oblique_3", "external_oblique_4", "external_oblique_5", "external_oblique_6", "external_oblique_7", "external_oblique_8")),
    )

    private val overlays = listOf(
        Entry("lower_back", Region.LOWER_BACK, "Lower back", sided = true, art = emptyList()),
        Entry("hip_flexor", Region.HIP_FLEXORS, "Hip flexor (front of hip)", sided = true, art = emptyList()),
        Entry("lower_calf", Region.CALVES, "Lower calf", sided = true, art = emptyList()),
        Entry("foot_sole", Region.FEET, "Bottom of the foot", sided = true, art = emptyList()),
    )

    val all: List<BodyArea> = (muscles + overlays).flatMap(::expand)

    private val byId: Map<String, BodyArea> = all.associateBy { it.id }
    private val byArtKey: Map<String, BodyArea> = all.flatMap { area -> area.artKeys.map { it to area } }.toMap()

    fun byId(id: String): BodyArea? = byId[id]

    fun inRegion(region: Region, side: Side): List<BodyArea> = all.filter { it.region == region && it.side == side }

    /** Maps an art element id ("biceps_femoris_l") to its area; null for non-muscle shapes. */
    fun fromArtKey(artKey: String): BodyArea? = byArtKey[artKey]

    private fun expand(entry: Entry): List<BodyArea> = if (entry.sided) {
        listOf("_l" to Side.LEFT, "_r" to Side.RIGHT).map { (suffix, side) ->
            BodyArea(entry.id + suffix, entry.region, entry.name, side, entry.art.map { it + suffix }.toSet())
        }
    } else {
        listOf(BodyArea(entry.id, entry.region, entry.name, Side.CENTER, entry.art.toSet()))
    }
}

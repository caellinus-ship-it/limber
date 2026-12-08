package dev.limber.core.profile

import dev.limber.core.copy.Jargon
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CatalogsTest {

    private val catalogs: List<List<Choice>> = listOf(
        Activity.entries, Equipment.entries, Goal.entries, Sex.entries,
        RollerLength.entries, RollerDiameter.entries, RollerDensity.entries, BandStyle.entries, BandLevel.entries,
    )

    @Test
    fun idsAreUniqueWithinEachCatalog() {
        for (catalog in catalogs) assertEquals(catalog.size, catalog.map { it.id }.toSet().size, "duplicate id in $catalog")
    }

    @Test
    fun idsAreSnakeCase() {
        val snake = Regex("[a-z][a-z0-9_]*")
        for (choice in catalogs.flatten()) assertTrue(snake.matches(choice.id), "bad id ${choice.id}")
    }

    /** Ids are stored on the device: renaming one silently drops what people picked. */
    @Test
    fun idsAreFrozen() {
        assertEquals(
            listOf(
                "running_track", "running_xc", "running_road", "running_trail", "cycling", "swimming", "rowing", "hiking",
                "wrestling", "bjj", "boxing_mma", "judo", "football", "soccer", "rugby", "lacrosse", "hockey",
                "basketball", "volleyball", "tennis", "lifting", "crossfit", "climbing", "gymnastics", "dance", "yoga", "skating",
                "desk", "gaming", "standing_job", "manual_labor", "long_drives", "phone_use", "musician",
            ),
            Activity.entries.map { it.id },
        )
        assertEquals(
            listOf(
                "foam_roller", "massage_ball", "peanut_ball", "massage_gun",
                "resistance_bands", "strap", "towel",
                "yoga_mat", "wall", "doorway", "chair", "couch", "step", "bed",
                "pull_up_bar", "yoga_blocks", "slant_board", "wedge",
            ),
            Equipment.entries.map { it.id },
        )
        assertEquals(
            listOf("touch_toes", "splits", "injury_prevention", "recovery", "posture", "sleep", "less_stiff", "sport"),
            Goal.entries.map { it.id },
        )
        assertEquals(listOf("female", "male"), Sex.entries.map { it.id })
        assertEquals(listOf("short", "medium", "long"), RollerLength.entries.map { it.id })
        assertEquals(listOf("slim", "standard"), RollerDiameter.entries.map { it.id })
        assertEquals(listOf("soft", "medium", "firm"), RollerDensity.entries.map { it.id })
        assertEquals(listOf("loop", "long"), BandStyle.entries.map { it.id })
        assertEquals(listOf("light", "medium", "heavy"), BandLevel.entries.map { it.id })
    }

    @Test
    fun labelsAreJargonFree() {
        val labels = catalogs.flatten().map { it.label } +
            ActivityGroup.entries.map { it.label } + EquipmentGroup.entries.map { it.label }
        for (label in labels) assertTrue(Jargon.find(label).isEmpty(), "jargon in \"$label\"")
    }

    @Test
    fun everyGroupHasEntries() {
        for (group in ActivityGroup.entries) assertTrue(Activity.entries.any { it.group == group }, "$group is empty")
        for (group in EquipmentGroup.entries) assertTrue(Equipment.entries.any { it.group == group }, "$group is empty")
    }

    @Test
    fun choiceByIdRoundTripsAndUnknownIsNull() {
        for (activity in Activity.entries) assertEquals(activity, choiceById<Activity>(activity.id))
        assertEquals(Goal.SPLITS, choiceById<Goal>("splits"))
        assertNull(choiceById<Activity>("ice_dancing"))
    }

    @Test
    fun toggledAddsThenRemoves() {
        val once = emptySet<Goal>().toggled(Goal.SLEEP)
        assertEquals(setOf(Goal.SLEEP), once)
        assertEquals(emptySet(), once.toggled(Goal.SLEEP))
    }
}

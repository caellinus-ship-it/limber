package dev.limber.core.profile

import dev.limber.core.body.Mark
import dev.limber.core.body.Marks
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** Foam roller details. Null means not told; routines then assume a standard roller. */
data class FoamRoller(
    val length: RollerLength? = null,
    val diameter: RollerDiameter? = null,
    val density: RollerDensity? = null,
)

/** Which resistance bands a person has: several styles and strengths can be owned at once. */
data class Bands(
    val styles: Set<BandStyle> = emptySet(),
    val levels: Set<BandLevel> = emptySet(),
)

/**
 * A past or current injury or surgery, marked on the muscle map. While [avoid] is
 * on it acts like a standing "pain" mark: routines leave those areas alone (spec §6.3).
 */
data class Injury(
    val id: String,
    val areaIds: Set<String>,
    val note: String = "",
    val current: Boolean = true,
    val surgery: Boolean = false,
    val avoid: Boolean = true,
) {
    init {
        require(note.length <= MAX_NOTE) { "Injury note is longer than $MAX_NOTE characters" }
    }

    /** How the injury looks on the map: the pain style when avoided, the sore style otherwise. */
    val mapMark: Mark get() = if (avoid) Mark.PAIN else Mark.SORE

    /** Plain-English names of the marked areas; a whole region on one side collapses to its name. */
    fun areaLabels(): List<String> = Marks(areaIds.associateWith { mapMark }).rows().map { it.label }

    companion object {
        const val MAX_NOTE = 120

        @OptIn(ExperimentalUuidApi::class)
        fun new(areaIds: Set<String> = emptySet()): Injury = Injury(id = Uuid.random().toString(), areaIds = areaIds)
    }
}

/** Everything setup asks, editable later in Settings. Immutable: every change returns a new profile. */
data class Profile(
    val activities: Set<Activity> = emptySet(),
    val equipment: Set<Equipment> = emptySet(),
    val foamRoller: FoamRoller = FoamRoller(),
    val bands: Bands = Bands(),
    val basics: BodyBasics = BodyBasics(),
    val units: Units = Units.METRIC,
    val injuries: List<Injury> = emptyList(),
    val goals: Set<Goal> = emptySet(),
) {
    /** Areas routines must not load, whatever today's marks say. */
    val avoidedAreaIds: Set<String> get() = injuries.filter { it.avoid }.flatMap { it.areaIds }.toSet()

    /** "Pain" on every avoided area: the routine engine lays these over the day's marks. */
    fun standingMarks(): Marks = Marks(avoidedAreaIds.associateWith { Mark.PAIN })

    /** Replaces the injury with the same id in place, or adds it at the end. */
    fun withInjury(injury: Injury): Profile = if (injuries.any { it.id == injury.id }) {
        copy(injuries = injuries.map { if (it.id == injury.id) injury else it })
    } else {
        copy(injuries = injuries + injury)
    }

    fun withoutInjury(id: String): Profile = copy(injuries = injuries.filterNot { it.id == id })
}

/** Where the profile lives. [load] is null until setup was finished or skipped once. */
interface ProfileRepository {
    fun load(): Profile?
    fun save(profile: Profile)
}

/** "A, B, C +2 more" for a one-line summary; null when there is nothing to list. */
fun summarize(labels: List<String>, max: Int = 3): String? = when {
    labels.isEmpty() -> null
    labels.size <= max -> labels.joinToString(", ")
    else -> labels.take(max).joinToString(", ") + " +${labels.size - max} more"
}

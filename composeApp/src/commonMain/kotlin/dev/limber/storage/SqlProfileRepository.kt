package dev.limber.storage

import dev.limber.core.body.BodyAreas
import dev.limber.core.profile.Activity
import dev.limber.core.profile.BandLevel
import dev.limber.core.profile.BandStyle
import dev.limber.core.profile.Bands
import dev.limber.core.profile.BodyBasics
import dev.limber.core.profile.Choice
import dev.limber.core.profile.Equipment
import dev.limber.core.profile.FoamRoller
import dev.limber.core.profile.Goal
import dev.limber.core.profile.Injury
import dev.limber.core.profile.Profile
import dev.limber.core.profile.ProfileRepository
import dev.limber.core.profile.RollerDensity
import dev.limber.core.profile.RollerDiameter
import dev.limber.core.profile.RollerLength
import dev.limber.core.profile.Sex
import dev.limber.core.profile.Units
import dev.limber.core.profile.choiceById
import dev.limber.db.LimberDatabase

/** File name of the device-local database, the same on every platform. */
const val DATABASE_NAME = "limber.db"

/**
 * The profile in the local SQLDelight database. A save rewrites everything in one
 * transaction, so a failed write leaves the previous profile whole. Ids this
 * version doesn't know (a removed option, a newer app) are skipped on load.
 */
class SqlProfileRepository(private val db: LimberDatabase) : ProfileRepository {

    private val queries get() = db.profileQueries

    override fun load(): Profile? {
        val row = queries.selectProfile().executeAsOneOrNull() ?: return null
        val choices = queries.selectChoices().executeAsList().groupBy({ it.kind }, { it.value_ })
        val areas = queries.selectInjuryAreas().executeAsList()
            .filter { BodyAreas.byId(it.area_id) != null }
            .groupBy({ it.injury_id }, { it.area_id })
        val injuries = queries.selectInjuries().executeAsList().map {
            Injury(
                id = it.id,
                areaIds = areas[it.id].orEmpty().toSet(),
                note = it.note.take(Injury.MAX_NOTE),
                current = it.current,
                surgery = it.surgery,
                avoid = it.avoid,
            )
        }
        return Profile(
            activities = choices.parse<Activity>(KIND_ACTIVITY),
            equipment = choices.parse<Equipment>(KIND_EQUIPMENT),
            foamRoller = FoamRoller(
                length = row.roller_length?.let { choiceById<RollerLength>(it) },
                diameter = row.roller_diameter?.let { choiceById<RollerDiameter>(it) },
                density = row.roller_density?.let { choiceById<RollerDensity>(it) },
            ),
            bands = Bands(choices.parse<BandStyle>(KIND_BAND_STYLE), choices.parse<BandLevel>(KIND_BAND_LEVEL)),
            basics = BodyBasics(
                heightCm = row.height_cm?.toInt(),
                weightKg = row.weight_kg,
                birthYear = row.birth_year?.toInt(),
                sex = row.sex?.let { choiceById<Sex>(it) },
            ),
            units = Units.entries.firstOrNull { it.name == row.units } ?: Units.METRIC,
            injuries = injuries,
            goals = choices.parse<Goal>(KIND_GOAL),
        )
    }

    override fun save(profile: Profile) {
        queries.transaction {
            queries.deleteChoices()
            queries.deleteInjuryAreas()
            queries.deleteInjuries()
            val basics = profile.basics
            queries.upsertProfile(
                units = profile.units.name,
                height_cm = basics.heightCm?.toLong(),
                weight_kg = basics.weightKg,
                birth_year = basics.birthYear?.toLong(),
                sex = basics.sex?.id,
                roller_length = profile.foamRoller.length?.id,
                roller_diameter = profile.foamRoller.diameter?.id,
                roller_density = profile.foamRoller.density?.id,
            )
            insertChoices(KIND_ACTIVITY, profile.activities)
            insertChoices(KIND_EQUIPMENT, profile.equipment)
            insertChoices(KIND_GOAL, profile.goals)
            insertChoices(KIND_BAND_STYLE, profile.bands.styles)
            insertChoices(KIND_BAND_LEVEL, profile.bands.levels)
            profile.injuries.forEachIndexed { position, injury ->
                queries.insertInjury(injury.id, position.toLong(), injury.note, injury.current, injury.surgery, injury.avoid)
                injury.areaIds.forEach { queries.insertInjuryArea(injury.id, it) }
            }
        }
    }

    private fun insertChoices(kind: String, choices: Set<Choice>) = choices.forEach { queries.insertChoice(kind, it.id) }

    private inline fun <reified T> Map<String, List<String>>.parse(kind: String): Set<T> where T : Enum<T>, T : Choice = get(kind).orEmpty().mapNotNull { choiceById<T>(it) }.toSet()

    private companion object {
        const val KIND_ACTIVITY = "activity"
        const val KIND_EQUIPMENT = "equipment"
        const val KIND_GOAL = "goal"
        const val KIND_BAND_STYLE = "band_style"
        const val KIND_BAND_LEVEL = "band_level"
    }
}

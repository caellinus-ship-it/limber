package dev.limber.storage

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import dev.limber.core.profile.Activity
import dev.limber.core.profile.BandLevel
import dev.limber.core.profile.BandStyle
import dev.limber.core.profile.Bands
import dev.limber.core.profile.BodyBasics
import dev.limber.core.profile.Equipment
import dev.limber.core.profile.FoamRoller
import dev.limber.core.profile.Goal
import dev.limber.core.profile.Injury
import dev.limber.core.profile.Profile
import dev.limber.core.profile.RollerDensity
import dev.limber.core.profile.RollerDiameter
import dev.limber.core.profile.RollerLength
import dev.limber.core.profile.Sex
import dev.limber.core.profile.Units
import dev.limber.db.LimberDatabase
import java.io.File
import java.util.Properties
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull

class SqlProfileRepositoryTest {

    private val driver: SqlDriver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { LimberDatabase.Schema.create(it) }
    private val db = LimberDatabase(driver)
    private val repository = SqlProfileRepository(db)

    @AfterTest
    fun close() = driver.close()

    private val full = Profile(
        activities = setOf(Activity.RUNNING_XC, Activity.WRESTLING, Activity.DESK),
        equipment = setOf(Equipment.FOAM_ROLLER, Equipment.RESISTANCE_BANDS, Equipment.WALL),
        foamRoller = FoamRoller(RollerLength.LONG, RollerDiameter.STANDARD, RollerDensity.FIRM),
        bands = Bands(setOf(BandStyle.LOOP, BandStyle.LONG), setOf(BandLevel.LIGHT, BandLevel.HEAVY)),
        basics = BodyBasics(heightCm = 180, weightKg = 72.5, birthYear = 2010, sex = Sex.FEMALE),
        units = Units.IMPERIAL,
        injuries = listOf(
            Injury("one", setOf("hamstring_outer_l", "hamstring_inner_l"), note = "Pulled it in March", current = true, surgery = false, avoid = true),
            Injury("two", setOf("calf_r"), note = "", current = false, surgery = true, avoid = false),
        ),
        goals = setOf(Goal.TOUCH_TOES, Goal.SLEEP),
    )

    @Test
    fun freshDatabaseLoadsNull() = assertNull(repository.load())

    @Test
    fun emptyProfileRoundTrips() {
        repository.save(Profile())
        assertEquals(Profile(), repository.load())
    }

    @Test
    fun fullProfileRoundTrips() {
        repository.save(full)
        assertEquals(full, repository.load())
    }

    @Test
    fun saveReplacesEverything() {
        repository.save(full)
        val smaller = full.copy(
            activities = setOf(Activity.CYCLING),
            equipment = emptySet(),
            foamRoller = FoamRoller(),
            bands = Bands(),
            basics = BodyBasics(),
            injuries = full.injuries.drop(1),
            goals = emptySet(),
        )
        repository.save(smaller)
        assertEquals(smaller, repository.load())
    }

    @Test
    fun injuryOrderIsKept() {
        val reversed = full.copy(injuries = full.injuries.reversed())
        repository.save(reversed)
        assertEquals(listOf("two", "one"), repository.load()!!.injuries.map { it.id })
    }

    @Test
    fun unknownIdsAreSkipped() {
        repository.save(full)
        db.profileQueries.insertChoice("activity", "ice_dancing")
        db.profileQueries.insertChoice("mystery_kind", "x")
        db.profileQueries.insertInjuryArea("two", "no_such_area")
        driver.execute(null, "UPDATE profile SET sex = 'unknown', roller_length = 'huge'", 0)
        val loaded = repository.load()!!
        assertEquals(full.activities, loaded.activities)
        assertEquals(setOf("calf_r"), loaded.injuries.last().areaIds)
        assertNull(loaded.basics.sex)
        assertNull(loaded.foamRoller.length)
    }

    @Test
    fun saveIsOneTransaction() {
        repository.save(full)
        // Two injuries with one id break the primary key halfway through the write.
        val broken = Profile(goals = setOf(Goal.SPLITS), injuries = listOf(Injury("dup", setOf("calf_l")), Injury("dup", setOf("calf_r"))))
        assertFails { repository.save(broken) }
        assertEquals(full, repository.load())
    }

    @Test
    fun reopeningAFileKeepsTheProfile() {
        val file = File.createTempFile("limber", ".db").apply {
            delete()
            deleteOnExit()
        }
        val url = "jdbc:sqlite:${file.absolutePath}"
        JdbcSqliteDriver(url, Properties(), LimberDatabase.Schema).use { SqlProfileRepository(LimberDatabase(it)).save(full) }
        JdbcSqliteDriver(url, Properties(), LimberDatabase.Schema).use { assertEquals(full, SqlProfileRepository(LimberDatabase(it)).load()) }
    }
}

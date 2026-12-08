package dev.limber.storage

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import dev.limber.core.profile.ProfileRepository
import dev.limber.db.LimberDatabase

/** The profile store in the app's own Library directory (the app links sqlite3; see Config.xcconfig). */
fun profileRepository(): ProfileRepository = SqlProfileRepository(LimberDatabase(NativeSqliteDriver(LimberDatabase.Schema, DATABASE_NAME)))

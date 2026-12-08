package dev.limber.storage

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.limber.core.profile.ProfileRepository
import dev.limber.db.LimberDatabase

/** The profile store in the app's private database directory. */
fun profileRepository(context: Context): ProfileRepository = SqlProfileRepository(LimberDatabase(AndroidSqliteDriver(LimberDatabase.Schema, context.applicationContext, DATABASE_NAME)))

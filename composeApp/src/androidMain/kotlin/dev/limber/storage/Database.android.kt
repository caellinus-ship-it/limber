package dev.limber.storage

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.limber.core.profile.ProfileRepository
import dev.limber.db.LimberDatabase

private var instance: ProfileRepository? = null

/**
 * The profile store in the app's private database directory. One per process:
 * a recreated activity reuses it instead of opening a second connection.
 */
@Synchronized
fun profileRepository(context: Context): ProfileRepository = instance
    ?: SqlProfileRepository(LimberDatabase(AndroidSqliteDriver(LimberDatabase.Schema, context.applicationContext, DATABASE_NAME)))
        .also { instance = it }

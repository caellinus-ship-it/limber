package dev.limber.storage

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import dev.limber.core.profile.ProfileRepository
import dev.limber.db.LimberDatabase
import java.io.File
import java.util.Properties

/** The profile store in the user's data directory; created, or migrated, on first use. */
fun profileRepository(dataDir: File = desktopDataDir()): ProfileRepository {
    dataDir.mkdirs()
    val driver = JdbcSqliteDriver("jdbc:sqlite:${File(dataDir, DATABASE_NAME).absolutePath}", Properties(), LimberDatabase.Schema)
    return SqlProfileRepository(LimberDatabase(driver))
}

/**
 * Where Limber keeps its files on a desktop: Application Support on macOS, the
 * XDG data directory on Linux, a dot folder elsewhere.
 */
fun desktopDataDir(
    osName: String = System.getProperty("os.name").orEmpty(),
    home: String = System.getProperty("user.home").orEmpty(),
    env: Map<String, String> = System.getenv(),
): File {
    val os = osName.lowercase()
    return when {
        os.startsWith("mac") -> File(home, "Library/Application Support/Limber")
        os.startsWith("linux") -> {
            val xdg = env["XDG_DATA_HOME"]?.takeIf { it.isNotBlank() }
            File(xdg ?: "$home/.local/share", "limber")
        }
        else -> File(home, ".limber")
    }
}

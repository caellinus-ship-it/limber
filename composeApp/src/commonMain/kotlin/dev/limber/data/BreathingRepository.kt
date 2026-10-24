package dev.limber.data

import kotlinx.serialization.json.Json
import limber.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

@OptIn(ExperimentalResourceApi::class)
class BreathingRepository {
    private val json = Json { ignoreUnknownKeys = true }
    private var techniquesCache: List<BreathingTechnique>? = null

    suspend fun loadAll() {
        if (techniquesCache != null) return
        val bytes = Res.readBytes("files/breathing_techniques.json")
        techniquesCache = json.decodeFromString(bytes.decodeToString())
    }

    fun techniques(): List<BreathingTechnique> = techniquesCache.orEmpty()
    fun techniqueById(id: String): BreathingTechnique? = techniquesCache?.firstOrNull { it.id == id }
}

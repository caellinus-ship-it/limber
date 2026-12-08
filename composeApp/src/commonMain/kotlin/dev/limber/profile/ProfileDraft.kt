package dev.limber.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.limber.core.profile.Injury
import dev.limber.core.profile.Profile
import dev.limber.map.MapScene
import dev.limber.map.MuscleMapState

/**
 * The profile being filled in or edited, before it is saved. Onboarding and each
 * Settings section work on one of these; nothing is stored until the caller saves
 * [profile]. All rules are in core; this only holds the current value.
 */
class ProfileDraft(initial: Profile) {

    var profile: Profile by mutableStateOf(initial)
        private set

    /** The injury being added or edited on the map, if any. */
    var injuryEditor: InjuryEditorState? by mutableStateOf(null)
        private set

    fun update(transform: (Profile) -> Profile) {
        profile = transform(profile)
    }

    /** Opens the map editor for [existing], or for a new injury when null. */
    fun editInjury(existing: Injury?, scene: MapScene) {
        injuryEditor = InjuryEditorState(existing ?: Injury.new(), isNew = existing == null, scene = scene)
    }

    /** Keeps the edited injury (in place if it existed). False, and nothing changes, while no area is marked. */
    fun saveInjury(): Boolean {
        val editor = injuryEditor ?: return false
        if (!editor.canSave) return false
        profile = profile.withInjury(editor.result())
        injuryEditor = null
        return true
    }

    fun cancelInjury() {
        injuryEditor = null
    }

    fun deleteInjury(id: String) {
        profile = profile.withoutInjury(id)
    }
}

/** One injury on the map, with its note and flags. The map colors follow "avoid". */
class InjuryEditorState(private val initial: Injury, val isNew: Boolean, scene: MapScene) {

    val map: MuscleMapState = MuscleMapState(scene, toggleMark = initial.mapMark).apply { load(initial.areaIds) }

    private var noteText by mutableStateOf(initial.note)

    /** Capped at [Injury.MAX_NOTE] characters as it is typed. */
    var note: String
        get() = noteText
        set(value) {
            noteText = value.take(Injury.MAX_NOTE)
        }

    var current: Boolean by mutableStateOf(initial.current)
    var surgery: Boolean by mutableStateOf(initial.surgery)

    private var avoidFlag by mutableStateOf(initial.avoid)

    /** Routines skip these areas while on; flipping it recolors the map (pain style vs sore style). */
    var avoid: Boolean
        get() = avoidFlag
        set(value) {
            avoidFlag = value
            map.recolor(initial.copy(avoid = value).mapMark)
        }

    val canSave: Boolean get() = map.marks.byArea.isNotEmpty()

    fun result(): Injury = initial.copy(
        areaIds = map.marks.byArea.keys,
        note = note.trim(),
        current = current,
        surgery = surgery,
        avoid = avoid,
    )
}

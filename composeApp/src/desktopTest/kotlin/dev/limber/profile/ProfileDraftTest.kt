package dev.limber.profile

import dev.limber.core.body.Mark
import dev.limber.core.profile.Injury
import dev.limber.core.profile.Profile
import dev.limber.map.screenPointOn
import dev.limber.map.testScene
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProfileDraftTest {

    private val existing = Injury("a", setOf("calf_r"), note = "old", avoid = false)

    @Test
    fun savingAnInjuryAddsIt() {
        val draft = ProfileDraft(Profile())
        draft.editInjury(null, testScene)
        val editor = draft.injuryEditor!!
        editor.map.onResize(800f, 600f)
        editor.map.onTap(editor.map.screenPointOn())
        editor.note = "Pulled it"
        assertTrue(draft.saveInjury())
        val saved = draft.profile.injuries.single()
        assertEquals(setOf("hamstring_outer_l", "hamstring_inner_l"), saved.areaIds)
        assertEquals("Pulled it", saved.note)
        assertTrue(saved.avoid)
        assertNull(draft.injuryEditor)
    }

    @Test
    fun editingKeepsItsIdAndPosition() {
        val draft = ProfileDraft(Profile(injuries = listOf(existing, Injury("b", setOf("calf_l")))))
        draft.editInjury(existing, testScene)
        draft.injuryEditor!!.current = false
        draft.saveInjury()
        assertEquals(listOf("a", "b"), draft.profile.injuries.map { it.id })
        assertFalse(draft.profile.injuries.first().current)
        assertEquals(setOf("calf_r"), draft.profile.injuries.first().areaIds)
    }

    @Test
    fun cancelLeavesTheProfileAlone() {
        val draft = ProfileDraft(Profile(injuries = listOf(existing)))
        draft.editInjury(existing, testScene)
        draft.injuryEditor!!.note = "changed"
        draft.cancelInjury()
        assertEquals(listOf(existing), draft.profile.injuries)
        assertNull(draft.injuryEditor)
    }

    @Test
    fun cannotSaveWithoutAnArea() {
        val draft = ProfileDraft(Profile())
        draft.editInjury(null, testScene)
        assertFalse(draft.injuryEditor!!.canSave)
        assertFalse(draft.saveInjury())
        assertTrue(draft.profile.injuries.isEmpty())
    }

    @Test
    fun flippingAvoidRecolorsTheMap() {
        val draft = ProfileDraft(Profile())
        draft.editInjury(existing, testScene)
        val editor = draft.injuryEditor!!
        assertEquals(Mark.SORE, editor.map.marks.markOf("calf_r"))
        editor.avoid = true
        assertEquals(Mark.PAIN, editor.map.marks.markOf("calf_r"))
    }

    @Test
    fun noteIsCappedAtTheMaximum() {
        val draft = ProfileDraft(Profile())
        draft.editInjury(existing, testScene)
        draft.injuryEditor!!.note = "x".repeat(500)
        assertEquals(Injury.MAX_NOTE, draft.injuryEditor!!.note.length)
    }

    @Test
    fun deleteRemoves() {
        val draft = ProfileDraft(Profile(injuries = listOf(existing)))
        draft.deleteInjury("a")
        assertTrue(draft.profile.injuries.isEmpty())
    }
}

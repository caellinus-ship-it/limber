package dev.limber.core.copy

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JargonTest {

    @Test
    fun findsTermsCaseInsensitively() {
        assertEquals(listOf("soleus"), Jargon.find("Tight Soleus"))
    }

    @Test
    fun plainEnglishPasses() {
        assertTrue(Jargon.find("Lower calf").isEmpty())
        assertTrue(Jargon.find("Outer thigh (IT band)").isEmpty())
    }

    @Test
    fun everydayPhrasesAreAllowedButTheBareTermIsNot() {
        assertTrue(Jargon.find("Hip flexors").isEmpty())
        assertTrue(Jargon.find("Hip flexor (front of hip)").isEmpty())
        assertEquals(listOf("flexor"), Jargon.find("Forearm flexor"))
        assertEquals(listOf("flexor"), Jargon.find("Hip flexor and wrist flexor"))
    }
}

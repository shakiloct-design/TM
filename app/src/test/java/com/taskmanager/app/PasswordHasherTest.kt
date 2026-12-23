package com.taskmanager.app

import com.taskmanager.app.security.PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun hashAndVerify_matchesCorrectPasswordAndRejectsWrong() {
        val hash = PasswordHasher.hash("SitePass2026")
        assertTrue(hash.startsWith("pbkdf2$"))
        assertTrue(PasswordHasher.verify("SitePass2026", hash))
        assertFalse(PasswordHasher.verify("WrongPass", hash))
        assertFalse(PasswordHasher.verify("", hash))
    }

    @Test
    fun hash_generatesUniqueRandomSaltsForSamePassword() {
        val first = PasswordHasher.hash("SamePassword1")
        val second = PasswordHasher.hash("SamePassword1")
        assertNotEquals(first, second)
        assertTrue(PasswordHasher.verify("SamePassword1", first))
        assertTrue(PasswordHasher.verify("SamePassword1", second))
    }
}

package com.miku.ray.dto.entities

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesetItemTest {

    @Test
    fun retainsFirstIdWhenDuplicatesExist() {
        val locked = RulesetItem(remarks = "locked", outboundTag = "direct", locked = true, id = "dup-1")
        val imported = RulesetItem(remarks = "imported", outboundTag = "proxy", locked = false, id = "dup-1")
        val list = listOf(locked, imported)

        assertTrue(list.ensureUniqueIds())
        assertEquals("dup-1", locked.id)
        assertTrue(imported.id.isNotBlank())
        assertNotEquals("dup-1", imported.id)
    }

    @Test
    fun repairsMissingIdFromGsonDeserializationWithoutNpe() {
        val rules = Gson().fromJson(
            """[{"remarks":"no-id","outboundTag":"direct"},{"remarks":"blank-id","outboundTag":"proxy","id":"   "}]""",
            Array<RulesetItem>::class.java
        ).toList()

        assertTrue(rules.ensureUniqueIds())
        assertTrue(rules[0].id.isNotBlank())
        assertTrue(rules[1].id.isNotBlank())
        assertNotEquals(rules[0].id, rules[1].id)
    }

    @Test
    fun trimsWhitespaceAndReturnsFalseWhenAlreadyClean() {
        val list = listOf(
            RulesetItem(remarks = "a", outboundTag = "direct", id = " id-1 "),
            RulesetItem(remarks = "b", outboundTag = "proxy", id = "id-2"),
        )

        assertTrue(list.ensureUniqueIds())
        assertEquals("id-1", list[0].id)
        assertFalse(list.ensureUniqueIds())
    }
}

package com.kgameguy.statusscreen.data.remote.codec

import com.kgameguy.statusscreen.model.sync.SyncType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Modifier

class CodecRegistryTest {
    private val codecs = CodecRegistry.standard()

    private fun declaredTypes(): Set<String> {
        val types = mutableSetOf<String>()
        for (field in SyncType::class.java.declaredFields) {
            if (Modifier.isStatic(field.modifiers) && field.type == String::class.java) {
                types.add(field.get(null) as String)
            }
        }
        return types
    }

    @Test
    fun `every sync type has exactly one codec and every codec has a sync type`() {
        val handled = codecs.all.map { codec -> codec.type }

        assertEquals(handled.size, handled.toSet().size)
        assertEquals(declaredTypes(), handled.toSet())
    }

    @Test
    fun `parents are listed before the records that belong to them`() {
        val order = codecs.all.map { codec -> codec.type }

        for (codec in codecs.all) {
            val parent = codec.parentType ?: continue

            assertTrue("${codec.type}'s parent $parent isn't registered", parent in order)
            assertTrue("$parent must come before ${codec.type}", order.indexOf(parent) < order.indexOf(codec.type))
        }
    }

    @Test
    fun `only one level of parent is supported, because the send order only has two tiers`() {
        for (codec in codecs.all) {
            val parent = codecs.forType(codec.parentType ?: continue)

            assertNull("${codec.type}'s parent must not have a parent itself", parent?.parentType)
        }
    }

    @Test
    fun `dependent types are exactly the ones with a parent`() {
        val expected = codecs.all
            .filter { codec -> codec.parentType != null }
            .map { codec -> codec.type }

        assertEquals(expected, codecs.dependentTypes)
        assertTrue(SyncType.DAY_TAG in codecs.dependentTypes)
    }

    @Test
    fun `an unknown type has no codec`() {
        assertNull(codecs.forType("medication"))
        assertNotNull(codecs.forType(SyncType.FOOD))
    }
}

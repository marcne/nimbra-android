package com.riangle.nimbra.features.compose

import com.riangle.nimbra.model.Composer
import com.riangle.nimbra.model.FakeFunctions
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoldedFieldsTest {
    private fun composer(kind: Composer.Kind, vararg to: String) =
        Composer(kind, "g1", FakeFunctions()).apply { this.to = to.toList() }

    @Test
    fun onlyAReplyToOnePersonFolds() {
        assertTrue(composer(Composer.Kind.Reply, "ana@example.com").canFoldFields)
        assertFalse(composer(Composer.Kind.ReplyAll, "ana@example.com", "leo@example.com").canFoldFields)
        assertFalse(composer(Composer.Kind.New, "ana@example.com").canFoldFields)
        assertFalse(composer(Composer.Kind.Forward).canFoldFields)
    }

    @Test
    fun someoneInCcKeepsEveryRow() {
        val reply = composer(Composer.Kind.ReplyAll, "ana@example.com")
        reply.cc = listOf("leo@example.com")
        assertFalse(reply.canFoldFields)
    }
}

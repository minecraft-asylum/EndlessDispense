package me.minoneer.bukkit.endlessdispense

import kotlin.test.Test
import kotlin.test.assertEquals

class BlockProtectionTest {

    @Test
    fun `which item moves touching an endless block are cancelled`() {
        data class Move(val sourceEndless: Boolean, val destinationEndless: Boolean, val sourceInitiated: Boolean)

        val expected = mapOf(
            // Hopper feeding an endless block
            Move(sourceEndless = false, destinationEndless = true, sourceInitiated = true) to true,
            // Endless dropper pushing into another endless block
            Move(sourceEndless = true, destinationEndless = true, sourceInitiated = true) to true,
            // Hopper below pulling from an endless block
            Move(sourceEndless = true, destinationEndless = false, sourceInitiated = false) to true,
            // Endless dropper pushing into the chest in front of it
            Move(sourceEndless = true, destinationEndless = false, sourceInitiated = true) to false,
            // Nothing endless involved
            Move(sourceEndless = false, destinationEndless = false, sourceInitiated = true) to false,
            Move(sourceEndless = false, destinationEndless = false, sourceInitiated = false) to false,
        )

        for ((move, blocked) in expected) {
            assertEquals(blocked, BlockProtection.blocksMove(move.sourceEndless, move.destinationEndless, move.sourceInitiated), "$move")
        }
    }
}

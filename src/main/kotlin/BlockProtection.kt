package me.minoneer.bukkit.endlessdispense

import org.bukkit.block.BlockState
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockExplodeEvent
import org.bukkit.event.entity.EntityChangeBlockEvent
import org.bukkit.event.entity.EntityExplodeEvent
import org.bukkit.event.inventory.InventoryMoveItemEvent
import org.bukkit.event.inventory.InventoryOpenEvent

class BlockProtection(private val messages: Messages) : Listener {

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onInventoryOpen(event: InventoryOpenEvent) {
        val inventoryHolder = event.inventory.holder
        if (inventoryHolder is BlockState) {
            val block = inventoryHolder.block

            if (block.isEndless(event.player)) {
                event.isCancelled = true
                event.player.sendActionBar(messages.denyInventoryAccess)
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onBlockBreakHigh(event: BlockBreakEvent) {
        val block = event.block
        val player = event.player

        if (!player.hasPermission(EndlessDispense.DESTROY)) {
            if (block.isEndless(player)) {
                event.isCancelled = true
                player.sendActionBar(messages.denyDestroySupplier)
            }
        }
    }

    /**
     * Keeps hoppers, droppers and hopper minecarts from moving items into or out of an endless block.
     *
     * Anything moved in would be refilled forever from then on, and anything pulled out would be
     * refilled on the next dispense. An endless dropper pushing into the container in front of it is
     * a dispense like any other, and stays allowed.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onInventoryMoveItem(event: InventoryMoveItemEvent) {
        if (blocksMove(
                sourceEndless = event.source.endlessBlock() != null,
                destinationEndless = event.destination.endlessBlock() != null,
                sourceInitiated = event.initiator === event.source,
            )
        ) {
            event.isCancelled = true
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onEntityExplode(event: EntityExplodeEvent) {
        event.blockList().removeIf { it.isEndless() }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onBlockExplode(event: BlockExplodeEvent) {
        event.blockList().removeIf { it.isEndless() }
    }

    /** Withers and other mobs that break or replace blocks. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onEntityChangeBlock(event: EntityChangeBlockEvent) {
        if (event.block.isEndless()) {
            event.isCancelled = true
        }
    }

    companion object {

        internal fun blocksMove(sourceEndless: Boolean, destinationEndless: Boolean, sourceInitiated: Boolean) =
            destinationEndless || (sourceEndless && !sourceInitiated)
    }
}

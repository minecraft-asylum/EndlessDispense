package me.minoneer.bukkit.endlessdispense

import me.minoneer.bukkit.endlessdispense.legacy.Legacy
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.TileState
import org.bukkit.command.CommandSender
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.Inventory
import org.bukkit.persistence.PersistentDataType


val Block.isDispenser: Boolean
    get() = (type == Material.DISPENSER || type == Material.DROPPER)

fun Block.isEndless(sender: CommandSender? = null): Boolean {
    if (!isDispenser) return false
    val state = this.state as? TileState ?: return false
    val container = state.persistentDataContainer

    if (container.has(EndlessDispense.SUPPLY_KEY, PersistentDataType.BYTE)) return true

    return Legacy.checkAndMigrateDispenser(this, state, sender)
}

/**
 * The endless block this inventory belongs to, or null.
 *
 * Hoppers fire item move events constantly, so everything but dispensers and droppers is ruled out
 * before the block is looked at.
 */
fun Inventory.endlessBlock(): Block? {
    if (type != InventoryType.DISPENSER && type != InventoryType.DROPPER) return null
    val block = location?.block ?: return null
    return if (block.isEndless()) block else null
}

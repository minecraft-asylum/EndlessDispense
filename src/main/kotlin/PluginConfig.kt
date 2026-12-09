package me.minoneer.bukkit.endlessdispense

import io.github.kraftlin.config.AbstractConfig
import io.github.kraftlin.config.paper.wrapConfig
import org.bukkit.plugin.Plugin

class PluginConfig(plugin: Plugin) : AbstractConfig(wrapConfig(plugin)) {
    val updateCheck: Boolean by config(
        "update-check",
        true,
        "Ask Modrinth for new versions at startup and every 12 hours, and tell the console and players with",
        "endlessdispense.update when they join. Nothing is downloaded and nothing about the server is sent.",
    )

    /**
     * Migration of pre-1.10 supply signs, which only servers upgrading from those versions need. Read without a
     * default, so it is never written to config.yml; a server that needs it adds `migrate_legacy: true` by hand.
     */
    val migrateLegacy: Boolean = plugin.config.getBoolean("migrate_legacy", false)
}

package me.minoneer.bukkit.endlessdispense

import io.github.kraftlin.command.paper.registerKraftlinCommands
import me.minoneer.bukkit.endlessdispense.legacy.Legacy
import me.minoneer.bukkit.endlessdispense.legacy.SupplySignListener
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.plugin.java.JavaPlugin

class EndlessDispense : JavaPlugin() {

    companion object {
        const val CREATE = "endlessdispense.create"
        const val DESTROY = "endlessdispense.destroy"
        lateinit var SUPPLY_KEY: NamespacedKey
    }

    override fun onEnable() {
        SUPPLY_KEY = NamespacedKey(this, "infinite_supply")
        val config = loadConfig()
        val messages = loadMessages()
        Legacy.config = config
        Legacy.messages = messages
        val refiller = Refiller(this)
        registerEvents(messages, refiller, config)
        logger.info("${pluginMeta.displayName} by minoneer activated.")
    }

    private fun loadMessages(): Messages {
        val path = dataFolder.toPath().resolve("messages.yml")
        val config = Messages(path)
        config.saveDefaults()
        config.reloadConfig()
        return config
    }

    /**
     * The only setting is the migration of pre-1.10 supply signs, which few servers need. Defaults are not
     * written, so a fresh install gets no config.yml; a server that needs it creates the file by hand.
     */
    private fun loadConfig(): PluginConfig {
        val config = PluginConfig(this)
        config.reloadConfig()
        return config
    }

    private fun registerEvents(messages: Messages, refiller: Refiller, config: PluginConfig) {
        val plugin = this
        with(Bukkit.getPluginManager()) {
            registerEvents(refiller, plugin)
            if (config.migrateLegacy) {
                registerEvents(SupplySignListener(messages), plugin)
            }
            registerEvents(BlockProtection(messages), plugin)
        }
        registerKraftlinCommands(SupplyCommand(messages).buildCommand())
    }

    override fun onDisable() {
        logger.info("${pluginMeta.displayName} by minoneer deactivated.")
    }
}

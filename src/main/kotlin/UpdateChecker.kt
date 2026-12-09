package me.minoneer.bukkit.endlessdispense

import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.plugin.java.JavaPlugin
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

/**
 * Asks Modrinth for new versions, and Hangar while Modrinth doesn't list the project yet. Tells the console and
 * players with [EndlessDispense.UPDATE] when they join. Nothing is downloaded and nothing about the server is sent.
 */
class UpdateChecker(private val plugin: JavaPlugin, private val messages: Messages) : Listener {

    private val current = plugin.pluginMeta.version
    private val http = HttpClient.newBuilder().connectTimeout(TIMEOUT).followRedirects(HttpClient.Redirect.NORMAL).build()
    private val agent = "minecraft-asylum/EndlessDispense/$current (+https://github.com/minecraft-asylum/EndlessDispense)"

    @Volatile private var found: Release? = null
    @Volatile private var failedLast = false

    fun start() {
        plugin.server.pluginManager.registerEvents(this, plugin)
        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, Runnable { check() }, 20L * 30, INTERVAL.seconds * 20)
    }

    /** Off the main thread. */
    private fun check() {
        val newest = try {
            Releases.newest(releases(), current, Bukkit.getMinecraftVersion())
        } catch (e: Exception) {
            // A server without internet shouldn't say so every 12 hours
            if (!failedLast) plugin.logger.warning("Could not check for new versions (${e.message ?: e}). Check here: ${Releases.HANGAR_PAGE}")
            failedLast = true
            return
        }
        failedLast = false
        if (newest != null && newest.version != found?.version) {
            plugin.componentLogger.info(messages.updateAvailable(newest.version, current, newest.page))
        }
        found = newest
    }

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        val release = found ?: return
        if (event.player.hasPermission(EndlessDispense.UPDATE)) {
            event.player.sendMessage(messages.updateAvailable(release.version, current, release.page))
        }
    }

    /** Modrinth's list; Hangar's only while Modrinth answers 404, which it does until it has approved the project. */
    private fun releases(): List<Release> {
        val modrinth = get(MODRINTH)
        if (modrinth.statusCode() == 404) {
            val hangar = get(HANGAR)
            if (hangar.statusCode() !in 200..299) throw IllegalStateException("Hangar answered ${hangar.statusCode()}")
            return Releases.parseHangar(hangar.body()) ?: throw IllegalStateException("Hangar sent no version list")
        }
        if (modrinth.statusCode() !in 200..299) throw IllegalStateException("Modrinth answered ${modrinth.statusCode()}")
        return Releases.parseModrinth(modrinth.body()) ?: throw IllegalStateException("Modrinth sent no version list")
    }

    private fun get(uri: URI): HttpResponse<String> = http.send(
        HttpRequest.newBuilder(uri).timeout(TIMEOUT).header("User-Agent", agent).GET().build(),
        HttpResponse.BodyHandlers.ofString(),
    )

    private companion object {
        val MODRINTH: URI = URI.create("https://api.modrinth.com/v2/project/${Releases.MODRINTH_PROJECT}/version")
        // Newest first; one page is plenty, only the newest that fits matters
        val HANGAR: URI = URI.create("https://hangar.papermc.io/api/v1/projects/minoneer/EndlessDispense/versions?channel=Release&limit=25")
        val TIMEOUT: Duration = Duration.ofSeconds(10)
        val INTERVAL: Duration = Duration.ofHours(12)
    }
}

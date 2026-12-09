package me.minoneer.bukkit.endlessdispense

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser

/** A published version, as Modrinth or Hangar list it. [type] is release, beta or alpha. */
data class Release(
    val version: String,
    val type: String,
    val gameVersions: List<String>,
    val loaders: List<String>,
    val page: String,
)

object Releases {
    const val MODRINTH_PROJECT = "Ma6d6jvH"
    private const val MODRINTH_PAGE = "https://modrinth.com/plugin/$MODRINTH_PROJECT"
    const val HANGAR_PAGE = "https://hangar.papermc.io/minoneer/EndlessDispense"

    /** The newest full release for this Minecraft version that is newer than [current], or null. */
    fun newest(releases: List<Release>, current: String, minecraft: String, loader: String = "paper"): Release? =
        releases.filter { it.type == "release" && minecraft in it.gameVersions && loader in it.loaders && isNewer(current, it.version) }
            .maxWithOrNull { a, b -> compare(a.version, b.version) }

    /** Modrinth's version list. Entries missing a field are left out; null for a body that is no list. */
    fun parseModrinth(body: String): List<Release>? {
        val json = parse(body)?.takeIf { it.isJsonArray } ?: return null
        return json.asJsonArray.mapNotNull { element ->
            val version = element as? JsonObject ?: return@mapNotNull null
            val number = version.string("version_number") ?: return@mapNotNull null
            Release(
                number,
                version.string("version_type") ?: return@mapNotNull null,
                version.strings("game_versions") ?: return@mapNotNull null,
                version.strings("loaders") ?: return@mapNotNull null,
                "$MODRINTH_PAGE/version/$number",
            )
        }
    }

    /** Hangar's version list, the same way. Hangar lists the jar under PAPER, which Purpur runs too. */
    fun parseHangar(body: String): List<Release>? {
        val result = (parse(body) as? JsonObject)?.get("result")?.takeIf { it.isJsonArray } ?: return null
        return result.asJsonArray.mapNotNull { element ->
            val version = element as? JsonObject ?: return@mapNotNull null
            val name = version.string("name") ?: return@mapNotNull null
            Release(
                name,
                (version.get("channel") as? JsonObject)?.string("name")?.lowercase() ?: return@mapNotNull null,
                (version.get("platformDependencies") as? JsonObject)?.strings("PAPER") ?: return@mapNotNull null,
                listOf("paper", "purpur"),
                "$HANGAR_PAGE/versions/$name",
            )
        }
    }

    fun isNewer(current: String, candidate: String): Boolean = compare(candidate, current) > 0

    /** Semantic versions: a pre-release (`2.0.1-dev.5`) sorts before its release, build metadata (`+hash`) is ignored. */
    fun compare(a: String, b: String): Int {
        fun split(v: String): Pair<List<String>, List<String>> {
            val core = v.substringBefore('+')
            val pre = if ('-' in core) core.substringAfter('-').split('.') else emptyList()
            return core.substringBefore('-').split('.') to pre
        }
        fun part(x: String, y: String): Int {
            val nx = x.toLongOrNull()
            val ny = y.toLongOrNull()
            return when {
                nx != null && ny != null -> nx.compareTo(ny)
                nx != null -> -1
                ny != null -> 1
                else -> x.compareTo(y)
            }
        }
        val (am, ap) = split(a)
        val (bm, bp) = split(b)
        for (i in 0 until maxOf(am.size, bm.size)) {
            val c = part(am.getOrElse(i) { "0" }, bm.getOrElse(i) { "0" })
            if (c != 0) return c
        }
        if (ap.isEmpty() || bp.isEmpty()) return bp.size.coerceAtMost(1) - ap.size.coerceAtMost(1)
        for (i in 0 until maxOf(ap.size, bp.size)) {
            if (i >= ap.size) return -1
            if (i >= bp.size) return 1
            val c = part(ap[i], bp[i])
            if (c != 0) return c
        }
        return 0
    }

    private fun parse(body: String): JsonElement? = try {
        JsonParser.parseString(body)
    } catch (_: Exception) {
        null
    }

    private fun JsonObject.string(name: String): String? =
        get(name)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString

    private fun JsonObject.strings(name: String): List<String>? =
        get(name)?.takeIf(JsonElement::isJsonArray)?.asJsonArray?.mapNotNull { it.takeIf { e -> e.isJsonPrimitive }?.asString }
}

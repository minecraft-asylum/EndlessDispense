package me.minoneer.bukkit.endlessdispense

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReleasesTest {

    private val modrinth = """
        [
          {"version_number": "2.1.0", "version_type": "release", "game_versions": ["26.3", "26.4"], "loaders": ["paper", "purpur"]},
          {"version_number": "2.2.0-beta.1", "version_type": "beta", "game_versions": ["26.4"], "loaders": ["paper"]},
          {"version_number": "2.0.1", "version_type": "release", "game_versions": ["1.21", "26.4"], "loaders": ["paper", "purpur"]},
          {"version_number": "broken"}
        ]
    """.trimIndent()

    private val hangar = """
        {"result": [
          {"name": "2.0.1", "channel": {"name": "Release"}, "platformDependencies": {"PAPER": ["1.21", "26.4"]}},
          {"name": "2.1.0-beta.1", "channel": {"name": "Snapshot"}, "platformDependencies": {"PAPER": ["26.4"]}}
        ]}
    """.trimIndent()

    @Test
    fun `newest release for this Minecraft version`() {
        val releases = Releases.parseModrinth(modrinth)!!
        assertEquals(3, releases.size)
        assertEquals("2.1.0", Releases.newest(releases, "2.0.0", "26.4")?.version)
        // 2.1.0 doesn't list 1.21, and betas never count
        assertEquals("2.0.1", Releases.newest(releases, "2.0.0", "1.21")?.version)
        assertNull(Releases.newest(releases, "2.1.0", "26.4"))
        assertNull(Releases.newest(releases, "2.0.0", "1.20.6"))
        assertTrue(Releases.newest(releases, "2.0.0", "26.4")!!.page.endsWith("/version/2.1.0"))
    }

    @Test
    fun `Hangar while Modrinth has no listing`() {
        val releases = Releases.parseHangar(hangar)!!
        assertEquals(listOf("release", "snapshot"), releases.map { it.type })
        assertEquals("2.0.1", Releases.newest(releases, "2.0.0", "26.4")?.version)
        assertNull(Releases.newest(releases, "2.0.1", "26.4"))
    }

    @Test
    fun `not a version list`() {
        assertNull(Releases.parseModrinth("""{"error": "not_found"}"""))
        assertNull(Releases.parseHangar("[]"))
        assertNull(Releases.parseModrinth("<html>"))
    }

    @Test
    fun `version order`() {
        assertTrue(Releases.isNewer("2.0.0", "2.0.1"))
        assertTrue(Releases.isNewer("2.0.9", "2.0.10"))
        assertTrue(Releases.isNewer("2.0.1-dev.5+3f2a9c1d", "2.0.1"))
        assertTrue(Releases.isNewer("1.13", "2.0.0"))
        assertTrue(!Releases.isNewer("2.0.0", "2.0.0"))
        assertTrue(!Releases.isNewer("2.0.1", "2.0.1-beta.1"))
    }
}

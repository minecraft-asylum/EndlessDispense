import io.papermc.hangarpublishplugin.model.Platforms
import net.minecrell.pluginyml.bukkit.BukkitPluginDescription

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.plugin.yml.bukkit)
    alias(libs.plugins.minotaur)
    alias(libs.plugins.hangar.publish)
}

group = "me.minoneer.bukkit"

/** Tag `v2.0.0` → 2.0.0; 5 commits later `2.0.1-dev.5+3f2a9c1d`, `.dirty` with changes. `-Pversion=…` overrides it. */
fun gitVersion(): String {
    fun git(vararg args: String): String? = providers.exec {
        commandLine("git", *args)
        isIgnoreExitValue = true
    }.standardOutput.asText.get().trim().ifEmpty { null }
    val described = git("describe", "--tags", "--match", "v[0-9]*", "--long", "--abbrev=8", "--dirty=.dirty")
    val match = described?.let { Regex("""v(\d+)\.(\d+)\.(\d+)(-[0-9A-Za-z.-]+)?-(\d+)-g([0-9a-f]+)(\.dirty)?""").matchEntire(it) }
    if (match == null) {
        // Releases up to 1.13 were tagged without the v and with two parts
        val count = git("rev-list", "--count", "HEAD") ?: "0"
        val hash = git("rev-parse", "--short=8", "HEAD") ?: "unknown"
        return "2.0.0-dev.$count+$hash"
    }
    val (major, minor, patch, pre, distance, hash, dirty) = match.destructured
    if (distance == "0" && dirty.isEmpty()) return "$major.$minor.$patch$pre"
    val next = if (pre.isNotEmpty()) "$major.$minor.$patch" else "$major.$minor.${patch.toInt() + 1}"
    return "$next-dev.$distance+$hash$dirty"
}
version = (findProperty("version") as String?)?.takeIf { it != "unspecified" } ?: gitVersion()

val minecraftVersions = providers.gradleProperty("minecraftVersions").get().split(",").map { it.trim() }.filter { it.isNotEmpty() }

repositories {
    // Google's mirror of Maven Central first: Maven Central rate-limits CI runners (HTTP 429). It mirrors
    // releases only; Maven Central stays as the fallback.
    maven("https://maven-central.storage-download.googleapis.com/maven2/") {
        name = "MavenCentralGoogleMirror"
        mavenContent { releasesOnly() }
    }
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/") {
        content { includeGroup("io.papermc.paper"); includeGroup("com.mojang"); includeGroup("net.md-5") }
    }
}

// A probe plugin for the live-server test (scripts/ittest/run); never shipped
val ittest: SourceSet by sourceSets.creating

dependencies {
    compileOnly(libs.paper.api)
    compileOnly(libs.kraftlin.config.paper)
    compileOnly(libs.kraftlin.command.paper)

    testImplementation(kotlin("test"))

    "ittestCompileOnly"(libs.paper.api)
}

configurations {
    testImplementation {
        extendsFrom(compileOnly.get())
    }
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    archiveBaseName = "EndlessDispense"
    manifest.attributes(
        "Implementation-Title" to "EndlessDispense",
        "Implementation-Vendor" to "minoneer",
        "Implementation-Version" to project.version.toString(),
    )
}

val ittestJar by tasks.registering(Jar::class) {
    from(ittest.output)
    archiveBaseName = "EndlessDispense-ittest-probe"
    archiveVersion = ""
}

bukkit {
    name = "EndlessDispense"
    main = "me.minoneer.bukkit.endlessdispense.EndlessDispense"
    version = project.version.toString()
    apiVersion = "1.21"
    description = "Infinite dispensers and droppers: fill them, type /supply, done."
    authors = listOf("minoneer")
    website = "https://github.com/minecraft-asylum/EndlessDispense"
    // /supply is registered through Brigadier (SupplyCommand)
    permissions {
        register("endlessdispense.create") {
            description = "/supply: turns endless mode on and off for the dispenser or dropper you are looking at."
            default = BukkitPluginDescription.Permission.Default.OP
        }
        register("endlessdispense.destroy") {
            description = "Allows breaking endless dispensers and droppers."
            default = BukkitPluginDescription.Permission.Default.OP
        }
        register("endlessdispense.update") {
            description = "Told on join when a new version of EndlessDispense is out (update-check in config.yml)."
            default = BukkitPluginDescription.Permission.Default.OP
        }
    }
    libraries = listOf(
        "org.jetbrains.kotlin:kotlin-stdlib:${libs.versions.kotlin.get()}",
        "io.github.kraftlin:kraftlin-config-paper:${libs.versions.kraftlin.get()}",
        "io.github.kraftlin:kraftlin-command-paper:${libs.versions.kraftlin.get()}",
    )
}

// The listings take the release's jar and version from CI; locally they build their own

val releaseJar = providers.environmentVariable("RELEASE_JAR").orNull
val releaseVersion = providers.environmentVariable("RELEASE_VERSION").orElse(provider { project.version.toString() })
val releaseChangelog = providers.environmentVariable("RELEASE_CHANGELOG").orElse("See the GitHub release notes.")

modrinth {
    token = providers.environmentVariable("MODRINTH_API_TOKEN")
    projectId = providers.environmentVariable("MODRINTH_PROJECT").orElse("Ma6d6jvH")
    versionNumber = releaseVersion
    versionType = releaseVersion.map { if (it.contains('-')) "beta" else "release" }
    uploadFile.set(if (releaseJar != null) layout.projectDirectory.file(releaseJar) else tasks.jar.flatMap { it.archiveFile })
    gameVersions = minecraftVersions
    loaders = listOf("paper", "purpur")
    detectLoaders = false
    changelog = releaseChangelog
}
if (releaseJar != null) tasks.named("modrinth") { setDependsOn(emptyList<Any>()) }

hangarPublish {
    publications.register("plugin") {
        version = releaseVersion
        channel = releaseVersion.map { if (it.contains('-')) "Snapshot" else "Release" }
        changelog = releaseChangelog
        id = providers.environmentVariable("HANGAR_PROJECT").orElse("EndlessDispense")
        apiKey = providers.environmentVariable("HANGAR_API_TOKEN")
        platforms {
            register(Platforms.PAPER) {
                if (releaseJar != null) jar = layout.projectDirectory.file(releaseJar) else jar = tasks.jar.flatMap { it.archiveFile }
                platformVersions = minecraftVersions
            }
        }
    }
}

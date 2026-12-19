import org.gradle.language.jvm.tasks.ProcessResources

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ksp)
    id("net.fabricmc.fabric-loom")
    id("multiloader-loader")
    alias(libs.plugins.fletching.fabric)
}

val mod_id = commonMod.modId
val minecraft_version = commonMod.mc
var mod_version = project.version.toString()

base {
    archivesName.set("$mod_id-$minecraft_version-fabric-$mod_version")
}

val extensionJars by configurations.creating {
    isCanBeResolved = true
    isCanBeConsumed = false
}

fun DependencyHandlerScope.implInclude(notation: Any) {
    add("implementation", requireNotNull(include(notation)))
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraft_version")

    val fabric_loader_version = commonMod.prop("fabric_loader_version")
    val fabric_version = commonMod.prop("fabric_version")

    implementation("net.fabricmc:fabric-loader:$fabric_loader_version")
    implementation("net.fabricmc.fabric-api:fabric-api:$fabric_version")

    val mod_menu_version = commonMod.prop("mod_menu_version")
    implementation("com.terraformersmc:modmenu:$mod_menu_version")

    implInclude(libs.prism4j.get())
    implInclude(libs.joor.get())
    implInclude(libs.nv.websocket.get())
    implInclude(libs.javassist.get())

    add(extensionJars.name, project(mapOf("path" to ":extension:graal", "configuration" to "archives")))
    add(extensionJars.name, project(mapOf("path" to ":extension:graal:js", "configuration" to "archives")))
}

fun getExtensionJarPaths(): String =
    extensionJars.files.joinToString(", ") { file ->
        "\"META-INF/mcmacrosdeps/${file.name}\""
    }

tasks.named<ProcessResources>("processResources") {
    dependsOn(extensionJars)
    from(extensionJars) {
        into("META-INF/mcmacrosdeps")
    }

    filesMatching("mcmacros.extension.json") {
        expand(mapOf("dependencies" to getExtensionJarPaths()))
    }

    // fabric.mod.json5 is expanded by multiloader-common, which already supplies version,
    // minecraft_version, fabric_minecraft_version_range and access_widener.
}

loom {
    accessWidenerPath.set(
        project(":common").file("src/main/resources/accesswideners/${commonMod.fabricAccessWidener}")
    )

    mixin {
        defaultRefmapName.set("$mod_id.refmap.json")
    }
}

fletchingTable {
    fabric {
        applyMixinConfig = false
    }
    mixins.register(sourceSets.main) {
        mixin("default", "mcmacros-common.mixins.json5") {
            env("CLIENT")
        }
        mixin("fabric", "mcmacros-fabric.mixins.json5") {
            env("CLIENT")
        }
    }
    j52j.register(sourceSets.main) {
        extension(
            "json",
            "fabric.mod.json5",
            "mcmacros-common.mixins.json5",
            "mcmacros-fabric.mixins.json5"
        )
    }
}

stonecutter {
    minecraftReplacements()

    replacements.string(current.parsed >= "26.1") {
        // fabric-command-api-v2 3.0.5 renamed this
        replace("ClientCommandManager", "ClientCommands")
    }
}

package com.kgameguy.statusscreen.architecture

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ArchitectureTest {
    private val root = "com.kgameguy.statusscreen"
    private val sourceDir = File("src/main/java/com/kgameguy/statusscreen")
    private val allowed: Map<String, Set<String>> = mapOf(
        "model"           to setOf("model"),
        "data.local"      to setOf("model", "data.local"),
        "data.remote"     to setOf("model", "data.remote"),
        "data.settings"   to setOf("model", "data.settings"),
        "data.sync"       to setOf("model", "data.local", "data.remote", "data.settings", "data.sync"),
        "data.repository" to setOf(
            "model", "data.local", "data.remote", "data.settings", "data.sync", "data.repository",
        ),
        "ui"              to setOf("model", "data.repository", "data.settings", "ui"),
    )

    private val layers = allowed.keys.sortedByDescending { layer -> layer.length }

    private fun layerOf(packageName: String): String? {
        val relative = packageName.removePrefix("$root.")
        return layers.firstOrNull { layer -> relative == layer || relative.startsWith("$layer.") }
    }

    @Test
    fun `layers only import from the layers they may depend on`() {
        assertTrue("Source directory not found: ${sourceDir.absolutePath}", sourceDir.isDirectory)

        val violations = mutableListOf<String>()

        for (file in sourceDir.walkTopDown().filter { candidate -> candidate.extension == "kt" }) {
            val lines = file.readLines()
            val packageName = lines.first { line -> line.startsWith("package ") }.removePrefix("package ").trim()
            val layer = layerOf(packageName) ?: continue
            val mayUse = allowed.getValue(layer)

            for (line in lines.filter { text -> text.startsWith("import $root.") }) {
                val imported = line.removePrefix("import ").trim()
                val importedPackage = imported.substringBeforeLast('.')
                val importedLayer = layerOf(importedPackage) ?: continue

                if (importedLayer !in mayUse) {
                    violations.add("${file.name} ($layer) must not import $imported")
                }
            }
        }

        assertTrue("Layering violations:\n" + violations.joinToString("\n"), violations.isEmpty())
    }
}

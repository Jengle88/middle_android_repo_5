package com.yandex.practicum.middle_homework_5.gradle_plugins

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.tasks.TaskAction
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

abstract class FindUntranslatedStringsTask : DefaultTask() {

    @TaskAction
    fun findUntranslatedStrings() {
        // get files
        val resDir = File(project.projectDir, "src/main/res")
        val sourceStringsFile = File(resDir, "values/strings.xml")
        val targetStringsFiles = resDir.listFiles()
            ?.filter { it.isDirectory && it.name.startsWith("values") }
            ?.map { File(it, "strings.xml") } ?: emptyList()

        // check files for missing strings
        val sourceStringsKeys = getStringsNameFromXml(sourceStringsFile).toSet()
        val missingStrings = targetStringsFiles.map { stringFile ->
            val keys = getStringsNameFromXml(stringFile).toSet()
            val missing = sourceStringsKeys - keys
            stringFile to missing
        }
            .filter { it.second.isNotEmpty() }

        if (missingStrings.isNotEmpty()) {
            val stringBuilderErrorText = StringBuilder("Missing translations").append(System.lineSeparator())
            missingStrings.forEach { missing ->
                stringBuilderErrorText
                    .append("=== ${missing.first.parentFile.name}/${missing.first.name} ===")
                    .append(System.lineSeparator())
                    .append(missing.second.joinToString(separator = System.lineSeparator()))
                    .append(System.lineSeparator())

            }
            throw GradleException(stringBuilderErrorText.toString())
        }

    }

    private fun getStringsNameFromXml(strings: File): List<String> {
        val stringsFromXml = DocumentBuilderFactory.newInstance()
            .newDocumentBuilder()
            .parse(strings)
            .getElementsByTagName("string")

        val stringIdentities = stringsFromXml.let { nodeList ->
            (0 until nodeList.length).map { index ->
                val node = nodeList.item(index)
                val name = node.attributes.getNamedItem("name").nodeValue
                name
            }
        }

        return stringIdentities
    }
}
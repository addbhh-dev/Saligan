package com.example.data.local

import android.content.Context
import com.example.data.content.SaliganContentCatalog
import com.example.domain.model.BleptComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.io.File

class SourceFolderStore internal constructor(
    private val storageFile: File?
) {
    constructor() : this(null)

    private val lock = Any()
    private val _folders = MutableStateFlow<Map<String, BleptComponent>>(loadFromDisk())
    val folders: StateFlow<Map<String, BleptComponent>> = _folders.asStateFlow()

    fun getFolder(key: String): BleptComponent? = _folders.value[key]

    fun setFolder(key: String, component: BleptComponent) {
        if (key.isBlank()) return
        synchronized(lock) {
            val next = _folders.value.toMutableMap()
            next[key] = component
            persistToDisk(next)
            _folders.value = next
        }
    }

    fun removeFolder(key: String) {
        if (key.isBlank()) return
        synchronized(lock) {
            if (!_folders.value.containsKey(key)) return
            val next = _folders.value.toMutableMap()
            next.remove(key)
            persistToDisk(next)
            _folders.value = next
        }
    }

    fun resolveSourceFolder(source: ImportedSourceEntity): BleptComponent {
        return _folders.value[source.fileName] ?: inferFromText(source.title)
    }

    fun resolveSavedPdfFolder(pdf: SavedPdfEntity): BleptComponent {
        return _folders.value[pdf.fileName] ?: inferFromText(pdf.title)
    }

    private fun loadFromDisk(): Map<String, BleptComponent> {
        val file = storageFile ?: return emptyMap()
        if (!file.exists()) return emptyMap()
        return runCatching {
            val raw = file.readText(Charsets.UTF_8)
            if (raw.isBlank()) return emptyMap()
            val obj = JSONObject(raw)
            val result = linkedMapOf<String, BleptComponent>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val compName = obj.optString(key, "")
                val comp = runCatching { BleptComponent.valueOf(compName) }.getOrNull()
                if (comp != null && key.isNotBlank()) {
                    result[key] = comp
                }
            }
            result.toMap()
        }.getOrDefault(emptyMap())
    }

    private fun persistToDisk(map: Map<String, BleptComponent>) {
        val file = storageFile ?: return
        runCatching {
            file.parentFile?.mkdirs()
            val obj = JSONObject()
            map.forEach { (key, comp) ->
                obj.put(key, comp.name)
            }
            val tmpFile = File(file.parentFile, "${file.name}.tmp")
            tmpFile.writeText(obj.toString(), Charsets.UTF_8)
            if (!tmpFile.renameTo(file)) {
                file.writeText(obj.toString(), Charsets.UTF_8)
                tmpFile.delete()
            }
        }
    }

    companion object {
        @Volatile
        private var instance: SourceFolderStore? = null

        fun getInstance(context: Context): SourceFolderStore {
            return instance ?: synchronized(this) {
                instance ?: SourceFolderStore(
                    File(context.applicationContext.filesDir, "saligan_source_folders.json")
                ).also { instance = it }
            }
        }

        fun resolveLessonFolder(lesson: ImportedLessonEntity): BleptComponent {
            SaliganContentCatalog.findDomain(lesson.domainId)?.component?.let { return it }
            return inferFromText(lesson.componentName)
        }

        fun resolveQuestionFolder(question: ImportedQuestionEntity): BleptComponent {
            SaliganContentCatalog.findDomain(question.domainId)?.component?.let { return it }
            return inferFromText(question.componentName)
        }

        fun inferFromText(raw: String): BleptComponent {
            val norm = raw.trim().lowercase()
            return when {
                "prof" in norm || "pedagog" in norm || "teaching" in norm || "ethics" in norm ->
                    BleptComponent.PROFESSIONAL_EDUCATION
                "spec" in norm || "social" in norm || "history" in norm || "constit" in norm || "econ" in norm || "geo" in norm ->
                    BleptComponent.SOCIAL_STUDIES
                else -> BleptComponent.GENERAL_EDUCATION
            }
        }
    }
}

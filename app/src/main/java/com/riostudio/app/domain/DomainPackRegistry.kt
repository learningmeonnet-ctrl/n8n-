package com.riostudio.app.domain

import com.riostudio.app.model.DataContracts.DomainPack

/**
 * Versioned domain pack registry. One authoritative registry + independent pack files. Packs are
 * lazily loaded so not every domain's full contents sit in RAM simultaneously (POCO X6 Pro).
 *
 * Packs live under domain_packs/registry.json with per-pack files in domain_packs/<category>/.
 */
class DomainPackRegistry {
    private val packs = java.util.concurrent.ConcurrentHashMap<String, DomainPack>()
    private val loadedCategories = java.util.concurrent.ConcurrentHashMap<String, Boolean>()

    fun register(pack: DomainPack) {
        packs[pack.id] = pack
    }

    fun get(id: String): DomainPack? = packs[id]

    /** All registered pack ids. */
    fun allIds(): List<String> = packs.keys.toList()

    /** Classify a topic and return relevant pack ids (more than one may apply). */
    fun classify(topic: String): List<String> = DomainClassifier.classify(topic, allIds())

    /** Lazily ensure a category's packs are loaded (stub; real impl reads domain_packs/). */
    fun ensureLoaded(category: String) {
        if (!loadedCategories.containsKey(category)) {
            loadedCategories[category] = true
            // Actual pack file loading happens here when asset files are bundled.
        }
    }

    fun unload(category: String) {
        loadedCategories.remove(category)
    }
}

/** Singleton access. */
object DomainPacks {
    @Volatile private var instance: DomainPackRegistry? = null
    fun get(): DomainPackRegistry = instance ?: DomainPackRegistry().also { instance = it }
}

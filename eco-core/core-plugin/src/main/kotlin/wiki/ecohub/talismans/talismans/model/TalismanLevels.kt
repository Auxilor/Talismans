package wiki.ecohub.talismans.talismans.model

private fun levelChainAndRepeat(id: String, lowerLevelOf: (String) -> String?): Pair<List<String>, String?> {
    val visited = linkedSetOf(id)
    var lower = lowerLevelOf(id)

    while (lower != null && visited.add(lower)) {
        lower = lowerLevelOf(lower)
    }

    return visited.toList() to lower
}

/**
 * Every talisman [id] is a higher level of, nearest first, ending before a talisman repeats. [lowerLevelOf]
 * gives the loaded talisman a talisman is a higher level of, or null.
 */
fun lowerLevels(id: String, lowerLevelOf: (String) -> String?): List<String> =
    levelChainAndRepeat(id, lowerLevelOf).first.drop(1)

/** [ids] without any talisman another of [ids] is a higher level of, as `top-level-only` keeps them. */
fun topLevelOnly(ids: Collection<String>, lowerLevelOf: (String) -> String?): Set<String> =
    ids.toSet() - ids.flatMap { lowerLevels(it, lowerLevelOf) }.toSet()

/** The `higherLevelOf` cycle that leads back to [id], starting at [id], or null when there is none. */
fun higherLevelCycle(id: String, lowerLevelOf: (String) -> String?): List<String>? {
    val (chain, repeated) = levelChainAndRepeat(id, lowerLevelOf)
    return chain.takeIf { repeated == id }
}

/**
 * Keeps [entries] by key, in order, until [limit] keys are kept; a repeated key takes its later value
 * while there is room. [limit] is read once, only when the first entry is reached.
 */
fun <K, V> limitedByKey(entries: Sequence<Pair<K, V>>, limit: () -> Int): Map<K, V> {
    val kept = LinkedHashMap<K, V>()
    val max by lazy(LazyThreadSafetyMode.NONE, limit)

    for ((key, value) in entries) {
        if (kept.size >= max) {
            break
        }
        kept[key] = value
    }

    return kept
}

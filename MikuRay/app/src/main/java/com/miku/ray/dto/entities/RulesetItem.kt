package com.miku.ray.dto.entities

import java.util.UUID

data class RulesetItem(
    var remarks: String? = "",
    var ip: List<String>? = null,
    var domain: List<String>? = null,
    var process: List<String>? = null,
    var outboundTag: String = "",
    var port: String? = null,
    var network: String? = null,
    var protocol: List<String>? = null,
    var enabled: Boolean = true,
    var locked: Boolean? = false,

    var id: String = "",
)

/**
 * Ensures every rule in the list has a non-blank, unique, trimmed ID while retaining the first
 * occurrence (locked rules precede imported rules when lists are combined). Safe against null
 * `id` fields produced by Gson when `"id"` is omitted in imported JSON.
 */
internal fun List<RulesetItem>.ensureUniqueIds(): Boolean {
    val seen = HashSet<String>(size)
    var changed = false
    for (rule in this) {
        val rawId = rule.id
        if (rawId.isNullOrBlank()) {
            var replacement: String
            do {
                replacement = UUID.randomUUID().toString()
            } while (!seen.add(replacement))
            rule.id = replacement
            changed = true
            continue
        }

        val trimmedId = rawId.trim()
        if (!seen.add(trimmedId)) {
            var replacement: String
            do {
                replacement = UUID.randomUUID().toString()
            } while (!seen.add(replacement))
            rule.id = replacement
            changed = true
        } else if (rawId != trimmedId) {
            rule.id = trimmedId
            changed = true
        }
    }
    return changed
}

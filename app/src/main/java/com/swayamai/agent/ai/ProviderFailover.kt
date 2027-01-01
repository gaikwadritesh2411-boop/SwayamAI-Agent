package com.swayamai.agent.ai

/**
 * User-configurable provider profile. Providers that expose the OpenAI
 * Chat Completions-compatible API can use the same adapter.
 */
data class AiProviderProfile(
    val id: String,
    val displayName: String,
    val endpoint: String,
    val model: String,
    val apiKey: String,
    val enabled: Boolean = true
) {
    fun validate() {
        require(id.isNotBlank() && displayName.isNotBlank() && model.isNotBlank())
        val uri = java.net.URI(endpoint)
        require(uri.scheme == "https" && !uri.host.isNullOrBlank()) {
            "Provider endpoint must be a valid HTTPS URL."
        }
        require(apiKey.isNotBlank()) { "Provider API key is missing." }
    }
}

data class ProviderAttempt(val providerId: String, val message: String)

/**
 * Ordered provider execution with an explicit auto-switch switch.
 * It never rotates accounts or retries quota exhaustion on the same provider.
 * Failover is only to another provider profile the user configured.
 */
class ProviderFailover(
    private val autoSwitchEnabled: Boolean,
    private val profiles: List<AiProviderProfile>,
    private val execute: suspend (AiProviderProfile, String) -> String
) {
    suspend fun run(prompt: String): Pair<String, String> {
        val candidates = profiles.filter { it.enabled }
        require(candidates.isNotEmpty()) { "Settings मध्ये किमान एक AI provider enable करा." }
        val attempts = mutableListOf<ProviderAttempt>()
        for ((index, profile) in candidates.withIndex()) {
            try {
                profile.validate()
                return execute(profile, prompt) to profile.displayName
            } catch (failure: Exception) {
                attempts += ProviderAttempt(profile.id, failure.message ?: "Provider failed")
                val quotaFailure = failure.message.orEmpty().contains("429") ||
                    failure.message.orEmpty().contains("quota", ignoreCase = true) ||
                    failure.message.orEmpty().contains("rate limit", ignoreCase = true)
                if (!autoSwitchEnabled || index == candidates.lastIndex) {
                    throw IllegalStateException(
                        "AI provider ${profile.displayName} अयशस्वी: ${failure.message}. " +
                            if (quotaFailure) "Quota limit bypass केला जाणार नाही." else "Auto switch बंद आहे किंवा दुसरा provider उपलब्ध नाही."
                    )
                }
            }
        }
        throw IllegalStateException("सर्व configured AI providers अयशस्वी झाले: " +
            attempts.joinToString { "${it.providerId}: ${it.message}" })
    }
}

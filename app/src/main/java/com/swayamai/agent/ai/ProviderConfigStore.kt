package com.swayamai.agent.ai

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Stores all provider profiles as one AES-GCM encrypted JSON payload. */
object ProviderConfigStore {
    private const val ENTRY = "provider_profiles_v1"
    private const val AUTO_SWITCH = "provider_auto_switch"
    private const val SELECTED = "provider_selected_id"

    fun save(context: Context, profiles: List<AiProviderProfile>) {
        val json = JSONArray()
        profiles.forEach { p ->
            json.put(JSONObject().put("id", p.id).put("name", p.displayName)
                .put("endpoint", p.endpoint).put("model", p.model)
                .put("key", p.apiKey).put("enabled", p.enabled))
        }
        ApiKeyVault.saveEncrypted(context, ENTRY, json.toString())
    }

    fun read(context: Context): List<AiProviderProfile> {
        val raw = ApiKeyVault.readEncrypted(context, ENTRY) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { i ->
                val o = array.optJSONObject(i) ?: return@mapNotNull null
                AiProviderProfile(o.optString("id"), o.optString("name"),
                    o.optString("endpoint"), o.optString("model"), o.optString("key"),
                    o.optBoolean("enabled", true))
            }
        } catch (_: Exception) { emptyList() }
    }

    fun autoSwitch(context: Context): Boolean =
        context.getSharedPreferences("swayamai_secure_settings", Context.MODE_PRIVATE)
            .getBoolean(AUTO_SWITCH, true)

    fun setAutoSwitch(context: Context, enabled: Boolean) {
        context.getSharedPreferences("swayamai_secure_settings", Context.MODE_PRIVATE)
            .edit().putBoolean(AUTO_SWITCH, enabled).apply()
    }

    fun selectedId(context: Context): String? =
        context.getSharedPreferences("swayamai_secure_settings", Context.MODE_PRIVATE)
            .getString(SELECTED, null)

    fun setSelectedId(context: Context, id: String) {
        context.getSharedPreferences("swayamai_secure_settings", Context.MODE_PRIVATE)
            .edit().putString(SELECTED, id).apply()
    }
}

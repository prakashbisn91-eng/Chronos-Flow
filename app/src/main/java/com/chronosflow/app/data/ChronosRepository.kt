package com.chronosflow.app.data

import android.content.Context
import com.chronosflow.app.model.ChronosState
import com.chronosflow.app.model.RoutineTemplates
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ChronosRepository(context: Context) {
    private val prefs = context.getSharedPreferences("chronosflow_prefs_v1", Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    fun loadState(): ChronosState {
        val raw = prefs.getString("state_json", null) ?: return RoutineTemplates.defaultState()
        return runCatching { json.decodeFromString<ChronosState>(raw) }
            .getOrElse { RoutineTemplates.defaultState() }
    }

    fun saveState(state: ChronosState) {
        runCatching {
            prefs.edit().putString("state_json", json.encodeToString(state)).apply()
        }
    }

    fun exportJson(state: ChronosState): String {
        return json.encodeToString(state)
    }

    fun importJson(raw: String): Result<ChronosState> {
        return runCatching {
            val decoded = json.decodeFromString<ChronosState>(raw.trim())
            saveState(decoded)
            decoded
        }
    }
}

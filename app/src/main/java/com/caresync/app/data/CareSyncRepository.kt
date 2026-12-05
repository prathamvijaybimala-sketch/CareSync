package com.caresync.app.data

import android.content.Context
import com.caresync.app.domain.PartnerProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CareSyncRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _profile = MutableStateFlow(loadInitialProfile())
    val profile: StateFlow<PartnerProfile> = _profile.asStateFlow()

    private fun loadInitialProfile(): PartnerProfile {
        val stored = prefs.getString(KEY_PROFILE_JSON, null) ?: return PartnerProfile()
        return runCatching { CareSyncSerializer.fromJson(stored) }
            .getOrDefault(PartnerProfile())
    }

    fun updateProfile(transform: (PartnerProfile) -> PartnerProfile) {
        val updated = transform(_profile.value)
        _profile.value = updated
        persist(updated)
    }

    fun replaceProfile(newProfile: PartnerProfile) {
        _profile.value = newProfile
        persist(newProfile)
    }

    fun exportJson(): String = CareSyncSerializer.toJson(_profile.value)

    fun importJson(rawJson: String): Result<PartnerProfile> {
        return runCatching {
            val parsed = CareSyncSerializer.fromJson(rawJson)
            replaceProfile(parsed)
            parsed
        }
    }

    private fun persist(profile: PartnerProfile) {
        prefs.edit()
            .putString(KEY_PROFILE_JSON, CareSyncSerializer.toJson(profile))
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "caresync_local_vault"
        private const val KEY_PROFILE_JSON = "partner_profile_json"
    }
}

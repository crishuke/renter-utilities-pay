package com.renterutilities.pay.data.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.renterutilities.pay.domain.model.RenterProfile
import com.renterutilities.pay.domain.model.RenterSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "renter_session")

class SessionStore(private val context: Context) {
    private val tokenKey = stringPreferencesKey("access_token")
    private val renterIdKey = stringPreferencesKey("renter_id")
    private val renterNameKey = stringPreferencesKey("renter_name")
    private val unitLabelKey = stringPreferencesKey("unit_label")
    private val leaseIdKey = stringPreferencesKey("lease_id")

    val sessionFlow: Flow<RenterSession?> = context.dataStore.data.map { prefs ->
        val token = prefs[tokenKey] ?: return@map null
        val id = prefs[renterIdKey] ?: return@map null
        val name = prefs[renterNameKey] ?: return@map null
        val unit = prefs[unitLabelKey] ?: return@map null
        val lease = prefs[leaseIdKey] ?: return@map null
        RenterSession(
            accessToken = token,
            renter = RenterProfile(
                id = id,
                fullName = name,
                unitLabel = unit,
                leaseId = lease,
            ),
        )
    }

    suspend fun save(session: RenterSession) {
        context.dataStore.edit { prefs ->
            prefs[tokenKey] = session.accessToken
            prefs[renterIdKey] = session.renter.id
            prefs[renterNameKey] = session.renter.fullName
            prefs[unitLabelKey] = session.renter.unitLabel
            prefs[leaseIdKey] = session.renter.leaseId
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}

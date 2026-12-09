package com.team96.speakeasy.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.*

private val Context.store by preferencesDataStore(name = "speakeasy_session")

object SessionManager {
    @Volatile var token: String? = null
        private set
    private lateinit var app: Context
    fun init(context: Context) { app = context.applicationContext }
    private val jwt = stringPreferencesKey("token")
    private val person = stringPreferencesKey("profile")
    private val adapter by lazy { Api.moshi.adapter(User::class.java) }

    suspend fun restore(): User? = withContext(Dispatchers.IO) {
        app.cacheDir.listFiles()?.filter { it.name.startsWith("speech_") }?.forEach { it.delete() }
        val p = app.store.data.first()
        if (p[jwt] == null) return@withContext null
        try {
            val t = TokenCipher.decrypt(requireNotNull(p[jwt]))
            val u = requireNotNull(adapter.fromJson(TokenCipher.decrypt(requireNotNull(p[person]))))
            require(!u.email.isNullOrBlank() && t.isNotBlank())
            token = t
            u
        } catch (e: Exception) { clear(); null }
    }
    suspend fun save(t: String, user: User) = withContext(Dispatchers.IO) {
        require(t.isNotBlank() && !user.email.isNullOrBlank())
        app.store.edit {
            it.clear()
            it[jwt] = TokenCipher.encrypt(t)
            it[person] = TokenCipher.encrypt(adapter.toJson(user))
        }
        token = t
    }
    suspend fun clear() {
        token = null
        app.store.edit { it.clear() }
    }
}

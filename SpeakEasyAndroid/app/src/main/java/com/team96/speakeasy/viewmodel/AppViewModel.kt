package com.team96.speakeasy.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.*
import com.team96.speakeasy.data.*
import com.team96.speakeasy.Reminder
import com.squareup.moshi.Types
import kotlinx.coroutines.*
import java.time.LocalDate
import java.security.MessageDigest
import retrofit2.HttpException
import okhttp3.MultipartBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

data class Visit(val date: LocalDate, val activity: String, val attempts: Int)

class AppViewModel(private val app: Application) : AndroidViewModel(app) {
    var user by mutableStateOf<User?>(null)
        private set
    var ready by mutableStateOf(false)
    var expired by mutableStateOf(false)
    var lessons by mutableStateOf<List<Lesson>>(emptyList())
    var visits by mutableStateOf<List<Visit>>(emptyList())
    var summary by mutableStateOf<ProgressSummary?>(null)
    var recommendation by mutableStateOf<String?>(null)
    var problem by mutableStateOf<String?>(null)
    var syncing by mutableStateOf(false)
    private val prefs = app.getSharedPreferences("garden",0)
    var reduced by mutableStateOf(prefs.getBoolean("reduced",false))
    var slow by mutableStateOf(prefs.getBoolean("slow",false))
    var reminders by mutableStateOf(prefs.getBoolean("reminders",false))
    var goal by mutableIntStateOf(prefs.getInt("goal",3))
    private var job: Job? = null
    private var owner = "guest"
    private var bundled = emptyList<Lesson>()
    init {
        viewModelScope.launch {
            bundled = withContext(Dispatchers.IO) {
                Api.moshi.adapter<List<Lesson>>(Types.newParameterizedType(List::class.java,Lesson::class.java))
                    .fromJson(app.assets.open("lessons.json").bufferedReader().use { it.readText() })!!
            }
            switch(runCatching { SessionManager.restore() }.getOrNull())
            ready = true
        }
    }
    fun configure() {
        prefs.edit().putBoolean("reduced", reduced).putBoolean("slow",slow)
            .putBoolean("reminders", reminders).putInt("goal",goal).apply()
        Reminder.schedule(app, reminders)
    }
    fun switch(u: User?) {
        job?.cancel()
        user = u
        summary = null
        recommendation = null
        problem = null
        syncing = false
        lessons = bundled
        owner = u?.email?.let { MessageDigest.getInstance("SHA-256").digest(it.lowercase().toByteArray())
            .joinToString("") { b -> "%02x".format(b) } } ?: "guest"
        visits = prefs.getString(owner,"").orEmpty().lines().mapNotNull {
            val parts = it.split("|")
            if(parts.size == 3) Visit(LocalDate.parse(parts[0]),parts[1],parts[2].toInt()) else null
        }
        if (u != null) refresh()
    }
    fun finish(name:String, attempts:Int = 1) {
        visits = (listOf(Visit(LocalDate.now(),name,attempts)) + visits).take(5000)
        prefs.edit().putString(owner, visits.joinToString("\n") { it.date.toString() + "|" + it.activity + "|" + it.attempts }).apply()
    }
    fun erase() { prefs.edit().remove(owner).apply(); visits = emptyList() }
    suspend fun logout() {
        job?.cancelAndJoin()
        try { withTimeoutOrNull(1600) { Api.service.logout() } }
        catch (e:Exception) { if (e is CancellationException) throw e }
        finally { withContext(NonCancellable) { SessionManager.clear(); switch(null) } }
    }
    fun refresh() {
        if (user == null || syncing) return
        syncing = true
        problem = null
        job = viewModelScope.launch {
            try {
                val remote = Api.service.me()
                require(remote.email == user?.email)
                SessionManager.save(requireNotNull(SessionManager.token),remote)
                user = remote
                summary = Api.service.progressSummary("me")
                val course = Api.service.lessons()
                require(course.isNotEmpty() && course.all { l -> bundled.any { it.id == l.id && it.phoneme == l.phoneme } })
                lessons = course
                recommendation = Api.service.weekly().recommendation
            } catch(e:Exception) {
                if(e is CancellationException) throw e
                if(e is HttpException && e.code()==401) {
                    SessionManager.clear()
                    job = null
                    switch(null)
                    expired = true
                } else problem = e.explain()
            } finally { syncing = false }
        }
    }
    suspend fun edit(name:String, child:String, age:Int) {
        job?.cancelAndJoin()
        val account = Api.service.personal(mapOf("full_name" to name))
        user = account
        val saved = Api.service.child(ChildEdit(child,age))
        SessionManager.save(requireNotNull(SessionManager.token), saved)
        user = saved
        refresh()
    }
    suspend fun evaluate(file:File, l:Lesson): SpeechResult {
        check(user != null && file.length()>0)
        val type = "text/plain".toMediaType()
        return Api.service.evaluateSpeech(MultipartBody.Part.createFormData("audio","practice.m4a",
            file.asRequestBody("audio/mp4".toMediaType())),l.phoneme.toRequestBody(type),l.id.toString().toRequestBody(type))
    }
    suspend fun save(result:SpeechResult,l:Lesson) {
        require(result.verified())
        val saved = Api.service.saveProgress(SaveProgressRequest(result.evaluationReceipt,l.id,l.phoneme,l.type,
            result.accuracy!!, result.phonemeMatch==true,result.mfccScore ?: 0.0,result.feedback.orEmpty(),0))
        check(saved.accuracy != null && saved.accuracy in 0.0..100.0)
        finish("Speech · "+l.symbol)
        refresh()
    }
    companion object {
        fun starsFor(accuracy:Double) = when { accuracy>=90 -> 3; accuracy>=70 -> 2; accuracy>=50 -> 1; else -> 0 }
    }
}

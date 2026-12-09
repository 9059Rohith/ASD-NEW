package com.team96.speakeasy.data

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {
    @retrofit2.http.PATCH("api/profile/personal")
    suspend fun personal(@Body body: Map<String,String>): User
    @retrofit2.http.PATCH("api/profile/child")
    suspend fun child(@Body body: ChildEdit): User
    @GET("api/parent/weekly")
    suspend fun weekly(): Weekly
    @POST("api/auth/forgot-password")
    suspend fun forgot(@Body body: Map<String,String>): Message
    @POST("api/auth/reset-password")
    suspend fun reset(@Body body: Map<String,String>): Message
    @POST("api/auth/logout")
    suspend fun logout(): retrofit2.Response<Unit>

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @GET("api/profile")
    suspend fun me(): User

    @GET("api/therapy/lessons")
    suspend fun lessons(): List<Lesson>

    @Multipart
    @POST("api/evaluate/speech")
    suspend fun evaluateSpeech(
        @Part audio: MultipartBody.Part,
        @Part("target_phoneme") targetPhoneme: RequestBody,
        @Part("lesson_id") lessonId: RequestBody,
    ): SpeechResult

    @POST("api/progress/save")
    suspend fun saveProgress(@Body body: SaveProgressRequest): SaveProgressResponse

    @GET("api/progress/summary/{userId}")
    suspend fun progressSummary(@Path("userId") userId: String): ProgressSummary
}

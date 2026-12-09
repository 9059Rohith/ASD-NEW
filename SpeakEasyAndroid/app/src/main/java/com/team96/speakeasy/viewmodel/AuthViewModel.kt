package com.team96.speakeasy.viewmodel

import com.team96.speakeasy.data.*
import retrofit2.HttpException
import java.io.IOException

fun Throwable.explain(): String = when(this) {
    is HttpException -> when(code()) {
        401 -> "Check your email and password or sign in again."
        403 -> "Access denied. Check the account you are using."
        409 -> "This email is already registered. Try signing in."
        413,415 -> "Try a shorter recording in a quiet room."
        422,400 -> "Check the details and try again. A recovery code expires after ten minutes."
        429 -> "Please wait a minute before trying again."
        else -> "The service is unavailable. Try again later."
    }
    is IOException -> "We couldn’t connect. Check your network and retry."
    else -> "We couldn’t confirm the result. Please try again."
}

fun strong(s: String) = s == s.trim() && s.length >= 10 && s.toByteArray().size <= 72 &&
    s.any(Char::isUpperCase) && s.any(Char::isLowerCase) && s.any(Char::isDigit) && s.any { !it.isLetterOrDigit() }

fun SpeechResult.verified() = scorable == true && accuracy != null && accuracy in 0.0..100.0 &&
    error.isNullOrBlank() && !evaluationReceipt.isNullOrBlank()

class AuthViewModel : androidx.lifecycle.ViewModel() {
    suspend fun enter(registration: RegisterRequest?, email: String, password: String): User {
        val response = if (registration == null) Api.service.login(LoginRequest(email, password))
                       else Api.service.register(registration)
        val user = requireNotNull(response.user)
        SessionManager.save(response.accessToken, user)
        return user
    }
}

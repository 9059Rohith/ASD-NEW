package com.team96.speakeasy.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.team96.speakeasy.R
import com.team96.speakeasy.data.*
import com.team96.speakeasy.viewmodel.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable fun Account(nav:NavController,mode:String) {
    val vm=LocalGarden.current
    val auth:AuthViewModel=viewModel()
    val scope=rememberCoroutineScope()
    val signup=mode=="register"
    val recovery=mode=="recover"
    val editing=mode=="edit"
    var full by remember { mutableStateOf(vm.user?.fullName.orEmpty()) }
    var child by remember { mutableStateOf(vm.user?.childName.orEmpty()) }
    var age by remember { mutableStateOf(vm.user?.childAge?.toString().orEmpty()) }
    var mail by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var repeat by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }
    var consent by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val title=when(mode){"register"->"Create account";"recover"->"Reset password";"edit"->"Edit family";else->"Sign in"}
    androidx.activity.compose.BackHandler(enabled=busy) {}
    Page(nav,title,canGoBack=!busy) {
        if(signup || editing) {
            Note("One child per family account. A nickname works well.")
            Field("Caregiver name",full){full=it}
            Field("Child nickname",child){child=it}
            Field("Child age (4–12)",age,KeyboardType.Number){age=it.filter(Char::isDigit).take(2)}
        }
        if(!editing) {
            Field("Email",mail,KeyboardType.Email){if(it!=mail) sent=false;mail=it}
            if(recovery && sent) {
                Info("If an account exists and mail delivery is available, enter the code from your email within ten minutes.")
                Field("Six-digit code",code,KeyboardType.Number){code=it.take(6)}
            }
            if(!recovery || sent) Field(if(recovery) "New password" else "Password",pass,KeyboardType.Password){pass=it}
            if(signup || sent) {
                Note("Use 10–72 characters with upper and lower case, a digit and a special character.")
                Field("Confirm password",repeat,KeyboardType.Password){repeat=it}
            }
        }
        if(signup) {
            Note("The service stores your family profile and saved evaluation results. Recording is always optional.")
            Check("I’m an authorised adult and agree to the privacy notice and terms.",consent){consent=it}
            TextButton({nav.go("help")}){Text("Read privacy & terms",color=Pine)}
        }
        if(error.isNotEmpty()) Info(error)
        Action(if(busy)"Please wait…" else if(recovery&&!sent)"Request code" else if(editing)"Save changes" else title,enabled=!busy) {
            val email=mail.trim().lowercase()
            error=when {
                (signup||editing) && (full.trim().length !in 2..100 || child.trim().length !in 2..100 || age.toIntOrNull() !in 4..12) -> "Enter both names and an age from 4 to 12."
                !editing && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Enter a valid email."
                (signup||sent) && (!strong(pass)||repeat!=pass) -> "Check the password requirements and enter the same password twice."
                signup && !consent -> "Review and accept the terms to create an account."
                sent && code.length!=6 -> "Enter the six digits."
                mode=="login" && pass.isBlank() -> "Enter your password."
                else -> ""
            }
            if(error.isEmpty() && !busy) {
                busy=true
                scope.launch {
                    try {
                        when {
                            editing -> {vm.edit(full.trim(),child.trim(),age.toInt());nav.popBackStack()}
                            recovery && !sent -> {Api.service.forgot(mapOf("email" to email));sent=true}
                            recovery -> {Api.service.reset(mapOf("email" to email,"otp" to code,"new_password" to pass));nav.popBackStack()}
                            else -> {
                                val body=if(signup) RegisterRequest(email,pass,repeat,full.trim(),child.trim(),age.toInt()) else null
                                vm.switch(auth.enter(body,email,pass))
                                vm.expired=false
                                nav.root("home")
                            }
                        }
                    } catch(e:Exception) {
                        error=if(signup && (e as? retrofit2.HttpException)?.code()==400) "This email may already be registered. Try signing in." else e.explain()
                    } finally {busy=false}
                }
            }
        }
        if(mode=="login") {
            TextButton({nav.go("recover")}){Text("Forgot password?",color=Pine)}
            Action("Create account",soft=true){nav.go("register")}
        }
        if(sent) TextButton({sent=false;code="";error=""}){Text("Request another code",color=Pine)}
    }
}

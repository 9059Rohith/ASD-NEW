package com.team96.speakeasy.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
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
@Composable fun ProfileScreen(nav:NavController) {
    val vm=LocalGarden.current
    val scope=rememberCoroutineScope()
    var leaving by remember {mutableStateOf(false)}
    androidx.activity.compose.BackHandler(enabled=leaving) {}
    if(leaving) { SplashScreen();return }
    Page(nav,"Family",3) {
        val user=vm.user
        Panel(Peach) {
            H(user?.fullName ?: "Guest garden")
            Note(if(user==null)"Sign in to save speech results and see caregiver guidance." else "Learning with "+user.childName.orEmpty()+"  ·  Tamil")
            if(user!=null) Action("Edit family",Icons.Rounded.Edit){nav.go("edit")}
            else Action("Caregiver sign in",Icons.Rounded.Person){nav.go("login")}
        }
        H("For caregivers")
        Note(vm.recommendation?.takeIf {it.isNotBlank()} ?: if(vm.visits.none { it.activity=="Listening garden" })
            "Listen to a word together and find its picture. Take a break whenever your child wants." else
            "Choose a familiar picture and try saying the word together.")
        Tile("Practice overview","History, matches and badges",Icons.Rounded.Insights,Mint){nav.go("progress")}
        Tile("Preferences","Audio, reminders and motion",Icons.Rounded.Tune,Lilac){nav.go("settings")}
        Tile("Help & privacy","Practice tips and terms",Icons.AutoMirrored.Rounded.HelpOutline,Gold){nav.go("help")}
        vm.problem?.let {Info(it);Action("Retry sync"){vm.refresh()}}
        Action(if(leaving)"Leaving…" else if(user==null)"Back to welcome" else "Sign out",soft=true,enabled=!leaving){
            leaving=true
            scope.launch {
                if(user!=null) vm.logout()
                nav.root("welcome")
            }
        }
    }
}

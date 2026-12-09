package com.team96.speakeasy.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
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
@Composable fun OnboardingScreen(nav:NavController) {
    val vm=LocalGarden.current
    Page(nav) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Icon(Icons.Rounded.Spa,null,tint=Pine,modifier=Modifier.size(32.dp))
            Spacer(Modifier.width(8.dp)); H("VaakMitra",24)
        }
        Column(Modifier.fillMaxWidth().background(Mint,RoundedCornerShape(36.dp)).padding(20.dp),
            horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Art(R.drawable.pippin,"Pippin the cat in a flower garden",208)
            H("வணக்கம்!",30)
            H("Grow with Pippin",23)
            Text("Listen, play and practise Tamil together, one sound at a time.",textAlign=androidx.compose.ui.text.style.TextAlign.Center,fontSize=17.sp,lineHeight=24.sp)
        }
        if(vm.expired) Info("Your session ended. Sign in to continue.")
        Action("Explore offline",Icons.AutoMirrored.Rounded.ArrowForward){nav.root("home")}
        Action("Caregiver sign in",Icons.Rounded.Person,true){nav.go("login")}
        TextButton({nav.go("register")},Modifier.fillMaxWidth()){Text("Create a family account",color=Pine,fontSize=17.sp)}
        Note("Guest activities stay on this device. Only a signed-in caregiver can send audio for feedback.")
        TextButton({nav.go("help")}){Text("Privacy, terms & help",color=Pine)}
    }
}

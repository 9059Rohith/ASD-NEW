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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

@Composable fun Settings(nav:NavController) {
    val vm=LocalGarden.current
    val ctx=LocalContext.current
    var confirm by remember {mutableStateOf(false)}
    var denied by remember {mutableStateOf(false)}
    val request=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        denied=!it;vm.reminders=it;vm.configure()
    }
    Page(nav,"Preferences") {
        Panel(Mint) {
            H("Daily goal")
            Note("Choose activities per day. You can stop anytime.")
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){
                IconButton({vm.goal--;vm.configure()},enabled=vm.goal>1,modifier=Modifier.background(Color.White,CircleShape)){Icon(Icons.Rounded.Remove,"Lower goal")}
                H(vm.goal.toString(),26)
                IconButton({vm.goal++;vm.configure()},enabled=vm.goal<10,modifier=Modifier.background(Color.White,CircleShape)){Icon(Icons.Rounded.Add,"Raise goal")}
            }
        }
        Panel {
            H("Make it comfortable")
            Check("Reduce motion",vm.reduced){vm.reduced=it;vm.configure()}
            Check("Slower listening examples",vm.slow){vm.slow=it;vm.configure()}
            Check("Daily reminder around 5 pm",vm.reminders){
                if(it && android.os.Build.VERSION.SDK_INT>=33) request.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                else {vm.reminders=it;vm.configure();denied=false}
            }
            if(denied) Info("Notifications are off. Enable them in Android settings to receive reminders.")
            Note("Preferences apply to this device. Use Android settings for larger text or microphone access.")
            Action("Android app settings",soft=true) {
                ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.parse("package:"+ctx.packageName)))
            }
        }
        Tile("Help & privacy","Terms and audio credits",Icons.Rounded.Info,Lilac){nav.go("help")}
        if(confirm) {
            Info("Erase this garden’s local activities and badges? Saved online speech results will remain.")
            Action("Confirm erase"){vm.erase();confirm=false}
            Action("Cancel",soft=true){confirm=false}
        } else Action("Erase local history",soft=true,enabled=vm.visits.isNotEmpty()){confirm=true}
    }
}

@Composable fun Help(nav:NavController) {
    val ctx=LocalContext.current
    var credits by remember {mutableStateOf(false)}
    Page(nav,"Help & privacy") {
        Panel(Mint) {
            H("Practise together")
            Note("Open Learn, choose Tamil sounds, tap a letter and listen. Repeat it at a comfortable pace. Recording is optional. Stop if your child wants a break.")
        }
        H("When something goes wrong")
        Note("If sound is quiet, turn up media volume. For microphone access, open Preferences and Android app settings. If feedback fails, check your connection and try a clear, short recording.")
        H("Privacy")
        Note("Guest practice stays on this device. The app uses a temporary microphone file. Erase it, leave the activity or finish submission to remove it. The candle game never uploads audio.")
        Note("Online accounts share the family profile with the service. Sending a clip shares it with the evaluation server, which processes audio and stores saved results. Use a nickname and avoid private information in speech.")
        Note("Sign out on shared devices. Erasing local history does not remove server records. Contact your service administrator for account or data requests.")
        H("Terms of use")
        Note("For adult-supervised learning and research. Only use audio you are authorised to share. Automated feedback can be wrong and is not a clinical assessment. Do not rely on it to make treatment decisions.")
        Action(if(credits)"Hide audio credits" else "Audio credits",soft=true){credits=!credits}
        if(credits) Note(remember {ctx.assets.open("ATTRIBUTION.md").bufferedReader().use {it.readText()}})
    }
}

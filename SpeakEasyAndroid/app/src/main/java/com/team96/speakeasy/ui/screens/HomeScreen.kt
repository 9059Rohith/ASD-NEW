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
@Composable fun HomeScreen(nav:NavController) {
    val vm=LocalGarden.current
    val today = vm.visits.count { it.date==LocalDate.now() }
    val next=vm.lessons.firstOrNull { l -> vm.visits.none { it.activity.endsWith("· "+l.symbol) } } ?: vm.lessons.first()
    Page(nav,"VaakMitra",0) {
        Row(Modifier.fillMaxWidth().background(Mint,Round).padding(18.dp),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                Text("வணக்கம்",fontSize=18.sp,color=Pine,fontWeight=FontWeight.Bold)
                H("Hi, "+(vm.user?.childName ?: "friend")+"!",27)
                Note("Let’s play with Tamil sounds.")
            }
            Art(R.drawable.pippin,null,115)
        }
        Panel(Gold) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Icon(Icons.Rounded.WbSunny,null);Spacer(Modifier.width(9.dp));H("Today’s garden",19)
                Spacer(Modifier.weight(1f)); Text("$today / "+vm.goal,fontWeight=FontWeight.Bold)
            }
            Meter(today.toFloat()/vm.goal)
            Note(if(today>=vm.goal) "Goal reached. Enjoy a little rest!" else "Every activity grows your garden.")
        }
        H("Up next")
        Tile("Practise "+next.symbol,next.english+"  ·  Listen and repeat",Icons.Rounded.Mic,Peach){nav.go("practice/"+next.id)}
        Tile("Picture pairs","Find the matching word",Icons.Rounded.Interests,Lilac){nav.go("picture")}
        if(vm.visits.isNotEmpty()) {
            H("Recently played")
            Note(vm.visits.first().activity+"   ·   "+vm.visits.first().date)
            Action("See my badges",Icons.Rounded.EmojiEvents,true){nav.go("rewards")}
        }
        if(vm.user==null) Note("Guest garden  ·  Saved on this device")
        vm.problem?.let {Info(it);Action("Retry sync"){vm.refresh()} }
    }
}

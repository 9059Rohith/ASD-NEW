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
@Composable fun ProgressScreen(nav:NavController) {
    val vm=LocalGarden.current
    val today=LocalDate.now()
    val visits=vm.visits
    Page(nav,"My progress",2) {
        if(visits.isEmpty()) {
            Panel(Mint) {H("A fresh garden");Note("Try one activity to grow your first leaf.");Action("Explore activities"){nav.go("learn")} }
        } else {
            val week=(6 downTo 0).map { today.minusDays(it.toLong()) }
            val counts=week.map { d -> visits.count {it.date==d} }
            Panel(Mint) {
                H("Last 7 days  ·  "+counts.sum())
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.Bottom) {
                    week.forEachIndexed {i,d->
                        Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally) {
                            Text(counts[i].toString(),fontWeight=FontWeight.Bold)
                            Box(Modifier.padding(vertical=6.dp).width(16.dp).height((5+70*counts[i]/maxOf(1,counts.max())).dp)
                                .background(if(counts[i]==0) Color.White else Pine,CircleShape))
                            Text(d.dayOfWeek.name.take(2),fontSize=12.sp)
                        }
                    }
                }
                Note("Last 30 days   ·   "+visits.count {it.date in today.minusDays(29)..today}+" activities")
            }
            H("On this device")
            Panel {
                visits.groupBy {it.activity}.forEach { (name,all)->
                    Text(name+"  ·  "+all.size,fontWeight=FontWeight.Bold)
                    if(all.any {it.attempts>1}) Note("Four cards per round. Latest round took "+all.first().attempts+" choices.")
                }
            }
        }
        Tile("My badges","Celebrate each step",Icons.Rounded.EmojiEvents,Gold){nav.go("rewards")}
        if(vm.user!=null) {
            H("Saved speech practice")
            vm.summary?.let { s ->
                Panel(Lilac) {
                    H(""+s.totalSessions+(if(s.totalSessions==1)" recording" else " recordings")+"  ·  "+s.totalStars+" stars",18)
                    Note(""+s.completedLessons+" of "+s.totalLessons+" lessons completed")
                    if((s.totalSessions ?: 0)>0) {
                        s.avgAccuracy?.let { Note("Mean of best lesson matches  ·  "+it+"%") }
                        s.chartData.orEmpty().forEach { p ->
                            val l=vm.lessons.find {it.id==p.lessonId}
                            p.accuracy?.let { value ->
                                Text(p.date.orEmpty()+"    "+l?.symbol.orEmpty()+"   ·   "+value.toInt()+"%")
                                Meter(value.toFloat()/100)
                            }
                        }
                    } else Note("Your first saved recording will appear here.")
                }
            }
            Note("Sound matches are automated learning feedback. They cannot diagnose a condition.")
            vm.problem?.let {Info(it)}
            Action(if(vm.syncing)"Updating…" else "Refresh results",soft=true,enabled=!vm.syncing){vm.refresh()}
        }
        if(visits.isNotEmpty()) {
            H("Recent activities")
            visits.take(30).forEach {Note(it.date.toString()+"    "+it.activity)}
        }
    }
}

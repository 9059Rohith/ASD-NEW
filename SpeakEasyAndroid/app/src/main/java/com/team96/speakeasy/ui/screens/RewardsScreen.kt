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
@Composable fun RewardsScreen(nav:NavController) {
    val v=LocalGarden.current.visits
    Page(nav,"My badges") {
        Art(R.drawable.pippin,null,100)
        H("Your growing garden")
        Note("These badges celebrate time spent learning on this device.")
        listOf(Triple("First leaf","Finish an activity",v.isNotEmpty()),
            Triple("Sound explorer","Practise three different sounds",v.mapNotNull { it.activity.split(" · ").getOrNull(1) }.distinct().size>=3),
            Triple("Kind detective","Complete Feeling faces",v.any {it.activity=="Feeling faces"}),
            Triple("Garden visitor","Play on three different days",v.distinctBy {it.date}.size>=3)
        ).forEach { (name,task,earned) ->
            Panel(if(earned)Gold else Color.White) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Icon(if(earned) Icons.Rounded.EmojiEvents else Icons.Rounded.Spa,null)
                    Spacer(Modifier.width(10.dp));H(name,19)
                }
                Note(if(earned)"Earned  ·  "+task else task)
            }
        }
    }
}

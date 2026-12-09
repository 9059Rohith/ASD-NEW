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
val pictures=listOf(R.drawable.amma,R.drawable.appa,R.drawable.maram,R.drawable.pazham)
val meanings=listOf("Mother","Father","Tree","Fruit")
val voices=listOf(R.raw.voice_a,R.raw.voice_aa,R.raw.voice_i,R.raw.voice_ii,R.raw.voice_u,R.raw.voice_uu,
    R.raw.voice_e,R.raw.voice_ee,R.raw.voice_ai,R.raw.voice_o,R.raw.voice_oo,R.raw.voice_au,
    R.raw.voice_amma,R.raw.voice_appa,R.raw.voice_maram,R.raw.voice_pazham)

@Composable fun LessonsScreen(nav:NavController) {
    val vm=LocalGarden.current
    Page(nav,"Let’s learn",1) {
        Tile("Tamil sounds","12 vowels and 4 words",Icons.Rounded.RecordVoiceOver,Mint){nav.go("library")}
        H("Play together")
        Tile("Picture pairs","Match a picture to a word",Icons.Rounded.Interests,Peach){nav.go("picture")}
        Tile("Listening garden","Hear a word and find it",Icons.Rounded.Headphones,Lilac){nav.go("listen")}
        Tile("Feeling faces","Look for clues in each face",Icons.Rounded.Mood,Gold){nav.go("feelings")}
        Tile("Candle game","Play with microphone sounds",Icons.Rounded.Cake,Mint){nav.go("candle")}
        if(vm.syncing) Note("Checking for lesson updates…")
        vm.problem?.let {Info("Using the built-in lessons. "+it);Action("Retry"){vm.refresh()}}
    }
}
@Composable fun Library(nav:NavController) {
    val vm=LocalGarden.current
    Page(nav,"Tamil sounds") {
        H("Vowels  ·  உயிரெழுத்துகள்",19)
        vm.lessons.filter { it.type=="letter" }.chunked(3).forEach {row->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                row.forEach { l->
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(22.dp)).background(listOf(Mint,Peach,Lilac)[(l.id-1)%3])
                        .clickable {nav.go("practice/"+l.id)}.padding(vertical=12.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                        H(l.symbol,30);Note(l.english)
                    }
                }
            }
        }
        H("Words  ·  சொற்கள்")
        vm.lessons.filter {it.type=="word"}.forEach { l->
            Row(Modifier.fillMaxWidth().clip(Round).background(Color.White).clickable {nav.go("practice/"+l.id)}.padding(12.dp),
                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                Art(pictures[l.id-13],null,68);Column { H(l.symbol);Note(meanings[l.id-13]+"  ·  "+l.english) }
            }
        }
    }
}

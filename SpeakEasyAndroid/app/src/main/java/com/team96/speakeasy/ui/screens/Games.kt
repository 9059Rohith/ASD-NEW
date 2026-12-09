package com.team96.speakeasy.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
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
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.*

private val feelings=listOf("Happy","Sad","Surprised","Calm")
private val clues=listOf("A big smile","A downturned mouth and a tear","Wide eyes and a round mouth","Closed eyes and a soft smile")

@Composable private fun Face(n:Int) {
    Canvas(Modifier.size(152.dp).semantics { contentDescription=clues[n] }) {
        val w=size.width
        drawCircle(Color(0xFFFFCD71))
        val stroke=Stroke(.036f*w,cap=StrokeCap.Round)
        for(x in listOf(.32f,.68f)) {
            if(n==3) drawArc(Ink,10f,160f,false,Offset(w*(x-.08f),w*.32f),Size(.16f*w,.09f*w),style=stroke)
            else drawCircle(Ink,w*(if(n==2).06f else .04f),Offset(w*x,w*.39f))
            drawCircle(Color(0xFFF49C69),w*.07f,Offset(w*(if(x<.5f).22f else .78f),w*.56f))
        }
        when(n) {
            1->{drawArc(Ink,205f,130f,false,Offset(.33f*w,.62f*w),Size(.34f*w,.24f*w),style=stroke)
                drawOval(Color(0xFF5699BC),Offset(.28f*w,.46f*w),Size(.06f*w,.1f*w))}
            2->drawCircle(Ink,.10f*w,Offset(w*.5f,w*.68f))
            else->drawArc(Ink,15f,150f,false,Offset(.32f*w,.51f*w),Size(.36f*w,(if(n==3).14f else .24f)*w),style=stroke)
        }
    }
}

@Composable fun Game(nav:NavController,kind:String) {
    val vm=LocalGarden.current
    val sound=listener()
    val faces=kind=="feelings"
    val listen=kind=="listen"
    val title=if(faces)"Feeling faces" else if(listen)"Listening garden" else "Picture pairs"
    var order by remember { mutableStateOf((0..3).shuffled()) }
    var step by remember {mutableIntStateOf(0)}
    var attempts by remember {mutableIntStateOf(0)}
    var hint by remember {mutableStateOf(false)}
    var correct by remember {mutableStateOf(false)}
    val i=order[step]
    val options=remember(step,order){(0..3).shuffled()}
    var heard by remember(step,order){mutableStateOf(false)}
    Page(nav,title) {
        Note("Card "+(step+1)+" of 4")
        Meter((step+(if(correct)1 else 0))/4f)
        if(correct) {
            Celebration(if(step==3)"Four discoveries!" else "You found it!")
            if(faces) Note(clues[i]+". People show feelings in different ways.")
            else {
                H(meanings[i]+"  ·  "+vm.lessons.first {it.id==i+13}.symbol)
                Action("Hear the word",Icons.AutoMirrored.Rounded.VolumeUp,true){sound.play(i+13,vm.slow)}
            }
            Action(if(step==3)"Finish" else "Next card"){
                sound.stop()
                if(step==3) nav.popBackStack() else {step++;correct=false;hint=false}
            }
        } else {
            Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)){
                H(if(faces)"How might they feel?" else if(listen)"Which word did you hear?" else "What do you see?",20)
                if(faces) Face(i)
                else if(listen) Action(if(heard)"Listen again" else "Play word",Icons.AutoMirrored.Rounded.VolumeUp){
                    sound.play(i+13,vm.slow);heard=!sound.error
                } else Art(pictures[i],meanings[i],142)
            }
            if(hint) Info(if(faces)clues[i] else "Look for "+meanings[i].lowercase()+". Take your time.")
            if(!listen||heard) options.forEachIndexed { index,j ->
                val word=if(faces) feelings[j] else vm.lessons.first {it.id==j+13}.symbol+"   ·   "+meanings[j]
                Row(Modifier.fillMaxWidth().clip(Round).background(listOf(Mint,Lilac,Peach,Gold)[index]).clickable {
                    if(!correct) {
                        attempts++
                        if(j==i) {
                            correct=true;hint=false
                            if(step==3) vm.finish(title,attempts)
                        } else hint=true
                    }
                }.padding(14.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    if(listen) Art(pictures[j],null,48)
                    H(word,18)
                }
            }
        }
        if(sound.error) Info("Couldn’t play this example. Please try again.")
    }
}

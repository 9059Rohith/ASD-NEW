package com.team96.speakeasy.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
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
import android.Manifest
import android.media.MediaPlayer
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.*
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.findViewTreeLifecycleOwner
import com.team96.speakeasy.audio.VoiceRecorder
import java.io.File

class Listening(private val context:Context) {
    private var player:MediaPlayer?=null
    var error by mutableStateOf(false)
    var playing by mutableStateOf(false)
    fun stop() { player?.release();player=null;playing=false }
    fun play(id:Int,slow:Boolean,file:File?=null) {
        stop()
        error=false
        try {
            val p=if(file==null) requireNotNull(MediaPlayer.create(context,voices[id-1]))
                else MediaPlayer().also { player=it;it.setDataSource(file.absolutePath);it.prepare() }
            player=p
            p.setOnCompletionListener { if(player===it) stop() }
            p.setOnErrorListener { _,_,_ -> error=true;stop();true }
            playing=true
            if(slow && file==null) p.playbackParams=p.playbackParams.setSpeed(.8f)
            p.start()
        } catch(e:Exception){stop();error=true}
    }
}
@Composable fun listener():Listening {
    val ctx=LocalContext.current
    val sound=remember { Listening(ctx) }
    val owner=requireNotNull(LocalView.current.findViewTreeLifecycleOwner())
    DisposableEffect(owner) {
        val observer=LifecycleEventObserver { _,e -> if(e==Lifecycle.Event.ON_STOP) sound.stop() }
        owner.lifecycle.addObserver(observer)
        onDispose {owner.lifecycle.removeObserver(observer);sound.stop()}
    }
    return sound
}

@Composable fun PracticeScreen(nav:NavController,id:Int) {
    val vm=LocalGarden.current
    val l=vm.lessons.firstOrNull {it.id==id} ?: return
    val ctx=LocalContext.current
    val mic=remember { VoiceRecorder(ctx) }
    val player=listener()
    val owner=requireNotNull(LocalView.current.findViewTreeLifecycleOwner())
    var recording by remember { mutableStateOf(false) }
    var clip by remember {mutableStateOf<File?>(null)}
    var message by remember { mutableStateOf("") }
    var consent by remember {mutableStateOf(false)}
    var busy by remember {mutableStateOf(false)}
    var done by remember {mutableStateOf(false)}
    var result by remember {mutableStateOf<SpeechResult?>(null)}
    var level by remember {mutableFloatStateOf(0f)}
    val scope=rememberCoroutineScope()
    fun clear() {
        player.stop()
        mic.cancel()
        recording=false;clip=null;consent=false
    }
    fun start() {
        if(busy || recording) return
        clear()
        message=""
        recording=mic.start()
        if(!recording) message="Microphone unavailable. Close other audio apps and try again."
    }
    fun stop() {
        clip=mic.stop()?.takeIf { it.length()>0 }
        recording=false
        if(clip==null) message="We didn’t get a clear recording. Try again when ready."
    }
    val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if(it) start() else message="Microphone off. You can still listen or enable it in Android settings."
    }
    DisposableEffect(owner) {
        val observer=LifecycleEventObserver { _,e ->
            if(e==Lifecycle.Event.ON_STOP && (recording || clip!=null) && !busy) {
                clear();message="Practice paused. Your recording was removed."
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer);clear() }
    }
    LaunchedEffect(recording) {
        if(recording) {
            repeat(190) {
                kotlinx.coroutines.delay(100)
                if(!vm.reduced) level=mic.amplitude()/32767f
            }
            if(recording) stop()
        }
    }
    fun submit() {
        if(busy || vm.user==null || (result==null && (!consent || clip==null))) return
        busy=true;player.stop();message=""
        scope.launch {
            try {
                val r=result ?: vm.evaluate(requireNotNull(clip),l)
                if(!r.verified()) message=r.feedback?.takeIf {it.isNotBlank()} ?: "No score available. Listen and try again."
                else {
                    result=r
                    vm.save(r,l)
                    done=true
                }
            } catch(e:Exception) {
                message=(if(result==null) "No score received. " else "Result not saved. ")+e.explain()
            } finally {clear();busy=false}
        }
    }
    androidx.activity.compose.BackHandler(enabled=busy) {}
    Page(nav,"Speech practice",canGoBack=!busy) {
        Panel(if(id<=12) Lilac else Peach) {
            Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)) {
                if(id>12) Art(pictures[id-13],meanings[id-13],104)
                H(l.symbol,if(id>12) 36 else 66)
                H(l.english+(if(id>12) "  ·  "+meanings[id-13] else ""),18)
            }
            Note(l.tip)
            if(id in listOf(2,4,6,8,11)) Note("For this activity, hold the sound for just over one second.")
            if(id>12) Note("Word matching is experimental. It can miss clear speech. Practise without scoring anytime.")
            if(!recording && !busy) Action(if(player.playing)"Stop audio" else "Listen",Icons.AutoMirrored.Rounded.VolumeUp) {
                if(player.playing) player.stop() else player.play(id,vm.slow)
            }
        }
        if(player.error) Info("Couldn’t play this clip. Please try recording again.")
        if(message.isNotBlank()) Info(message)
        when {
            busy -> {LinearProgressIndicator(Modifier.fillMaxWidth(),color=Pine);Note("Checking your recording…")}
            done -> {
                Celebration("Lovely practice!")
                result?.let { r ->
                    H("Sound match  ·  "+r.accuracy!!.toInt()+"%")
                    Note(r.feedback.orEmpty().ifBlank {l.tip})
                    r.weakestSyllable?.takeIf {it.isNotBlank()}?.let {Note("Try this part slowly   ·   "+it)}
                }
                Action("Next sound",Icons.AutoMirrored.Rounded.ArrowForward){nav.navigate("practice/"+(id%16+1)){popUpTo("practice/{id}"){inclusive=true}}}
                Action("Practise again",soft=true){done=false;result=null;message=""}
            }
            result!=null -> {
                Action("Retry save"){submit()}
                Action("Discard result",soft=true){result=null;message=""}
            }
            recording -> {
                H("Listening…")
                if(!vm.reduced) Meter(level)
                Action("Stop recording",Icons.Rounded.Stop){stop()}
                Action("Cancel",soft=true){clear()}
            }
            clip!=null -> {
                Action("Play my voice",Icons.Rounded.PlayArrow){player.play(id,false,clip)}
                Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    Box(Modifier.weight(1f)){Action("Retake",soft=true){start()}}
                    Box(Modifier.weight(1f)){Action("Erase",soft=true){clear()}}
                }
                if(vm.user!=null) {
                    Check("As caregiver, I agree to send this clip for analysis and save the result.",consent){consent=it}
                    Action("Send for feedback",enabled=consent){submit()}
                } else Note("Only you can hear this. Sign in through Family for online speech feedback.")
            }
            else -> {
                Action("Record my voice",Icons.Rounded.Mic){permission.launch(Manifest.permission.RECORD_AUDIO)}
                Note("Record up to 19 seconds. Listen before deciding whether to share.")
            }
        }
        if(!recording && !busy && !done && result==null) Action("Finish without a score",Icons.Rounded.Check,true) {
            if(!done) { clear();vm.finish("Practice · "+l.symbol);done=true;message="" }
        }
    }
}

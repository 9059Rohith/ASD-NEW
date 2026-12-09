package com.team96.speakeasy.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.*

val Ink=Color(0xFF173F38)
val Pine=Color(0xFF14634F)
val Mint=Color(0xFFD9F1E4)
val Paper=Color(0xFFFFFBF2)
val Peach=Color(0xFFFFE4CA)
val Lilac=Color(0xFFE9E4FF)
val Gold=Color(0xFFFFEBAF)
val Muted=Color(0xFF465F59)
val Round=RoundedCornerShape(26.dp)
val LocalGarden=staticCompositionLocalOf<AppViewModel> { error("Garden not loaded") }
val tabs=listOf("Home","Learn","Progress","Family")
val symbols=listOf(Icons.Rounded.Home,Icons.Rounded.AutoStories,Icons.Rounded.Spa,Icons.Rounded.FamilyRestroom)

fun NavController.go(path:String) = navigate(path) { launchSingleTop = true }
fun NavController.root(path:String) = navigate(path) { popUpTo(graph.id) { inclusive = true }; launchSingleTop = true }

@Composable fun Page(nav:NavController,title:String="",tab:Int=-1,canGoBack:Boolean=true,body:@Composable ColumnScope.()->Unit) {
    Scaffold(containerColor=Paper,contentColor=Ink, bottomBar={
        if(tab>=0) Row(Modifier.fillMaxWidth().background(Color.White).navigationBarsPadding().padding(vertical=7.dp)) {
            tabs.forEachIndexed { i,t ->
                Column(Modifier.weight(1f).clip(Round).clickable {
                    if(i!=tab) nav.navigate(t.lowercase()) { popUpTo("home");launchSingleTop=true }
                }.padding(vertical=4.dp).semantics { selected=i==tab }, horizontalAlignment=Alignment.CenterHorizontally) {
                    Icon(symbols[i],null,Modifier.clip(CircleShape).background(if(i==tab) Mint else Color.Transparent)
                        .padding(horizontal=16.dp,vertical=5.dp),tint=if(i==tab) Pine else Muted)
                    Text(t,fontSize=13.sp,fontWeight=if(i==tab) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).consumeWindowInsets(pad).imePadding(),contentAlignment=Alignment.TopCenter) {
            Column(Modifier.widthIn(max=560.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp,16.dp,20.dp,28.dp),
                verticalArrangement=Arrangement.spacedBy(14.dp)) {
                if(title.isNotEmpty()) Row(verticalAlignment=Alignment.CenterVertically) {
                    if(tab<0) IconButton({nav.popBackStack()},Modifier.background(Color.White,CircleShape),enabled=canGoBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack,"Back")
                    }
                    if(tab<0) Spacer(Modifier.width(12.dp))
                    Text(title,Modifier.weight(1f).semantics { heading() },fontSize=26.sp,lineHeight=32.sp,fontWeight=FontWeight.ExtraBold)
                    if(tab>=0) IconButton({nav.go("settings")},Modifier.background(Mint,CircleShape)) {Icon(Icons.Rounded.Tune,"Settings")}
                }
                body()
            }
        }
    }
}
@Composable fun Panel(color:Color=Color.White,content:@Composable ColumnScope.()->Unit) {
    Column(Modifier.fillMaxWidth().clip(Round).background(color).padding(19.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)
}
@Composable fun H(s:String,size:Int=21) = Text(s,Modifier.semantics { heading() },Ink,fontSize=size.sp,lineHeight=(size+7).sp,fontWeight=FontWeight.ExtraBold)
@Composable fun Note(s:String) = Text(s,color=Muted,fontSize=16.sp,lineHeight=23.sp)
@Composable fun Info(s:String) = Text(s,Modifier.fillMaxWidth().background(Peach,Round).padding(16.dp).semantics { liveRegion=LiveRegionMode.Polite },Ink,fontSize=16.sp)
@Composable fun Art(id:Int,desc:String?,size:Int=86) = Image(painterResource(id),desc,Modifier.size(size.dp).clip(CircleShape),contentScale=ContentScale.Crop)
@Composable fun Action(s:String,icon:ImageVector?=null,soft:Boolean=false,enabled:Boolean=true,click:()->Unit) {
    Button(click,Modifier.fillMaxWidth().heightIn(min=56.dp),enabled=enabled,shape=RoundedCornerShape(19.dp),
        colors=ButtonDefaults.buttonColors(containerColor=if(soft) Mint else Pine,contentColor=if(soft) Ink else Color.White)) {
        if(icon!=null){Icon(icon,null);Spacer(Modifier.width(9.dp))}
        Text(s,fontSize=17.sp,fontWeight=FontWeight.Bold,lineHeight=23.sp)
    }
}
@Composable fun Tile(name:String,detail:String,icon:ImageVector,color:Color,onClick:()->Unit) {
    Row(Modifier.fillMaxWidth().clip(Round).background(color).clickable(onClick=onClick).padding(15.dp),
        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        Icon(icon,null,Modifier.background(Color.White.copy(.76f),CircleShape).padding(12.dp).size(25.dp),tint=Ink)
        Column(Modifier.weight(1f)){H(name,18);if(detail.isNotBlank()) Note(detail)}
        Icon(Icons.Rounded.ChevronRight,null)
    }
}
@Composable fun Field(label:String,v:String,kind:KeyboardType=KeyboardType.Text,change:(String)->Unit) {
    OutlinedTextField(v,change,label={Text(label)},modifier=Modifier.fillMaxWidth(),singleLine=true,
        keyboardOptions=KeyboardOptions(keyboardType=kind),shape=RoundedCornerShape(16.dp),
        visualTransformation=if(kind==KeyboardType.Password) PasswordVisualTransformation() else VisualTransformation.None,
        colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Pine,focusedLabelColor=Pine,focusedTextColor=Ink,unfocusedTextColor=Ink))
}
@Composable fun Check(label:String,on:Boolean,change:(Boolean)->Unit) {
    Row(Modifier.fillMaxWidth().clip(Round).toggleable(value=on, role=Role.Checkbox, onValueChange=change).heightIn(min=52.dp),verticalAlignment=Alignment.CenterVertically) {
        Checkbox(on,null,modifier=Modifier.padding(12.dp),colors=CheckboxDefaults.colors(checkedColor=Pine));Text(label,Modifier.weight(1f),fontSize=16.sp)
    }
}
@Composable fun Meter(value:Float) {
    val current by androidx.compose.animation.core.animateFloatAsState(value.coerceIn(0f,1f),
        animationSpec=androidx.compose.animation.core.tween(if(LocalGarden.current.reduced) 0 else 340),label="progress")
    Box(Modifier.fillMaxWidth().height(12.dp).clip(CircleShape).background(Color(0xFFC5D9D0))) {
        Box(Modifier.fillMaxWidth(current).fillMaxHeight().clip(CircleShape).background(Pine))
    }
}
@Composable fun Celebration(label:String) {
    val reduced = LocalGarden.current.reduced
    var show by remember { mutableStateOf(reduced) }
    LaunchedEffect(Unit){show=true}
    androidx.compose.animation.AnimatedVisibility(visible=show, enter=androidx.compose.animation.fadeIn()+androidx.compose.animation.scaleIn(initialScale=.95f)) {
        Panel(Gold){ Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
            Art(R.drawable.pippin,null,60);Text(label,Modifier.weight(1f).semantics { liveRegion=LiveRegionMode.Polite },fontSize=19.sp,fontWeight=FontWeight.Bold)
        }}
    }
}

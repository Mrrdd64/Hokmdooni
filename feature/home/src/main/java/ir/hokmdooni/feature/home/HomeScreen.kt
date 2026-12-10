package ir.hokmdooni.feature.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Cream = Color(0xFFFFF4DE)
private val Navy = Color(0xFF34405C)
private val Coral = Color(0xFFFF6B81)
private val Orange = Color(0xFFFFAD42)
private val Sky = Color(0xFF59C7F5)
private val Purple = Color(0xFF9875E8)

@Composable
fun HomeScreen(
    onStartGame: () -> Unit,
    onOpenPlayers: () -> Unit,
    onOpenTeams: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenTournament: () -> Unit
) {
    val motion = rememberInfiniteTransition(label = "home-motion")
    val tilt by motion.animateFloat(-7f, 7f,
        infiniteRepeatable(tween(2300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "hero-tilt")
    val floatY by motion.animateFloat(0f, -8f,
        infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "hero-float")
    val playPulse by motion.animateFloat(1f, 1.025f,
        infiniteRepeatable(tween(1150, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "play-idle-pulse")
    LazyColumn(Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.size(52.dp).shadow(8.dp, RoundedCornerShape(17.dp))
                        .background(Brush.linearGradient(listOf(Orange, Coral)), RoundedCornerShape(17.dp)),
                        contentAlignment = Alignment.Center) {
                        Text("♛", color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
                    }
                    Column {
                        Text("حکم‌دونی", color = Navy, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                        Text("باشگاه دورهمی‌های به‌یادماندنی", color = Navy.copy(alpha=.62f), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Surface(color=Color.White, shape=CircleShape, shadowElevation=3.dp, border=BorderStroke(1.dp,Purple.copy(alpha=.25f))) {
                    Row(Modifier.padding(horizontal=11.dp,vertical=8.dp), verticalAlignment=Alignment.CenterVertically,
                        horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                        Box(Modifier.size(30.dp).background(Brush.linearGradient(listOf(Sky,Purple)),CircleShape),contentAlignment=Alignment.Center) {
                            Text("۱",color=Color.White,fontWeight=FontWeight.Black)
                        }
                        Column {
                            Text("پروفایل محلی",color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelMedium)
                            Text("روی این دستگاه",color=Navy.copy(alpha=.6f),style=MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        item {
            Box(Modifier.fillMaxWidth().height(270.dp).shadow(14.dp,RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF7558D0),Color(0xFF493A9A),Color(0xFF263D78))))) {
                Box(Modifier.align(Alignment.TopEnd).offset(x=30.dp,y=(-42).dp).size(185.dp).background(Color.White.copy(alpha=.08f),CircleShape))
                Box(Modifier.align(Alignment.BottomStart).offset(x=(-35).dp,y=45.dp).size(150.dp).background(Orange.copy(alpha=.13f),CircleShape))
                Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.65f).padding(start=19.dp,top=15.dp,bottom=15.dp),
                    verticalArrangement=Arrangement.spacedBy(9.dp)) {
                    Surface(color=Color.White.copy(alpha=.18f),shape=CircleShape) {
                        Text("♠  میز چهارنفره",Modifier.padding(horizontal=12.dp,vertical=6.dp),color=Color.White,fontWeight=FontWeight.Bold)
                    }
                    Text("آماده‌ای\nقهرمان؟",color=Color.White,style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Black)
                    Text("چهار بازیکن، دو تیم، یک جام طلایی",color=Color(0xFFE8E5FF),style=MaterialTheme.typography.bodySmall)
                    Button(onClick=onStartGame,modifier=Modifier.height(52.dp).graphicsLayer { scaleX=playPulse; scaleY=playPulse },
                        shape=RoundedCornerShape(18.dp),colors=ButtonDefaults.buttonColors(containerColor=Orange,contentColor=Navy),
                        elevation=ButtonDefaults.buttonElevation(defaultElevation=7.dp,pressedElevation=1.dp),
                        contentPadding=PaddingValues(horizontal=21.dp,vertical=10.dp)) {
                        Text("شروع بازی",fontWeight=FontWeight.Black,style=MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.width(8.dp)); Text("◀",fontWeight=FontWeight.Black)
                    }
                }
                Column(Modifier.align(Alignment.CenterEnd).padding(end=13.dp).graphicsLayer {
                    rotationZ=tilt; translationY=floatY
                },horizontalAlignment=Alignment.CenterHorizontally) {
                    Text("👑",style=MaterialTheme.typography.displayLarge)
                    Row(horizontalArrangement=Arrangement.spacedBy((-23).dp)) {
                        MiniCard("♠",Navy,Modifier.padding(top=18.dp))
                        MiniCard("♥",Coral,Modifier.padding(bottom=7.dp))
                    }
                    Surface(color=Orange,shape=CircleShape,shadowElevation=4.dp) {
                        Text("میز حکم‌دونی",Modifier.padding(horizontal=9.dp,vertical=4.dp),color=Navy,fontWeight=FontWeight.Black,style=MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item {
            Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                Text("باشگاه حکم‌دونی",color=Navy,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Black)
                Text("همراهان و افتخاراتت را مدیریت کن",color=Navy.copy(alpha=.62f),style=MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Row(horizontalArrangement=Arrangement.spacedBy(11.dp)) {
                FeatureTile("بازیکنان","پروفایل همراهان","♟",Sky,Modifier.weight(1f),onOpenPlayers)
                FeatureTile("تیم‌ها","زوج‌های قهرمانی","♛",Purple,Modifier.weight(1f),onOpenTeams)
            }
        }
        item {
            Row(horizontalArrangement=Arrangement.spacedBy(11.dp)) {
                FeatureTile("حساب‌وکتاب","صندوق و تسویه","◈",Orange,Modifier.weight(1f),onOpenFinance)
                FeatureTile("تالار افتخارات","جام‌ها و رکوردها","★",Coral,Modifier.weight(1f),onOpenTournament)
            }
        }
        item {
            Surface(color=Color.White,shape=RoundedCornerShape(22.dp),shadowElevation=3.dp,
                border=BorderStroke(1.dp,Color(0xFFFFD8A1))) {
                Row(Modifier.fillMaxWidth().padding(15.dp),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(46.dp).background(Brush.linearGradient(listOf(Orange,Coral)),RoundedCornerShape(15.dp)),
                        contentAlignment=Alignment.Center) { Text("★",color=Color.White,style=MaterialTheme.typography.headlineMedium) }
                    Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                        Text("هر دست، یک خاطره؛ هر برد، یک افتخار",color=Navy,fontWeight=FontWeight.Black)
                        Text("بازی‌ها، تیم‌ها و حساب‌ها روی همین دستگاه نگهداری می‌شوند.",color=Navy.copy(alpha=.62f),style=MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniCard(symbol:String,ink:Color,modifier:Modifier=Modifier) {
    Surface(modifier.size(width=64.dp,height=91.dp),shape=RoundedCornerShape(14.dp),color=Color(0xFFFFFEFA),
        shadowElevation=11.dp,border=BorderStroke(1.dp,Color(0xFFFFD98A))) {
        Box(contentAlignment=Alignment.Center) { Text(symbol,color=ink,style=MaterialTheme.typography.displayMedium,fontWeight=FontWeight.Black) }
    }
}

@Composable
private fun FeatureTile(title:String,subtitle:String,symbol:String,accent:Color,modifier:Modifier=Modifier,onClick:()->Unit) {
    Card(modifier=modifier.height(140.dp).clickable(onClick=onClick),shape=RoundedCornerShape(22.dp),
        colors=CardDefaults.cardColors(containerColor=Color.White),border=BorderStroke(1.dp,accent.copy(alpha=.38f)),
        elevation=CardDefaults.cardElevation(defaultElevation=5.dp)) {
        Column(Modifier.fillMaxSize().padding(14.dp),verticalArrangement=Arrangement.SpaceBetween) {
            Box(Modifier.size(45.dp).shadow(4.dp,RoundedCornerShape(15.dp))
                .background(Brush.linearGradient(listOf(accent,accent.copy(alpha=.68f))),RoundedCornerShape(15.dp)),
                contentAlignment=Alignment.Center) {
                Text(symbol,color=Color.White,style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Black)
            }
            Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                Text(title,color=Navy,fontWeight=FontWeight.Black,style=MaterialTheme.typography.titleMedium)
                Text(subtitle,color=Navy.copy(alpha=.6f),style=MaterialTheme.typography.labelSmall)
            }
        }
    }
}

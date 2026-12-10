package ir.hokmdooni.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.hokmdooni.core.game.HokmHandType
import kotlinx.coroutines.delay

internal enum class CelebrationKind { NONE, HAND, KOT, HAKEM_KOT, MATCH }

@Composable
internal fun HandTypeSelector(selected: HokmHandType, onSelect: (HokmHandType) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HokmHandType.entries.forEach { type ->
            val active = selected == type
            val scale by animateFloatAsState(if (active) 1.04f else 1f, spring(dampingRatio = .58f), label = "type-scale")
            val colors = when(type) {
                HokmHandType.SINGLE -> listOf(Color(0xFF65D7F8), Color(0xFF2798DB))
                HokmHandType.KOT -> listOf(Color(0xFFFFCF65), Color(0xFFF18B2D))
                HokmHandType.HAKEM_KOT -> listOf(Color(0xFFB69AFF), Color(0xFF7651C8))
            }
            val label = when(type) {
                HokmHandType.SINGLE -> "تک"
                HokmHandType.KOT -> "کُت"
                HokmHandType.HAKEM_KOT -> "حاکم‌کُت"
            }
            val glyph = when(type) {
                HokmHandType.SINGLE -> "★"
                HokmHandType.KOT -> "♜"
                HokmHandType.HAKEM_KOT -> "♛"
            }
            Column(Modifier.weight(1f).height(112.dp).graphicsLayer { scaleX=scale; scaleY=scale }
                .shadow(if(active) 12.dp else 5.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(colors)).clickable { onSelect(type) }.padding(7.dp),
                horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center) {
                Text(glyph, color=Color.White, style=MaterialTheme.typography.headlineMedium, fontWeight=FontWeight.Black)
                Text(label, color=Color.White, fontWeight=FontWeight.Black, style=MaterialTheme.typography.titleSmall, maxLines=1)
                Text("${type.points} امتیاز", color=Color.White, style=MaterialTheme.typography.labelSmall)
                if(active) Text("انتخاب شد", color=Color.White, style=MaterialTheme.typography.labelSmall, fontWeight=FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun WinnerTeamButton(name: String, accent: Color, enabled: Boolean, onClick: () -> Unit) {
    Surface(Modifier.fillMaxWidth().height(58.dp).shadow(8.dp, RoundedCornerShape(18.dp))
        .clip(RoundedCornerShape(18.dp)).clickable(enabled=enabled, onClick=onClick),
        color=Color.Transparent, shape=RoundedCornerShape(18.dp),
        border=BorderStroke(1.dp, Color.White.copy(alpha=.45f))) {
        Row(Modifier.background(Brush.horizontalGradient(listOf(accent, accent.copy(red=(accent.red*.76f).coerceIn(0f,1f)))))
            .padding(horizontal=16.dp), verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.SpaceBetween) {
            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                Text("✦", color=Color.White, style=MaterialTheme.typography.titleLarge)
                Text(name, color=Color.White, fontWeight=FontWeight.Black, style=MaterialTheme.typography.titleMedium, maxLines=1)
            }
            Text("ثبت برد  ›", color=Color.White, fontWeight=FontWeight.Bold)
        }
    }
}

@Composable
internal fun GameCelebrationOverlay(kind: CelebrationKind, teamName: String, onDismiss: () -> Unit) {
    var shown by remember(kind) { mutableStateOf(false) }
    LaunchedEffect(kind) {
        shown = true
        delay(if(kind == CelebrationKind.MATCH) 3400L else if(kind == CelebrationKind.HAND) 1700L else 2600L)
        onDismiss()
    }
    val scale by animateFloatAsState(if(shown) 1f else .55f, tween(600), label="celebration-scale")
    val title = when(kind) {
        CelebrationKind.HAND -> "برد این دست!"
        CelebrationKind.KOT -> "کُت!"
        CelebrationKind.HAKEM_KOT -> "حاکم‌کُت!"
        CelebrationKind.MATCH -> "قهرمان میز!"
        CelebrationKind.NONE -> ""
    }
    val trophyColor = when(kind) {
        CelebrationKind.HAND -> Color(0xFF4FB8EE)
        CelebrationKind.KOT, CelebrationKind.MATCH -> Color(0xFFFFB943)
        CelebrationKind.HAKEM_KOT -> Color(0xFF9A79F3)
        CelebrationKind.NONE -> Color.Transparent
    }
    Dialog(onDismissRequest=onDismiss, properties=DialogProperties(usePlatformDefaultWidth=false)) {
        Box(Modifier.fillMaxSize().background(Color(0xD91B1835)).clickable(onClick=onDismiss), contentAlignment=Alignment.Center) {
            Column(Modifier.fillMaxWidth(.88f).graphicsLayer { scaleX=scale; scaleY=scale }
                .shadow(22.dp, RoundedCornerShape(30.dp)).clip(RoundedCornerShape(30.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFFFF7E8), Color(0xFFFFE6BE)))
                ).padding(22.dp), horizontalAlignment=Alignment.CenterHorizontally,
                verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Canvas(Modifier.fillMaxWidth().height(142.dp)) {
                    val c=androidx.compose.ui.geometry.Offset(size.width/2f,size.height*.58f)
                    val palette=listOf(Color(0xFFFF6B81),Color(0xFFFFAD42),Color(0xFF59C7F5),Color(0xFF9875E8),Color(0xFF66DDAA))
                    for(i in 0 until 34) {
                        val a=i*.61f; val r=30f+(i%7)*13f
                        drawCircle(palette[i%palette.size],3.2f+(i%3),androidx.compose.ui.geometry.Offset(c.x+kotlin.math.cos(a)*r,c.y+kotlin.math.sin(a)*r*.72f))
                    }
                    val cup=Path().apply { moveTo(c.x-26,c.y-36); lineTo(c.x+26,c.y-36); lineTo(c.x+20,c.y+5); quadraticTo(c.x,c.y+25,c.x-20,c.y+5); close() }
                    drawPath(cup,trophyColor)
                    drawLine(Color(0xFF8A5527),androidx.compose.ui.geometry.Offset(c.x-36,c.y-28),androidx.compose.ui.geometry.Offset(c.x-20,c.y+2),6f)
                    drawLine(Color(0xFF8A5527),androidx.compose.ui.geometry.Offset(c.x+36,c.y-28),androidx.compose.ui.geometry.Offset(c.x+20,c.y+2),6f)
                    drawLine(Color(0xFF8A5527),androidx.compose.ui.geometry.Offset(c.x,c.y+20),androidx.compose.ui.geometry.Offset(c.x,c.y+37),7f)
                    drawLine(Color(0xFF8A5527),androidx.compose.ui.geometry.Offset(c.x-20,c.y+39),androidx.compose.ui.geometry.Offset(c.x+20,c.y+39),7f)
                    drawCircle(Color.White.copy(alpha=.4f),38f,c,style=Stroke(2f))
                }
                Text(title, color=Color(0xFF34405C), style=MaterialTheme.typography.headlineMedium, fontWeight=FontWeight.Black)
                Text(teamName, color=Color(0xFF5C6680), style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.Bold)
                Text(when(kind) {
                    CelebrationKind.HAND -> "یک امتیاز ارزشمند برای تیمت!"
                    CelebrationKind.KOT -> "جام کُت به افتخارات تیمت اضافه شد!"
                    CelebrationKind.HAKEM_KOT -> "یک پیروزی افسانه‌ای؛ حاکم‌کُت!"
                    CelebrationKind.MATCH -> "تبریک! این مسابقه را به پایان رساندی."
                    CelebrationKind.NONE -> ""
                }, color=Color(0xFF68718A), style=MaterialTheme.typography.bodyMedium)
                Surface(color=Color.White.copy(alpha=.85f), shape=RoundedCornerShape(16.dp),
                    border=BorderStroke(1.dp,Color(0xFFFFD38A))) {
                    Text("ادامه بازی", Modifier.clickable(onClick=onDismiss).padding(horizontal=22.dp,vertical=10.dp),
                        color=Color(0xFF34405C), fontWeight=FontWeight.Black)
                }
            }
        }
    }
}

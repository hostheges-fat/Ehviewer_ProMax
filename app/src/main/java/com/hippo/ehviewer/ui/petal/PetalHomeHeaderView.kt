package com.hippo.ehviewer.ui.petal

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class PetalHomeHeaderView @JvmOverloads constructor(c:Context,a:AttributeSet?=null):FrameLayout(c,a) {
    private val title=mutableStateOf(c.getString(com.hippo.ehviewer.R.string.app_name))
    private val subtitle=mutableStateOf("")
    private val dark=mutableStateOf(false)
    private val accent=mutableIntStateOf(PetalPalette.Highlight.toArgb())
    private val sweepKey=mutableIntStateOf(0)
    private val composeView=ComposeView(c)

    init {
        composeView.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        addView(composeView, FrameLayout.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.MATCH_PARENT
        ))
        composeView.setContent {
            PetalTheme(dark.value) {
                Hero(title.value,subtitle.value,Color(accent.intValue),sweepKey.intValue)
            }
        }
    }
    fun updateHeader(t:String,sub:String?,isDark:Boolean,resetAccent:Boolean) {
        if(title.value.isNotEmpty()&&title.value!=t) sweepKey.intValue++
        title.value=t;subtitle.value=sub.orEmpty();dark.value=isDark
        if(resetAccent) accent.intValue=PetalPalette.Highlight.toArgb()
    }
    fun setAccentColor(c:Int){accent.intValue=c}
}
private val heroShape=GenericShape { s,_->moveTo(0f,0f);lineTo(s.width,0f);lineTo(s.width,s.height*.88f);lineTo(0f,s.height);close() }
@Composable private fun Hero(title:String,subtitle:String,accent:Color,sweepKey:Int) {
    val infinite=rememberInfiniteTransition(label="hero")
    val drift by infinite.animateFloat(0f,1f,infiniteRepeatable(tween(9000,easing=FastOutSlowInEasing),RepeatMode.Reverse),label="drift")
    val scale by infinite.animateFloat(1.05f,1.22f,infiniteRepeatable(tween(9000,easing=FastOutSlowInEasing),RepeatMode.Reverse),label="scale")
    val halo by animateColorAsState(accent,tween(420,easing=PetalEase),label="halo")
    val sweep=remember{Animatable(1f)}
    LaunchedEffect(sweepKey){if(sweepKey!=0){sweep.snapTo(0f);sweep.animateTo(1f,tween(650,easing=PetalEase))}}
    var shown by remember{mutableStateOf(false)}
    LaunchedEffect(title){shown=false;withFrameNanos{};shown=true}
    val alpha by animateFloatAsState(if(shown)1f else 0f,tween(450,easing=PetalSpring),label="title")
    val subAlpha by animateFloatAsState(if(shown&&subtitle.isNotEmpty())1f else 0f,tween(450,80,easing=PetalEase),label="subtitle")
    Box(Modifier.fillMaxWidth().height(270.dp).clip(heroShape)) {
        Canvas(Modifier.fillMaxSize()) {
            withTransform({
                scale(scale, scale, pivot = Offset.Zero)
                translate(left = -size.width * .04f * drift, top = size.height * .03f * drift)
            }) {
            drawRect(Brush.linearGradient(listOf(PetalPalette.Deep,PetalPalette.Primary,PetalPalette.Highlight),Offset(0f,size.height*.12f),Offset(size.width,size.height*.88f)))
            val center=Offset(size.width*.72f,size.height*.32f);val radius=size.width*.2f
            drawCircle(Brush.radialGradient(listOf(halo.copy(alpha=.82f),halo.copy(alpha=0f)),center,radius),radius,center)
            drawLine(Color.White.copy(alpha=.3f),Offset(size.width*.52f,size.height*.74f),Offset(size.width*.96f,size.height*.28f),size.width*.065f,cap=StrokeCap.Butt)
            drawLine(Color.White.copy(alpha=.13f),Offset(size.width*.48f,size.height*.76f),Offset(size.width*.92f,size.height*.30f),size.width*.095f,cap=StrokeCap.Butt)
            if(sweepKey!=0&&sweep.value<1f){
                val a=(1f-kotlin.math.abs(sweep.value-.45f)*2.2f).coerceIn(0f,1f);val x=-size.width*.45f+sweep.value*size.width*1.9f
                rotate(-18f,pivot=Offset(x,size.height*.5f)){
                    drawRect(Brush.linearGradient(listOf(Color.Transparent,PetalPalette.Highlight.copy(alpha=.28f*a),Color.White.copy(alpha=.84f*a),halo.copy(alpha=.22f*a),Color.Transparent),Offset(x-size.width*.22f,0f),Offset(x+size.width*.22f,size.height)),
                        Offset(x-size.width*.22f,0f),Size(size.width*.44f,size.height))
                }
            }
            }
        }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colorStops=arrayOf(0f to Color.Transparent,.35f to Color(0x182A1020),1f to Color(0xCC2A1020)))))
        Column(Modifier.align(Alignment.BottomStart).padding(start=20.dp,end=20.dp,bottom=40.dp)){
            Text(title,color=Color.White,fontSize=44.sp,lineHeight=48.sp,fontWeight=FontWeight.Black,
                modifier=Modifier.graphicsLayer{this.alpha=alpha;translationY=(1f-alpha)*28.dp.toPx()})
            if(subtitle.isNotEmpty()) Text(subtitle,color=Color.White.copy(alpha=.94f),fontSize=14.sp,fontWeight=FontWeight.Medium,
                modifier=Modifier.graphicsLayer{this.alpha=subAlpha;translationY=(1f-subAlpha)*10.dp.toPx()})
        }
    }
}

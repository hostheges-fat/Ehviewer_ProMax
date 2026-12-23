package com.hippo.ehviewer.ui.petal

import android.graphics.drawable.Drawable
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.hippo.ehviewer.R

@Stable
class PetalDrawerState {
    var selectedItem by mutableIntStateOf(0)
        private set
    var drawerOpen by mutableStateOf(false)
        private set
    var displayName by mutableStateOf("")
        private set
    var avatarDrawable by mutableStateOf<Drawable?>(null)
        private set
    var backgroundDrawable by mutableStateOf<Drawable?>(null)
        private set
    var darkTheme by mutableStateOf(false)
        private set
    var blackTheme by mutableStateOf(false)
        private set
    fun updateSelectedItem(@IdRes id: Int) { selectedItem=id }
    fun updateDrawerOpen(open: Boolean) { drawerOpen=open }
    fun updateProfile(name:String, avatar:Drawable?, background:Drawable?, dark:Boolean, black:Boolean) {
        displayName=name; avatarDrawable=avatar; backgroundDrawable=background; darkTheme=dark; blackTheme=black
    }
}
interface PetalDrawerActions {
    fun onSelect(itemId:Int)
    fun onAvatarClick()
    fun onBackgroundClick()
}
class PetalDrawerHost(view:ComposeView,state:PetalDrawerState,actions:PetalDrawerActions) {
    init {
        view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        view.setContent { PetalTheme(state.darkTheme, state.blackTheme) { DrawerContent(state,actions) } }
    }
}
private data class Destination(@IdRes val id:Int,@StringRes val title:Int,@DrawableRes val icon:Int)
private val destinations=listOf(
    Destination(R.id.nav_homepage,R.string.homepage,R.drawable.v_homepage_black_x24),
    Destination(R.id.nav_subscription,R.string.subscription,R.drawable.v_eh_subscription_black_x24),
    Destination(R.id.nav_whats_hot,R.string.whats_hot,R.drawable.v_fire_black_x24),
    Destination(R.id.nav_top_lists,R.string.top_lists,R.drawable.v_top_lists_x24),
    Destination(R.id.nav_favourite,R.string.favourite,R.drawable.v_heart_black_x24),
    Destination(R.id.nav_history,R.string.history,R.drawable.v_history_black_x24),
    Destination(R.id.nav_downloads,R.string.downloads,R.drawable.v_download_black_x24),
    Destination(R.id.nav_settings,R.string.settings,R.drawable.v_settings_black_x24)
)
@Composable private fun DrawerContent(state:PetalDrawerState,actions:PetalDrawerActions) {
    Column(Modifier.fillMaxSize().clip(RoundedCornerShape(topEnd=28.dp,bottomEnd=28.dp)).background(MaterialTheme.colorScheme.background)) {
        DrawerHeader(state,actions)
        val index=destinations.indexOfFirst { it.id==state.selectedItem }
        // Match the reference: a 400ms overshooting pop glide for the selected category.
        val offset by animateDpAsState((index.coerceAtLeast(0) * 48).dp, tween(400, easing = PetalSpring), label = "selected")
        val drawerScroll = rememberScrollState()
        val density = LocalDensity.current
        val scrolled by remember(density, drawerScroll) {
            derivedStateOf { with(density) { drawerScroll.value.toDp() } }
        }
        Box(Modifier.fillMaxWidth().weight(1f)) {
            if(index>=0) Box(Modifier.fillMaxWidth().padding(horizontal=10.dp).offset(y=offset - scrolled + 10.dp).height(48.dp)
                .background(Brush.linearGradient(listOf(PetalPalette.Deep,PetalPalette.Primary,PetalPalette.Highlight)),RoundedCornerShape(16.dp)))
            Column(Modifier.fillMaxSize().verticalScroll(drawerScroll).padding(10.dp).padding(bottom = 180.dp)) {
                destinations.forEachIndexed { i,d ->
                    val selected=d.id==state.selectedItem
                    val enter by animateFloatAsState(if(state.drawerOpen) 1f else 0f,tween(400,delayMillis=i*35,easing=PetalEase),label="item-$i")
                    Row(Modifier.fillMaxWidth().height(48.dp).graphicsLayer { alpha=enter;translationX=-24.dp.toPx()*(1f-enter) }
                        .clip(RoundedCornerShape(14.dp)).clickable(enabled=state.drawerOpen){actions.onSelect(d.id)}
                        .padding(horizontal=20.dp),verticalAlignment=Alignment.CenterVertically) {
                        val tint=if(selected) Color.White else MaterialTheme.colorScheme.onSurface
                        Image(painterResource(d.icon),null,Modifier.size(24.dp),colorFilter=ColorFilter.tint(tint))
                        Spacer(Modifier.width(18.dp))
                        Text(stringResource(d.title),color=tint,fontSize=16.sp,fontWeight=if(selected) FontWeight.Bold else FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
@Composable private fun DrawerHeader(state:PetalDrawerState,actions:PetalDrawerActions) {
    Box(Modifier.fillMaxWidth().height(176.dp).background(Brush.linearGradient(listOf(PetalPalette.Deep,PetalPalette.Primary,PetalPalette.Highlight)))) {
        state.backgroundDrawable?.let { drawable ->
            AndroidView(factory={ImageView(it).apply{scaleType=ImageView.ScaleType.CENTER_CROP}},update={it.setImageDrawable(drawable);it.alpha=.3f},modifier=Modifier.fillMaxSize())
        }
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x227D3B5C),Color(0xCC7D3B5C))))
            .clickable(onClick=actions::onBackgroundClick).padding(20.dp),verticalArrangement=Arrangement.SpaceBetween) {
            Text("Ehviewer Pro Max",color=Color.White,fontSize=17.sp,fontWeight=FontWeight.ExtraBold)
            Row(verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(60.dp).clip(CircleShape).background(Color(0xFFFFD5DF)).border(3.dp,Color.White,CircleShape)
                    .clickable(onClick=actions::onAvatarClick)) {
                    val avatar=state.avatarDrawable
                    if(avatar!=null) AndroidView(factory={ImageView(it).apply{scaleType=ImageView.ScaleType.CENTER_CROP}},update={it.setImageDrawable(avatar)},modifier=Modifier.fillMaxSize())
                    else Image(painterResource(R.drawable.default_avatar),null,Modifier.fillMaxSize())
                }
                Spacer(Modifier.width(12.dp))
                Text(state.displayName,color=Color.White,fontSize=15.sp,fontWeight=FontWeight.Bold,maxLines=1)
            }
        }
    }
}

package com.hippo.ehviewer.ui.petal
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Handler
import android.util.LruCache
import java.util.concurrent.Executor

object PetalCoverAccentExtractor {
    private val cache=LruCache<String,Int>(192)
    private val pending=HashSet<String>()
    fun interface AccentListener { fun onAccentReady(key:String,color:Int) }
    @JvmStatic fun request(key:String,bitmap:Bitmap,executor:Executor,main:Handler,listener:AccentListener) {
        val hit=synchronized(cache){cache.get(key)}
        if(hit!=null){main.post{listener.onAccentReady(key,hit)};return}
        if(!synchronized(pending){pending.add(key)})return
        try {
            executor.execute {
                val color=try {
                    val sample=if(android.os.Build.VERSION.SDK_INT>=26&&bitmap.config==Bitmap.Config.HARDWARE) bitmap.copy(Bitmap.Config.ARGB_8888,false) else bitmap
                    if(sample==null||sample.isRecycled)null else extract(sample).also{if(sample!==bitmap&&!sample.isRecycled)sample.recycle()}
                }catch(_:RuntimeException){null}catch(_:OutOfMemoryError){null}
                synchronized(pending){pending.remove(key)}
                if(color!=null){synchronized(cache){cache.put(key,color)};main.post{listener.onAccentReady(key,color)}}
            }
        }catch(_:RuntimeException){synchronized(pending){pending.remove(key)}}
    }
    private data class Bucket(var w:Float=0f,var r:Float=0f,var g:Float=0f,var b:Float=0f)
    private fun extract(bm:Bitmap):Int? {
        if(bm.isRecycled||bm.width<=0||bm.height<=0)return null
        val bins=Array(24){Bucket()};val hsv=FloatArray(3);val nx=minOf(40,bm.width);val ny=minOf(40,bm.height)
        for(y in 0 until ny)for(x in 0 until nx){
            val px=((x+.5f)*bm.width/nx).toInt().coerceIn(0,bm.width-1);val py=((y+.5f)*bm.height/ny).toInt().coerceIn(0,bm.height-1)
            val c=bm.getPixel(px,py);if(Color.alpha(c)<190)continue
            Color.colorToHSV(c,hsv);if(hsv[1]<.28f||hsv[2]<.22f||hsv[2]>.95f)continue
            val bin=bins[(hsv[0]/15f).toInt().coerceIn(0,23)];val w=.45f+hsv[1]*1.5f+(1f-kotlin.math.abs(hsv[2]-.62f))*.3f
            bin.w+=w;bin.r+=Color.red(c)*w;bin.g+=Color.green(c)*w;bin.b+=Color.blue(c)*w
        }
        val best=bins.maxByOrNull{it.w}?:return null;if(best.w<=0f)return null
        return Color.rgb((best.r/best.w).toInt().coerceIn(0,255),(best.g/best.w).toInt().coerceIn(0,255),(best.b/best.w).toInt().coerceIn(0,255))
    }
}

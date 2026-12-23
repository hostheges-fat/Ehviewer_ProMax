package com.hippo.ehviewer.ui.petal
import android.graphics.Outline
import android.graphics.Path
import android.graphics.RectF
import android.os.Build
import android.view.View
import android.view.ViewOutlineProvider
object PetalClipper {
    @JvmStatic fun apply(view:View,tl:Float,tr:Float,br:Float,bl:Float) {
        if(Build.VERSION.SDK_INT<Build.VERSION_CODES.R)return
        val d=view.resources.displayMetrics.density
        val radii=floatArrayOf(tl*d,tl*d,tr*d,tr*d,br*d,br*d,bl*d,bl*d)
        view.outlineProvider=object:ViewOutlineProvider(){
            override fun getOutline(target:View,outline:Outline){
                if(target.width<=0||target.height<=0){outline.setEmpty();return}
                outline.setPath(Path().apply{addRoundRect(RectF(0f,0f,target.width.toFloat(),target.height.toFloat()),radii,Path.Direction.CW)})
            }
        }
        view.clipToOutline=true;view.invalidateOutline()
    }
}

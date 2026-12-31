package com.pickx.client
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.*
import android.view.*
import android.widget.TextView

class OverlayService:Service(){
lateinit var wm:WindowManager
val views=mutableListOf<View>()
var clicks=mutableListOf<Long>()
override fun onBind(i:Intent?)=null
fun params(w:Int,h:Int,g:Int):WindowManager.LayoutParams{
return WindowManager.LayoutParams(w,h,
WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
PixelFormat.TRANSLUCENT).apply{gravity=g}
}
fun add(v:View,p:WindowManager.LayoutParams){wm.addView(v,p);views.add(v)}
override fun onCreate(){
super.onCreate()
wm=getSystemService(WINDOW_SERVICE) as WindowManager
val prefs=getSharedPreferences("pickx",MODE_PRIVATE)
val cps=TextView(this).apply{
text="0 CPS";textSize=15f;setTextColor(Color.WHITE)
setPadding(35,18,35,18)
background=GradientDrawable().apply{
setColor(Color.parseColor("#CC15151F"));cornerRadius=35f
setStroke(2,Color.parseColor("#A855F7"))
}
}
if(prefs.getBoolean("mod0",true))
add(cps,params(-2,-2,Gravity.TOP or Gravity.START).apply{x=30;y=60})
if(prefs.getBoolean("mod1",true)){
val cross=TextView(this).apply{
text="+";textSize=26f;setTextColor(Color.parseColor("#C084FC"))
}
add(cross,params(-2,-2,Gravity.CENTER))
}
val btn=TextView(this).apply{
text="X";textSize=22f;gravity=Gravity.CENTER
setTextColor(Color.WHITE)
typeface=android.graphics.Typeface.DEFAULT_BOLD
background=GradientDrawable(
GradientDrawable.Orientation.LEFT_RIGHT,
intArrayOf(Color.parseColor("#7C3AED"),Color.parseColor("#D946EF"))
).apply{cornerRadius=60f}
}
val bp=params(130,130,Gravity.TOP or Gravity.END).apply{x=30;y=200}
var dx=0f;var dy=0f;var moved=false
btn.setOnTouchListener{v,e->
when(e.action){
MotionEvent.ACTION_DOWN->{dx=e.rawX;dy=e.rawY;moved=false;true}
MotionEvent.ACTION_MOVE->{
if(kotlin.math.abs(e.rawX-dx)>15||kotlin.math.abs(e.rawY-dy)>15)moved=true
bp.x=(resources.displayMetrics.widthPixels-e.rawX-65).toInt()
bp.y=(e.rawY-65).toInt()
wm.updateViewLayout(v,bp);true
}
MotionEvent.ACTION_UP->{
if(!moved){
val now=System.currentTimeMillis()
clicks.add(now)
clicks.removeAll{now-it>1000}
cps.text="${clicks.size} CPS"
}
true
}
else->false
}
}
add(btn,bp)
}
override fun onDestroy(){
views.forEach{try{wm.removeView(it)}catch(e:Exception){}}
super.onDestroy()
}
}

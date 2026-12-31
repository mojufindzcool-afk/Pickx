package com.pickx.client
import android.app.Service
import android.content.*
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.*
import android.view.*
import android.widget.*

class OverlayService:Service(){
lateinit var wm:WindowManager
val views=mutableListOf<View>()
val handler=Handler(Looper.getMainLooper())
var frames=0;var fps=0;var last=System.currentTimeMillis()
override fun onBind(i:Intent?)=null
fun params(w:Int,h:Int,g:Int)=WindowManager.LayoutParams(w,h,
WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
PixelFormat.TRANSLUCENT).apply{gravity=g}
fun add(v:View,p:WindowManager.LayoutParams){wm.addView(v,p);views.add(v)}
fun bg(c:String,r:Float)=GradientDrawable().apply{
setColor(Color.parseColor(c));cornerRadius=r
setStroke(2,Color.parseColor("#A855F7"))}
override fun onCreate(){
super.onCreate()
wm=getSystemService(WINDOW_SERVICE) as WindowManager
val prefs=getSharedPreferences("pickx",MODE_PRIVATE)
fun hud(text:String,key:String,g:Int,x:Int,y:Int):TextView{
val t=TextView(this).apply{
this.text=text;textSize=15f;setTextColor(Color.WHITE)
setPadding(35,18,35,18);background=bg("#CC15151F",35f)
visibility=if(prefs.getBoolean(key,true))View.VISIBLE else View.GONE}
add(t,params(-2,-2,g).apply{this.x=x;this.y=y});return t}
val watermark=hud("PICKX","wm",Gravity.TOP or Gravity.START,30,60)
val cps=hud("0 CPS","cps",Gravity.TOP or Gravity.START,30,190)
val fpsT=hud("60 FPS","fps",Gravity.TOP or Gravity.START,30,320)
val clock=hud("--:--","clock",Gravity.TOP or Gravity.END,30,60)
val battery=hud("100%","bat",Gravity.TOP or Gravity.END,30,190)
val coords=hud("XYZ: 0 / 64 / 0","xyz",Gravity.BOTTOM or Gravity.START,30,60)
val armor=hud("ARMOR ████","armor",Gravity.BOTTOM or Gravity.CENTER,0,180)
val keys=hud("  W\nA S D","keys",Gravity.BOTTOM or Gravity.END,30,60)
val combo=hud("0 COMBO","combo",Gravity.CENTER,0,-250)
val cross=TextView(this).apply{
text="+";textSize=28f;setTextColor(Color.parseColor("#C084FC"))
visibility=if(prefs.getBoolean("cross",true))View.VISIBLE else View.GONE}
add(cross,params(-2,-2,Gravity.CENTER))
val frame=object:Choreographer.FrameCallback{
override fun doFrame(t:Long){frames++
val now=System.currentTimeMillis()
if(now-last>=1000){fps=frames;frames=0;last=now}
Choreographer.getInstance().postFrameCallback(this)}}
Choreographer.getInstance().postFrameCallback(frame)
handler.post(object:Runnable{override fun run(){
fpsT.text="$fps FPS"
clock.text=java.text.SimpleDateFormat("HH:mm").format(java.util.Date())
val b=registerReceiver(null,IntentFilter(Intent.ACTION_BATTERY_CHANGED))
val lvl=b?.getIntExtra(BatteryManager.EXTRA_LEVEL,0)?:0
battery.text="BAT $lvl%"
handler.postDelayed(this

package com.pickx.client
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity:Activity(){
override fun onCreate(b:Bundle?){
super.onCreate(b)
val root=LinearLayout(this).apply{
orientation=LinearLayout.VERTICAL
setPadding(60,80,60,60)
setBackgroundColor(Color.parseColor("#08080F"))
}
val title=TextView(this).apply{
text="PICKX";textSize=48f
setTextColor(Color.parseColor("#C084FC"))
typeface=android.graphics.Typeface.DEFAULT_BOLD
}
val sub=TextView(this).apply{
text="LEGIT CLIENT";textSize=12f
setTextColor(Color.parseColor("#A1A1AA"))
}
val launch=Button(this).apply{
text="▶  LAUNCH MINECRAFT";textSize=16f
setTextColor(Color.WHITE)
background=GradientDrawable(
GradientDrawable.Orientation.LEFT_RIGHT,
intArrayOf(Color.parseColor("#7C3AED"),Color.parseColor("#D946EF"))
).apply{cornerRadius=50f}
setOnClickListener{
if(!Settings.canDrawOverlays(this@MainActivity)){
startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")))
Toast.makeText(this@MainActivity,"Allow overlay, then tap Launch again",Toast.LENGTH_LONG).show()
}else{
startService(Intent(this@MainActivity,OverlayService::class.java))
packageManager.getLaunchIntentForPackage("com.mojang.minecraftpe")?.let{startActivity(it)}
}
}
}
root.addView(title);root.addView(sub)
root.addView(launch,LinearLayout.LayoutParams(-1,160).apply{topMargin=70;bottomMargin=50})
val mods=listOf("CPS HUD","Crosshair","Touchstrokes","FPS HUD","Zoom Button")
val prefs=getSharedPreferences("pickx",MODE_PRIVATE)
for((i,m)in mods.withIndex()){
val row=LinearLayout(this).apply{
orientation=LinearLayout.HORIZONTAL
gravity=Gravity.CENTER_VERTICAL
setPadding(50,35,50,35)
background=GradientDrawable().apply{
setColor(Color.parseColor("#15151F"));cornerRadius=45f
setStroke(2,Color.parseColor("#2A2A3A"))
}
}
val label=TextView(this).apply{
text=m;textSize=16f;setTextColor(Color.WHITE)
layoutParams=LinearLayout.LayoutParams(0,-2,1f)
}
val sw=Switch(this).apply{
isChecked=prefs.getBoolean("mod$i",i<2)
setOnCheckedChangeListener{_,v->prefs.edit().putBoolean("mod$i",v).apply()}
}
row.addView(label);row.addView(sw)
root.addView(row,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=28})
}
setContentView(ScrollView(this).apply{addView(root)})
}
}

package com.orkun.notes.widget
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.orkun.notes.MainActivity
import com.orkun.notes.R
import org.json.JSONArray

class NotesWidgetProvider: AppWidgetProvider() {
 override fun onUpdate(c:Context,m:AppWidgetManager,ids:IntArray){ ids.forEach{updateAppWidget(c,m,it)} }
 companion object {
  fun updateAppWidget(c:Context,m:AppWidgetManager,id:Int){
   val raw=c.getSharedPreferences("orkun_widget",0).getString("notes_json","[]") ?: "[]"
   val v=RemoteViews(c.packageName,R.layout.orkun_notes_widget)
   val out=StringBuilder()
   try { val a=JSONArray(raw); for(i in 0 until minOf(a.length(),4)){val n=a.optJSONObject(i)?:continue;out.append("• ").append(n.optString("title","Başlıksız")).append("\\n").append(n.optString("body").take(70)).append("\\n\\n")} } catch(_:Exception){}
   v.setTextViewText(R.id.widget_notes,if(out.isEmpty()) "Henüz not yok. Dokun ve not ekle." else out.toString().trim())
   val pi=PendingIntent.getActivity(c,0,Intent(c,MainActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
   v.setOnClickPendingIntent(R.id.widget_root,pi);m.updateAppWidget(id,v)
  }
 }
}

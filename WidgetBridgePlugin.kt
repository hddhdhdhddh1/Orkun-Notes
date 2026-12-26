package com.orkun.notes
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import com.getcapacitor.*
import com.getcapacitor.annotation.CapacitorPlugin
import com.orkun.notes.widget.NotesWidgetProvider

@CapacitorPlugin(name = "WidgetBridge")
class WidgetBridgePlugin : Plugin() {
 @PluginMethod fun updateNotes(call: PluginCall) {
  val prefs=context.getSharedPreferences("orkun_widget", Context.MODE_PRIVATE)
  prefs.edit().putString("notes_json", call.getString("notes") ?: "[]").apply()
  val mgr=AppWidgetManager.getInstance(context)
  mgr.getAppWidgetIds(ComponentName(context, NotesWidgetProvider::class.java))
   .forEach { NotesWidgetProvider.updateAppWidget(context,mgr,it) }
  call.resolve()
 }
}

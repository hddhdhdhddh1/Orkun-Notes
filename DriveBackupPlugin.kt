package com.orkun.notes
import android.app.Activity
import android.net.Uri
import com.getcapacitor.*
import com.getcapacitor.annotation.CapacitorPlugin
import net.openid.appauth.*
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

@CapacitorPlugin(name="DriveBackup")
class DriveBackupPlugin: Plugin() {
 private val prefs get()=context.getSharedPreferences("drive_auth",0)
 private val http=OkHttpClient.Builder().callTimeout(120,TimeUnit.SECONDS).build()
 private fun config()=AuthorizationServiceConfiguration(Uri.parse("https://accounts.google.com/o/oauth2/v2/auth"),Uri.parse("https://oauth2.googleapis.com/token"))
 private fun token()=prefs.getString("access",null)
 @PluginMethod fun authorize(call:PluginCall){
  val cid=context.getString(R.string.google_oauth_client_id)
  if(cid.isBlank()||cid.startsWith("PASTE_")){call.reject("GOOGLE_OAUTH_CLIENT_ID GitHub secret ayarlanmamış.");return}
  val req=AuthorizationRequest.Builder(config(),cid,ResponseTypeValues.CODE,Uri.parse("com.orkun.notes:/oauth2redirect"))
   .setScope("https://www.googleapis.com/auth/drive.appdata").setPrompt("consent").build()
  val svc=AuthorizationService(context)
  startActivityForResult(call,svc.getAuthorizationRequestIntent(req),"driveAuth")
 }
 @ActivityCallback private fun driveAuth(call:PluginCall,result:ActivityResult){
  if(result.resultCode!=Activity.RESULT_OK||result.data==null){call.reject("Google bağlantısı iptal edildi.");return}
  val response=AuthorizationResponse.fromIntent(result.data!!)
  if(response==null){call.reject(AuthorizationException.fromIntent(result.data!!)?.errorDescription ?: "OAuth başarısız");return}
  val svc=AuthorizationService(context)
  svc.performTokenRequest(response.createTokenExchangeRequest()){tr,err->
   if(tr==null)call.reject(err?.errorDescription ?: "Token alınamadı")
   else {prefs.edit().putString("access",tr.accessToken).putString("refresh",tr.refreshToken ?: response.refreshToken).apply();call.resolve(JSObject().put("connected",true))}
   svc.dispose()
  }
 }
 @PluginMethod fun backup(call:PluginCall){
  val t=token();val json=call.getString("json")
  if(t.isNullOrBlank()){call.reject("Önce Google Drive'a bağlanın.");return}
  if(json.isNullOrBlank()){call.reject("Yedek verisi boş.");return}
  Thread { try {
   val boundary="orkun${System.currentTimeMillis()}"
   val metadata=JSONObject().put("name","orkun-notes-backup-${System.currentTimeMillis()}.json").put("parents",org.json.JSONArray().put("appDataFolder"))
   val body=("--$boundary\\r\\nContent-Type: application/json; charset=UTF-8\\r\\n\\r\\n"+metadata+"\\r\\n--$boundary\\r\\nContent-Type: application/json\\r\\n\\r\\n"+json+"\\r\\n--$boundary--").toRequestBody("multipart/related; boundary=$boundary".toMediaType())
   val req=Request.Builder().url("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart").header("Authorization","Bearer $t").post(body).build()
   http.newCall(req).execute().use{if(!it.isSuccessful)throw IOException("Drive yükleme HTTP ${it.code}")}
   call.resolve(JSObject().put("success",true))
  }catch(e:Exception){call.reject(e.message ?: "Drive yedekleme başarısız")} }.start()
 }
 @PluginMethod fun restore(call:PluginCall){
  val t=token();if(t.isNullOrBlank()){call.reject("Önce Google Drive'a bağlanın.");return}
  Thread { try{
   val list=Request.Builder().url("https://www.googleapis.com/drive/v3/files?spaces=appDataFolder&fields=files(id,modifiedTime)&orderBy=modifiedTime%20desc&pageSize=1").header("Authorization","Bearer $t").build()
   val id=http.newCall(list).execute().use{r->if(!r.isSuccessful)throw IOException("Drive listeleme HTTP ${r.code}");val a=JSONObject(r.body!!.string()).optJSONArray("files")?:throw IOException("Yedek bulunamadı");if(a.length()==0)throw IOException("Yedek bulunamadı");a.getJSONObject(0).getString("id")}
   val get=Request.Builder().url("https://www.googleapis.com/drive/v3/files/$id?alt=media").header("Authorization","Bearer $t").build()
   val json=http.newCall(get).execute().use{r->if(!r.isSuccessful)throw IOException("Drive indirme HTTP ${r.code}");r.body!!.string()}
   call.resolve(JSObject().put("json",json))
  }catch(e:Exception){call.reject(e.message ?: "Drive geri yükleme başarısız")} }.start()
 }
}

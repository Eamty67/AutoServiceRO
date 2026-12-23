package ro.autoservice;
import android.app.*;import android.content.*;import android.os.*;import android.speech.tts.TextToSpeech;import android.speech.tts.UtteranceProgressListener;import java.util.*;
public class SpeechService extends Service implements TextToSpeech.OnInitListener{
 TextToSpeech tts;String message="";
 public int onStartCommand(Intent i,int flags,int id){message=i==null?"":i.getStringExtra("text");if(Build.VERSION.SDK_INT>=26){Notification n=new Notification.Builder(this,"autoservice_alerts").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("AutoServiceRO").setContentText("Avertizare vocală").build();startForeground(7399,n);}tts=new TextToSpeech(this,this);return START_NOT_STICKY;}
 public void onInit(int status){if(status==TextToSpeech.SUCCESS){int lang=tts.setLanguage(new Locale("ro","RO"));if(lang==TextToSpeech.LANG_MISSING_DATA||lang==TextToSpeech.LANG_NOT_SUPPORTED){stopSelf();return;}tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){public void onStart(String s){}public void onDone(String s){stopSelf();}public void onError(String s){stopSelf();}});if(message!=null&&!message.isEmpty())tts.speak(message,TextToSpeech.QUEUE_FLUSH,null,"autoservice-alert");else stopSelf();}else stopSelf();}
 public void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}stopForeground(true);super.onDestroy();}
 public android.os.IBinder onBind(Intent i){return null;}
}
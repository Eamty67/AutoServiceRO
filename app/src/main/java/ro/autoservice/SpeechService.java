package ro.autoservice;
import android.app.*;import android.content.*;import android.os.*;import android.speech.tts.TextToSpeech;import java.util.*;
public class SpeechService extends Service implements TextToSpeech.OnInitListener{
 TextToSpeech tts;String message="";public int onStartCommand(Intent i,int flags,int id){message=i==null?"":i.getStringExtra("text");if(Build.VERSION.SDK_INT>=26){Notification n=new Notification.Builder(this,"autoservice_alerts").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("AutoServiceRO").setContentText("Avertizare vocală").build();startForeground(7399,n);}tts=new TextToSpeech(this,this);return START_NOT_STICKY;}
 public void onInit(int status){if(status==TextToSpeech.SUCCESS){tts.setLanguage(new Locale("ro","RO"));if(message!=null&&!message.isEmpty())tts.speak(message,TextToSpeech.QUEUE_FLUSH,null,"autoservice-alert");tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener(){public void onStart(String s){}public void onDone(String s){stopSelf();}public void onError(String s){stopSelf();}});if(Build.VERSION.SDK_INT>=21)tts.speak(message,TextToSpeech.QUEUE_FLUSH,null,"autoservice-alert");}else stopSelf();}
 public void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}stopForeground(true);super.onDestroy();}
 public android.os.IBinder onBind(Intent i){return null;}
}
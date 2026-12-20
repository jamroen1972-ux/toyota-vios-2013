package com.vioscare.gecko;
import android.app.*;
import android.content.*;
import android.os.*;
public class BackgroundService extends Service {
 static volatile boolean enabled=false;
 static final String STOP="com.vioscare.gecko.background.STOP";
 static final String CHANNEL="vios_background";
 @Override public int onStartCommand(Intent intent,int flags,int id){
  if(intent!=null && STOP.equals(intent.getAction())){enabled=false;sendBroadcast(new Intent(STOP).setPackage(getPackageName()));stopSelf();return START_NOT_STICKY;}
  NotificationManager nm=getSystemService(NotificationManager.class);
  if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel(CHANNEL,"ViosCare Background",NotificationManager.IMPORTANCE_LOW));
  PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,BackgroundService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,CHANNEL):new Notification.Builder(this);
  Notification n=b.setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("ViosCare Background").setContentText("โหมดทดลองทำงานเบื้องหลัง • แตะหยุดเพื่อปิดแอป").setContentIntent(open).setOngoing(true).addAction(android.R.drawable.ic_menu_close_clear_cancel,"หยุด",stop).build();
  startForeground(104,n);enabled=true;return START_NOT_STICKY;
 }
 @Override public void onDestroy(){enabled=false;super.onDestroy();}
 @Override public void onTaskRemoved(Intent root){stopSelf();super.onTaskRemoved(root);}
 @Override public IBinder onBind(Intent i){return null;}
}

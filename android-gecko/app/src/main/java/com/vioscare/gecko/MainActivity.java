package com.vioscare.gecko;
import android.app.Activity;
import android.content.*;
import android.os.Build;
import android.widget.*;
import android.view.Gravity;
import android.os.Bundle;
import android.view.View;
import android.content.pm.PackageManager;
import org.mozilla.geckoview.*;
public class MainActivity extends Activity {
 private static GeckoRuntime runtime;
 private GeckoSession session;
 private boolean backgroundRequested=false;
 private final BroadcastReceiver stopReceiver=new BroadcastReceiver(){@Override public void onReceive(Context c,Intent i){backgroundRequested=false;finish();}};
 private GeckoSession.PermissionDelegate.Callback pending;
 private static final String HOME="https://vioscare.jamroen1972.workers.dev/";
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  GeckoView view=new GeckoView(this);
  FrameLayout root=new FrameLayout(this);
  root.addView(view,new FrameLayout.LayoutParams(-1,-1));
  Button bg=new Button(this);bg.setText("BG");bg.setContentDescription("เปิดหรือปิดโหมดเบื้องหลัง");
  FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.RIGHT);root.addView(bg,bp);
  setContentView(root);
  registerReceiver(stopReceiver,new IntentFilter(BackgroundService.STOP));
  bg.setOnClickListener(v->{if(backgroundRequested){backgroundRequested=false;stopService(new Intent(this,BackgroundService.class));bg.setText("BG");return;}
   new android.app.AlertDialog.Builder(this).setTitle("โหมดเบื้องหลังทดลอง").setMessage("อนุญาตให้ Live และเสียงที่เปิดอยู่ทำงานเมื่อสลับแอป โดยมีการแจ้งเตือน หยุดได้จากปุ่ม BG หรือการแจ้งเตือน").setNegativeButton("ยกเลิก",null).setPositiveButton("เปิด",(d,w)->{try{Intent i=new Intent(this,BackgroundService.class);if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);backgroundRequested=true;bg.setText("BG ON");}catch(Exception e){Toast.makeText(this,"เปิดโหมดเบื้องหลังไม่ได้",Toast.LENGTH_LONG).show();}}).show();});
  if(runtime==null) runtime=GeckoRuntime.create(getApplicationContext());
  session=new GeckoSession();
  session.setPermissionDelegate(new GeckoSession.PermissionDelegate(){
   @Override public void onAndroidPermissionsRequest(GeckoSession s,String[] permissions,Callback callback){
    if(pending!=null){callback.reject();return;}
    pending=callback; requestPermissions(permissions,42);
   }
   @Override public GeckoResult<Integer> onContentPermissionRequest(GeckoSession s, ContentPermission permission){
    android.net.Uri uri=android.net.Uri.parse(permission.uri);
    boolean trusted="https".equals(uri.getScheme()) && "vioscare.jamroen1972.workers.dev".equals(uri.getHost()) && (uri.getPort()==-1 || uri.getPort()==443);
    if(permission.permission==PERMISSION_GEOLOCATION) return GeckoResult.fromValue(trusted ? ContentPermission.VALUE_ALLOW : ContentPermission.VALUE_DENY);
    return GeckoResult.fromValue(ContentPermission.VALUE_PROMPT);
   }
   @Override public void onMediaPermissionRequest(GeckoSession s,String uri,MediaSource[] video,MediaSource[] audio,MediaCallback callback){
    if(uri.startsWith(HOME) && audio!=null && audio.length>0 && (video==null || video.length==0)) callback.grant(null,audio[0]); else callback.reject();
   }
  });
  session.setNavigationDelegate(new GeckoSession.NavigationDelegate(){
   @Override public GeckoResult<GeckoSession> onNewSession(GeckoSession s,String uri){
    android.net.Uri u=android.net.Uri.parse(uri==null?"":uri);
    if("https".equals(u.getScheme()) && u.getHost()!=null && u.getUserInfo()==null){
     runOnUiThread(()->{try{Intent external=new Intent(Intent.ACTION_VIEW,u);external.addCategory(Intent.CATEGORY_BROWSABLE);startActivity(external);}catch(android.content.ActivityNotFoundException e){Toast.makeText(MainActivity.this,"ไม่พบแอปสำหรับเปิดลิงก์",Toast.LENGTH_LONG).show();}});
    }
    return GeckoResult.fromValue(null);
   }
   @Override public GeckoResult<AllowOrDeny> onLoadRequest(GeckoSession s, LoadRequest request){
    String raw=request.uri;
    if(raw==null) return GeckoResult.fromValue(AllowOrDeny.ALLOW);
    android.net.Uri incoming=android.net.Uri.parse(raw);
    boolean directions="https".equals(incoming.getScheme()) && "www.google.com".equals(incoming.getHost()) && (incoming.getPort()==-1 || incoming.getPort()==443) && "/maps/dir/".equals(incoming.getPath()) && "1".equals(incoming.getQueryParameter("api")) && "navigate".equals(incoming.getQueryParameter("dir_action"));
    if(!directions && !raw.startsWith("intent:")) return GeckoResult.fromValue(AllowOrDeny.ALLOW);
    try{
     android.net.Uri origin=android.net.Uri.parse(request.triggerUri==null?"":request.triggerUri);
     if(!"https".equals(origin.getScheme()) || !"vioscare.jamroen1972.workers.dev".equals(origin.getHost()) || (origin.getPort()!=-1 && origin.getPort()!=443)) return GeckoResult.fromValue(AllowOrDeny.DENY);
     android.net.Uri data;
     if(directions){
      String dest=incoming.getQueryParameter("destination");
      if(dest==null || dest.trim().isEmpty() || dest.length()>250) return GeckoResult.fromValue(AllowOrDeny.DENY);
      data=android.net.Uri.parse("google.navigation:q="+android.net.Uri.encode(dest.trim())+"&mode=d");
     }else{
      android.content.Intent parsed=android.content.Intent.parseUri(raw,android.content.Intent.URI_INTENT_SCHEME);
      data=parsed.getData();
      String pkg=parsed.getPackage();
      String host="com.openai.chatgpt".equals(pkg)?"chatgpt.com":"com.anthropic.claude".equals(pkg)?"claude.ai":"com.google.android.apps.bard".equals(pkg)?"gemini.google.com":"com.deepseek.chat".equals(pkg)?"chat.deepseek.com":null;
      if(host!=null && data!=null && "https".equals(data.getScheme()) && host.equals(data.getHost()) && data.getUserInfo()==null && (data.getPort()==-1||data.getPort()==443)){
       final android.net.Uri target=android.net.Uri.parse("https://"+host+"/");
       runOnUiThread(()->{try{startActivity(new Intent(Intent.ACTION_VIEW,target).setPackage(pkg));}catch(android.content.ActivityNotFoundException e){try{startActivity(new Intent(Intent.ACTION_VIEW,target).addCategory(Intent.CATEGORY_BROWSABLE));}catch(android.content.ActivityNotFoundException ex){Toast.makeText(MainActivity.this,"ไม่พบแอปสำหรับเปิดลิงก์",Toast.LENGTH_LONG).show();}}});
       return GeckoResult.fromValue(AllowOrDeny.DENY);
      }
      if(!"com.google.android.apps.maps".equals(parsed.getPackage()) || data==null) return GeckoResult.fromValue(AllowOrDeny.DENY);
     }
     boolean navigation="google.navigation".equals(data.getScheme()) && data.getSchemeSpecificPart().startsWith("q=");
     boolean map="https".equals(data.getScheme()) && "maps.google.com".equals(data.getHost()) && "/maps".equals(data.getPath());
     if(!navigation && !map) return GeckoResult.fromValue(AllowOrDeny.DENY);
     android.content.Intent safe=new android.content.Intent(android.content.Intent.ACTION_VIEW,data);
     safe.setPackage("com.google.android.apps.maps");
     runOnUiThread(()->{try{startActivity(safe);}catch(android.content.ActivityNotFoundException e){android.widget.Toast.makeText(MainActivity.this,"ไม่พบ Google Maps กรุณาใช้ลิงก์สำรอง",android.widget.Toast.LENGTH_LONG).show();}});
    }catch(Exception e){android.util.Log.w("ViosMaps","Native launch rejected",e);}
    return GeckoResult.fromValue(AllowOrDeny.DENY);
   }
  });
  session.open(runtime); view.setSession(session); session.getUserAgent().accept(ua->{session.getSettings().setUserAgentOverride(ua+" ViosCareNative/1.0.4");session.loadUri(HOME);},error->{session.loadUri(HOME);}); immersive();
 }
 private void immersive(){getWindow().getDecorView().setSystemUiVisibility(4102);}
 @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus) immersive();}
 @Override public void onRequestPermissionsResult(int code,String[] p,int[] results){
  super.onRequestPermissionsResult(code,p,results);
  if(code==42 && pending!=null){boolean ok=results.length>0;for(int v:results)ok &= v==PackageManager.PERMISSION_GRANTED;if(ok)pending.grant();else pending.reject();pending=null;}
 }
 @Override protected void onResume(){super.onResume();if(session!=null)session.setActive(true);}
 @Override protected void onStop(){super.onStop();if(backgroundRequested&&session!=null)session.setActive(true);}
 @Override protected void onDestroy(){unregisterReceiver(stopReceiver);stopService(new Intent(this,BackgroundService.class));if(session!=null)session.close();super.onDestroy();}
}

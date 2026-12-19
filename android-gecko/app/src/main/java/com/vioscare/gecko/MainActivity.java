package com.vioscare.gecko;
import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.content.pm.PackageManager;
import org.mozilla.geckoview.*;
public class MainActivity extends Activity {
 private static GeckoRuntime runtime;
 private GeckoSession session;
 private GeckoSession.PermissionDelegate.Callback pending;
 private static final String HOME="https://vioscare.jamroen1972.workers.dev/";
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  GeckoView view=new GeckoView(this);
  setContentView(view);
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
  session.open(runtime); view.setSession(session); session.loadUri(HOME); immersive();
 }
 private void immersive(){getWindow().getDecorView().setSystemUiVisibility(5894);}
 @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus) immersive();}
 @Override public void onRequestPermissionsResult(int code,String[] p,int[] results){
  super.onRequestPermissionsResult(code,p,results);
  if(code==42 && pending!=null){boolean ok=results.length>0;for(int v:results)ok &= v==PackageManager.PERMISSION_GRANTED;if(ok)pending.grant();else pending.reject();pending=null;}
 }
 @Override protected void onDestroy(){if(session!=null)session.close();super.onDestroy();}
}

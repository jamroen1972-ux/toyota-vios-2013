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
 private WebResponse pendingDownload;
 private String downloadMime;
 private GeckoSession.PromptDelegate.FilePrompt filePrompt;
 private GeckoResult<GeckoSession.PromptDelegate.PromptResponse> fileResult;
 private GeckoSession.PermissionDelegate.Callback pending;
 private static final String HOME="https://vioscare.jamroen1972.workers.dev/";
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xff20242b));
  GeckoView view=new GeckoView(this);
  setContentView(view);
  if(runtime==null) runtime=GeckoRuntime.create(getApplicationContext());
  session=new GeckoSession();
  session.setPermissionDelegate(new GeckoSession.PermissionDelegate(){
   @Override public void onAndroidPermissionsRequest(GeckoSession s,String[] permissions,Callback callback){
    if(pending!=null){callback.reject();return;}
    java.util.ArrayList<String> missing=new java.util.ArrayList<>();
    for(String permission:permissions)if(checkSelfPermission(permission)!=PackageManager.PERMISSION_GRANTED)missing.add(permission);
    if(missing.isEmpty()){callback.grant();return;}
    pending=callback; requestPermissions(missing.toArray(new String[0]),42);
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
  session.setContentDelegate(new GeckoSession.ContentDelegate(){
   @Override public void onExternalResponse(GeckoSession s,WebResponse response){
    if(response.body==null)return;
    if(pendingDownload!=null){try{response.body.close();}catch(Exception ignored){}return;}
    String mime=response.headers.get("content-type");
    if(mime==null)mime="application/octet-stream";
    mime=mime.split(";")[0].trim();
    String disposition=response.headers.get("content-disposition");
    String name="vioscare-"+System.currentTimeMillis()+("application/pdf".equals(mime)?".pdf":"application/json".equals(mime)?".json":".bin");
    if(disposition!=null){java.util.regex.Matcher m=java.util.regex.Pattern.compile("filename=\\\"?([^\\\";]+)").matcher(disposition);if(m.find())name=m.group(1).trim().replaceAll("[^a-zA-Z0-9._-]","_");}
    pendingDownload=response;downloadMime=mime;
    try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime).putExtra(Intent.EXTRA_TITLE,name),44);}
    catch(Exception e){pendingDownload=null;try{response.body.close();}catch(Exception ignored){}Toast.makeText(MainActivity.this,"ไม่สามารถเปิดหน้าบันทึกไฟล์",Toast.LENGTH_LONG).show();}
   }
  });
  session.setPromptDelegate(new GeckoSession.PromptDelegate(){
   @Override public GeckoResult<PromptResponse> onFilePrompt(GeckoSession s,FilePrompt p){
    if(fileResult!=null)return GeckoResult.fromValue(p.dismiss());
    GeckoResult<PromptResponse> result=new GeckoResult<>();
    filePrompt=p;fileResult=result;
    Intent picker=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
    if(p.mimeTypes!=null && p.mimeTypes.length>0){picker.setType(p.mimeTypes.length==1?p.mimeTypes[0]:"*/*");picker.putExtra(Intent.EXTRA_MIME_TYPES,p.mimeTypes);}
    picker.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,p.type==FilePrompt.Type.MULTIPLE);
    try{startActivityForResult(picker,43);}catch(Exception e){filePrompt=null;fileResult=null;result.complete(p.dismiss());}
    return result;
   }
   @Override public GeckoResult<PromptResponse> onAlertPrompt(GeckoSession s,AlertPrompt p){
    GeckoResult<PromptResponse> result=new GeckoResult<>();
    new android.app.AlertDialog.Builder(MainActivity.this).setTitle(p.title).setMessage(p.message).setPositiveButton("ตกลง",(d,w)->result.complete(p.dismiss())).setOnCancelListener(d->result.complete(p.dismiss())).show();
    return result;
   }
   @Override public GeckoResult<PromptResponse> onButtonPrompt(GeckoSession s,ButtonPrompt p){
    GeckoResult<PromptResponse> result=new GeckoResult<>();
    new android.app.AlertDialog.Builder(MainActivity.this).setTitle(p.title).setMessage(p.message).setPositiveButton("ตกลง",(d,w)->result.complete(p.confirm(ButtonPrompt.Type.POSITIVE))).setNegativeButton("ยกเลิก",(d,w)->result.complete(p.confirm(ButtonPrompt.Type.NEGATIVE))).setOnCancelListener(d->result.complete(p.dismiss())).show();
    return result;
   }
   @Override public GeckoResult<PromptResponse> onTextPrompt(GeckoSession s,TextPrompt p){
    GeckoResult<PromptResponse> result=new GeckoResult<>();
    EditText input=new EditText(MainActivity.this);input.setText(p.defaultValue);input.setSingleLine(true);
    new android.app.AlertDialog.Builder(MainActivity.this).setTitle(p.title).setMessage(p.message).setView(input).setPositiveButton("ตกลง",(d,w)->result.complete(p.confirm(input.getText().toString()))).setNegativeButton("ยกเลิก",(d,w)->result.complete(p.dismiss())).setOnCancelListener(d->result.complete(p.dismiss())).show();
    return result;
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
    if(!directions && !raw.startsWith("intent:") && !"tel".equals(incoming.getScheme())) return GeckoResult.fromValue(AllowOrDeny.ALLOW);
    try{
     android.net.Uri origin=android.net.Uri.parse(request.triggerUri==null?"":request.triggerUri);
     if(!"https".equals(origin.getScheme()) || !"vioscare.jamroen1972.workers.dev".equals(origin.getHost()) || (origin.getPort()!=-1 && origin.getPort()!=443)) return GeckoResult.fromValue(AllowOrDeny.DENY);
     if("tel".equals(incoming.getScheme())){
      String number=incoming.getSchemeSpecificPart();
      if(number!=null && number.matches("[+0-9 ()-]{3,32}")){
       runOnUiThread(()->{try{startActivity(new Intent(Intent.ACTION_DIAL,android.net.Uri.fromParts("tel",number,null)));}catch(android.content.ActivityNotFoundException e){Toast.makeText(MainActivity.this,"ไม่พบแอปโทรศัพท์",Toast.LENGTH_LONG).show();}});
      }
      return GeckoResult.fromValue(AllowOrDeny.DENY);
     }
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
  session.open(runtime); view.setSession(session); session.getUserAgent().accept(ua->{session.getSettings().setUserAgentOverride(ua+" ViosCareNative/1.0.10");session.loadUri(HOME);},error->{session.loadUri(HOME);}); immersive();
 }
 private void immersive(){
  if(Build.VERSION.SDK_INT>=30){
   android.view.WindowInsetsController controller=getWindow().getInsetsController();
   if(controller!=null){
    controller.setSystemBarsBehavior(android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    controller.hide(android.view.WindowInsets.Type.systemBars());
    return;
   }
  }
  View decor=getWindow().getDecorView();
  int flags=View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
  if(decor.getSystemUiVisibility()!=flags)decor.setSystemUiVisibility(flags);
 }
 @Override protected void onResume(){super.onResume();immersive();}
 @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus) immersive();}
 @Override public void onRequestPermissionsResult(int code,String[] p,int[] results){
  super.onRequestPermissionsResult(code,p,results);
  if(code==42 && pending!=null){boolean ok=results.length>0;for(int v:results)ok &= v==PackageManager.PERMISSION_GRANTED;if(ok)pending.grant();else pending.reject();pending=null;}
 }
 @Override protected void onActivityResult(int code,int status,Intent data){
  super.onActivityResult(code,status,data);
  if(code==44){
   WebResponse response=pendingDownload;String mime=downloadMime;pendingDownload=null;
   if(response==null)return;
   if(status!=RESULT_OK||data==null||data.getData()==null){try{response.body.close();}catch(Exception ignored){}return;}
   android.net.Uri uri=data.getData();
   new Thread(()->{
    try(java.io.InputStream in=response.body;java.io.OutputStream out=getContentResolver().openOutputStream(uri,"w")){
     if(out==null)throw new java.io.IOException("No output stream");
     byte[] buffer=new byte[65536];int n;while((n=in.read(buffer))!=-1)out.write(buffer,0,n);
    }catch(Exception e){runOnUiThread(()->Toast.makeText(this,"บันทึกไฟล์ไม่สำเร็จ",Toast.LENGTH_LONG).show());return;}
    runOnUiThread(()->new android.app.AlertDialog.Builder(this).setTitle("บันทึกไฟล์สำเร็จ").setMessage("ไฟล์อยู่ในตำแหน่งที่คุณเลือก").setPositiveButton("เปิดไฟล์",(d,w)->{try{startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(uri,mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));}catch(Exception e){Toast.makeText(this,"ไม่พบแอปเปิดไฟล์",Toast.LENGTH_LONG).show();}}).setNeutralButton("แชร์",(d,w)->{Intent share=new Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(share,"แชร์ไฟล์"));}).setNegativeButton("ปิด",null).show());
   }).start();return;
  }
  if(code!=43||fileResult==null)return;
  GeckoSession.PromptDelegate.FilePrompt p=filePrompt;
  GeckoResult<GeckoSession.PromptDelegate.PromptResponse> result=fileResult;
  filePrompt=null;fileResult=null;
  try{
   if(status!=RESULT_OK||data==null){result.complete(p.dismiss());return;}
   java.util.ArrayList<android.net.Uri> uris=new java.util.ArrayList<>();
   if(data.getClipData()!=null){for(int i=0;i<data.getClipData().getItemCount();i++)uris.add(data.getClipData().getItemAt(i).getUri());}
   else if(data.getData()!=null)uris.add(data.getData());
   if(uris.isEmpty())result.complete(p.dismiss());else result.complete(p.confirm(this,uris.toArray(new android.net.Uri[0])));
  }catch(Exception e){result.complete(p.dismiss());}
 }
 @Override protected void onDestroy(){if(session!=null)session.close();super.onDestroy();}
}

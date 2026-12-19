package com.vioscare.gecko;
import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.net.Uri;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  Intent intent=new Intent(Intent.ACTION_VIEW,Uri.parse("https://vioscare.jamroen1972.workers.dev/"));
  intent.setPackage("org.mozilla.firefox");
  try { startActivity(intent); finish(); }
  catch(ActivityNotFoundException e) {
   new AlertDialog.Builder(this).setTitle("Vios K").setMessage("กรุณาติดตั้ง Firefox จาก Play Store ก่อนใช้งาน").setPositiveButton("ตกลง",(d,w)->finish()).setOnCancelListener(d->finish()).show();
  }
 }
}

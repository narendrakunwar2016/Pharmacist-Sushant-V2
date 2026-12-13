package com.pharmacistsushant.app;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.JavascriptInterface;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
public class MainActivity extends Activity {
 public void onCreate(Bundle b){super.onCreate(b); WebView w=new WebView(this);w.getSettings().setJavaScriptEnabled(true);w.getSettings().setDomStorageEnabled(true);w.getSettings().setAllowFileAccess(false);w.addJavascriptInterface(new Object(){@JavascriptInterface public void openResource(String url){Uri u=Uri.parse(url);String host=u.getHost();if(!"https".equals(u.getScheme())||!("nepalpharmacycouncil.org.np".equals(host)||"pharmainfonepal.com".equals(host)))return;runOnUiThread(()->{try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){Toast.makeText(MainActivity.this,"No browser available",Toast.LENGTH_SHORT).show();}});}},"Native");setContentView(w);w.loadUrl("file:///android_asset/index.html");}
}

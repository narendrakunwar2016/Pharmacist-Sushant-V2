package com.pharmacistsushant.app;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import java.net.URL;
import java.net.HttpURLConnection;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import org.json.JSONObject;
public class MainActivity extends Activity {
 private WebView w;
 private void reportSync(String reason){runOnUiThread(()->w.evaluateJavascript("window.syncFailed("+JSONObject.quote(reason)+")",null));}
 @Override public void onBackPressed(){if(w!=null)w.evaluateJavascript("window.handleAndroidBack()",null);else super.onBackPressed();}
 public void onCreate(Bundle b){super.onCreate(b); w=new WebView(this);w.getSettings().setJavaScriptEnabled(true);w.getSettings().setDomStorageEnabled(true);w.getSettings().setAllowFileAccess(false);w.getSettings().setAllowContentAccess(false);w.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v, android.webkit.WebResourceRequest r){return true;}});w.addJavascriptInterface(new Object(){
 @JavascriptInterface public void closeApp(){runOnUiThread(()->finish());}
 @JavascriptInterface public void openResource(String url){Uri u=Uri.parse(url);if(!"https".equalsIgnoreCase(u.getScheme())||u.getHost()==null)return;runOnUiThread(()->{try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){Toast.makeText(MainActivity.this,"No browser available",Toast.LENGTH_SHORT).show();}});}
 @JavascriptInterface public void syncContent(){new Thread(()->{HttpURLConnection c=null;try{c=(HttpURLConnection)new URL("https://firestore.googleapis.com/v1/projects/pharmacist-sushant/databases/(default)/documents/published/content").openConnection();c.setConnectTimeout(10000);c.setReadTimeout(10000);int code=c.getResponseCode();if(code!=200){reportSync("Firestore HTTP "+code);return;}try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){out.write(buf,0,n);if(out.size()>6000000){runOnUiThread(()->w.evaluateJavascript("window.syncFailed()",null));return;}}String payload=new JSONObject(out.toString("UTF-8")).getJSONObject("fields").getJSONObject("payload").getString("stringValue");runOnUiThread(()->w.evaluateJavascript("window.receiveContent("+JSONObject.quote(payload)+")",null));}}catch(Exception e){reportSync(e.getClass().getSimpleName());}finally{if(c!=null)c.disconnect();}}).start();}
 },"Native");setContentView(w);w.loadUrl("file:///android_asset/index.html");}
}

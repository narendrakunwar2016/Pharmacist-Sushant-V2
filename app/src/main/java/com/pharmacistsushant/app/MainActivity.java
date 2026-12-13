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
import org.json.JSONArray;
public class MainActivity extends Activity {
 private WebView w;
 private void reportSync(String reason){runOnUiThread(()->w.evaluateJavascript("window.syncFailed("+JSONObject.quote(reason)+")",null));}
 private String fetchChunk(String id) throws Exception {HttpURLConnection c=(HttpURLConnection)new URL("https://firestore.googleapis.com/v1/projects/pharmacist-sushant/databases/(default)/documents/published/"+id).openConnection();try{c.setConnectTimeout(10000);c.setReadTimeout(10000);if(c.getResponseCode()!=200)throw new Exception("Chunk read failed");try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){out.write(b,0,n);if(out.size()>6000000)throw new Exception("Chunk too large");}return new JSONObject(out.toString("UTF-8")).getJSONObject("fields").getJSONObject("payload").getString("stringValue");}}finally{c.disconnect();}}
 @Override public void onBackPressed(){if(w!=null)w.evaluateJavascript("window.handleAndroidBack()",null);else super.onBackPressed();}
 public void onCreate(Bundle b){super.onCreate(b); w=new WebView(this);w.getSettings().setJavaScriptEnabled(true);w.getSettings().setDomStorageEnabled(true);w.getSettings().setAllowFileAccess(false);w.getSettings().setAllowContentAccess(false);w.setWebChromeClient(new android.webkit.WebChromeClient());w.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v, android.webkit.WebResourceRequest r){return true;}});w.addJavascriptInterface(new Object(){
 @JavascriptInterface public void closeApp(){runOnUiThread(()->finish());}
 @JavascriptInterface public void openPdf(String name){if(!name.matches("[a-z_]+\\.pdf"))return;runOnUiThread(()->{Intent i=new Intent(MainActivity.this,PdfActivity.class);i.putExtra("name",name);startActivity(i);});}
 @JavascriptInterface public void openResource(String url){Uri u=Uri.parse(url);if(!"https".equalsIgnoreCase(u.getScheme())||u.getHost()==null)return;runOnUiThread(()->{try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){Toast.makeText(MainActivity.this,"No browser available",Toast.LENGTH_SHORT).show();}});}
 @JavascriptInterface public void syncContent(){new Thread(()->{HttpURLConnection c=null;try{c=(HttpURLConnection)new URL("https://firestore.googleapis.com/v1/projects/pharmacist-sushant/databases/(default)/documents/published/content").openConnection();c.setConnectTimeout(10000);c.setReadTimeout(10000);int code=c.getResponseCode();if(code!=200){reportSync("Firestore HTTP "+code);return;}try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){out.write(buf,0,n);if(out.size()>6000000){runOnUiThread(()->w.evaluateJavascript("window.syncFailed()",null));return;}}String payload=new JSONObject(out.toString("UTF-8")).getJSONObject("fields").getJSONObject("payload").getString("stringValue");JSONObject content=new JSONObject(payload); if(content.has("chunks")){JSONArray ids=content.getJSONArray("chunks"), bank=new JSONArray(); for(int i=0;i<ids.length();i++){String id=ids.getString(i);if(!id.matches("bank_[a-z0-9]+_[0-9]+"))throw new Exception("Invalid chunk"); JSONArray part=new JSONArray(fetchChunk(id));for(int k=0;k<part.length();k++)bank.put(part.get(k));}content.remove("chunks");content.put("bank",bank);} final String complete=content.toString();runOnUiThread(()->w.evaluateJavascript("window.receiveContent("+JSONObject.quote(complete)+")",null));}}catch(Exception e){reportSync(e.getClass().getSimpleName());}finally{if(c!=null)c.disconnect();}}).start();}
 },"Native");setContentView(w);w.loadUrl("file:///android_asset/index.html");}
}

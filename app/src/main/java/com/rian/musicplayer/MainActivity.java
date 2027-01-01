package com.rian.musicplayer;
import android.app.*;import android.content.*;import android.net.Uri;import android.os.*;import android.webkit.*;import android.util.Base64;import java.io.*;
public class MainActivity extends Activity{
 WebView web; ValueCallback<Uri[]> cb; static final int REQ=100;
 public class Bridge{ @JavascriptInterface public void save(String name,String b64){ try{ File dir=Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS); File f=new File(dir,name); FileOutputStream o=new FileOutputStream(f); o.write(Base64.decode(b64,0)); o.close(); runOnUiThread(()->android.widget.Toast.makeText(MainActivity.this,"Tersimpan: Download/"+name,1).show()); }catch(Exception e){ runOnUiThread(()->android.widget.Toast.makeText(MainActivity.this,"Gagal simpan: "+e,1).show()); } } }
 protected void onCreate(Bundle b){ super.onCreate(b); web=new WebView(this); setContentView(web);
  WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(true); s.setAllowContentAccess(true); s.setMediaPlaybackRequiresUserGesture(false);
  web.addJavascriptInterface(new Bridge(),"AndroidBridge");
  web.setWebViewClient(new WebViewClient());
  web.setWebChromeClient(new WebChromeClient(){
   public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> c,FileChooserParams p){ if(cb!=null)cb.onReceiveValue(null); cb=c; try{ startActivityForResult(p.createIntent(),REQ); return true;}catch(Exception e){cb=null;return false;} }
   public void onPermissionRequest(PermissionRequest r){ r.grant(r.getResources()); }
  });
  web.setDownloadListener((url,ua,cd,mime,len)->{ if(url.startsWith("blob:")){ String js="(async()=>{let r=await fetch('"+url+"');let bl=await r.blob();let rd=new FileReader();rd.onload=()=>AndroidBridge.save('music-player-'+Date.now()+'.webm',rd.result.split(',')[1]);rd.readAsDataURL(bl);})()"; web.evaluateJavascript(js,null);} });
  web.loadUrl("file:///android_asset/index.html");
 }
 protected void onActivityResult(int q,int r,Intent d){ super.onActivityResult(q,r,d); if(q==REQ&&cb!=null){ cb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(r,d)); cb=null; } }
 public void onBackPressed(){ if(web.canGoBack())web.goBack(); else super.onBackPressed(); }
}

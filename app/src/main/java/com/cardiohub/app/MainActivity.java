package com.cardiohub.app;
import android.app.*;import android.os.*;import android.content.*;import android.hardware.display.DisplayManager;import android.view.*;import android.webkit.*;import android.widget.*;import android.provider.Settings;
public class MainActivity extends Activity {
 WebView main, screen; Presentation presentation; String last=""; DisplayManager dm;
 WebView make(){WebView w=new WebView(this);w.getSettings().setJavaScriptEnabled(true);w.getSettings().setDomStorageEnabled(true);w.setWebChromeClient(new WebChromeClient());return w;}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);dm=(DisplayManager)getSystemService(DISPLAY_SERVICE);main=make();main.addJavascriptInterface(new Bridge(),"Android");setContentView(main);main.loadUrl("file:///android_asset/index.html");}
 class Bridge { @JavascriptInterface public void cast(){runOnUiThread(()->choose());} @JavascriptInterface public void updateDisplay(String s){runOnUiThread(()->{last=s;send();});} }
 void send(){if(screen!=null&&!last.isEmpty())screen.evaluateJavascript("(()=>{let x="+last+";p=x.p;run=x.run;draw()})()",null);}
 void choose(){Display[] ds=dm.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION);String[] names=new String[ds.length+1];for(int i=0;i<ds.length;i++)names[i]=ds[i].getName();names[ds.length]="Connect wireless display (Android)";new AlertDialog.Builder(this).setTitle("Cast all stations").setItems(names,(d,i)->{if(i==ds.length){try{startActivity(new Intent(Settings.ACTION_CAST_SETTINGS));}catch(Exception e){Toast.makeText(this,"Wireless display settings unavailable",Toast.LENGTH_LONG).show();}}else show(ds[i]);}).setNegativeButton("Cancel",null).show();}
 void show(Display d){if(presentation!=null)presentation.dismiss();presentation=new Presentation(this,d);screen=make();presentation.setContentView(screen);screen.setWebViewClient(new WebViewClient(){public void onPageFinished(WebView w,String u){send();}});presentation.setOnDismissListener(x->screen=null);presentation.show();screen.loadUrl("file:///android_asset/index.html#display");}
}

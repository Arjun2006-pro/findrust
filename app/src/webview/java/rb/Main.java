package rb;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.*;
import android.view.inputmethod.*;
import android.content.Context;
import android.widget.*;
import android.webkit.*;
import android.net.Uri;

public class Main extends Activity {
 static { System.loadLibrary("browser"); }
 public static native String toUrl(String input);
 private WebView web;
 private final java.util.ArrayList<WebView> tabs=new java.util.ArrayList<>();
 private FrameLayout viewport;
 private Button tabButton;
 private android.content.SharedPreferences prefs;
 private String home(){return prefs.getString("home","https://duckduckgo.com");}
 private void selectTab(int index){
   if(index<0||index>=tabs.size())return;
   viewport.removeAllViews(); web=tabs.get(index);
   viewport.addView(web,new FrameLayout.LayoutParams(-1,-1));
   address.setText(web.getUrl()==null?"":web.getUrl());
   tabButton.setText("Tabs "+tabs.size()); progress.setVisibility(View.GONE);
 }
 private void newTab(){WebView v=createWeb(); tabs.add(v); selectTab(tabs.size()-1);go(home());}
 private void closeTab(){
   WebView old=web; int index=tabs.indexOf(old); viewport.removeAllViews();tabs.remove(old);old.destroy();
   if(tabs.isEmpty())newTab();else selectTab(Math.max(0,index-1));
 }
 private void showTabs(){
   String[] names=new String[tabs.size()];for(int i=0;i<names.length;i++){String t=tabs.get(i).getTitle();names[i]=(t==null||t.isEmpty())?"New tab":t;}
   new android.app.AlertDialog.Builder(this).setTitle("Open tabs").setItems(names,(d,i)->selectTab(i)).setPositiveButton("New tab",(d,i)->newTab()).setNeutralButton("Close current",(d,i)->closeTab()).setNegativeButton("Cancel",null).show();
 }
 private void showSettings(){
   LinearLayout layout=new LinearLayout(this);layout.setOrientation(LinearLayout.VERTICAL);layout.setPadding(dp(20),dp(12),dp(20),dp(12));
   TextView label=new TextView(this);label.setText("Homepage URL");layout.addView(label);
   EditText homepage=new EditText(this);homepage.setSingleLine(true);homepage.setInputType(17);homepage.setText(home());layout.addView(homepage);
   Switch js=new Switch(this);js.setText("Enable JavaScript");js.setChecked(prefs.getBoolean("js",true));layout.addView(js);
   TextView zoomLabel=new TextView(this);zoomLabel.setText("Text size");layout.addView(zoomLabel);
   SeekBar zoom=new SeekBar(this);zoom.setMax(100);zoom.setProgress(prefs.getInt("zoom",100)-50);layout.addView(zoom);
   new android.app.AlertDialog.Builder(this).setTitle("Browser settings").setView(layout).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,i)->{
      String url=toUrl(homepage.getText().toString());Uri u=Uri.parse(url);
      if("http".equalsIgnoreCase(u.getScheme()))url=u.buildUpon().scheme("https").build().toString();
      else if(!"https".equalsIgnoreCase(u.getScheme())){Toast.makeText(this,"Use an HTTPS homepage",Toast.LENGTH_SHORT).show();return;}
      prefs.edit().putString("home",url).putBoolean("js",js.isChecked()).putInt("zoom",zoom.getProgress()+50).apply();
      for(WebView v:tabs){v.getSettings().setJavaScriptEnabled(js.isChecked());v.getSettings().setTextZoom(zoom.getProgress()+50);}
   }).show();
 }
 private EditText address;
 private ProgressBar progress;
 private void go(String input) {
   String url=toUrl(input);
   Uri uri=Uri.parse(url);
   if ("http".equalsIgnoreCase(uri.getScheme())) url=uri.buildUpon().scheme("https").build().toString();
   else if (!"https".equalsIgnoreCase(uri.getScheme())) return;
   web.loadUrl(url);
   ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(address.getWindowToken(),0);
   address.clearFocus();
 }
 private android.graphics.drawable.GradientDrawable panel(int fill,int stroke,int radius) {
   android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
   d.setColor(fill); d.setCornerRadius(radius*getResources().getDisplayMetrics().density); d.setStroke(1,stroke); return d;
 }
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private Button button(String label, Runnable action) {
   Button b=new Button(this); b.setText(label); b.setTextColor(0xffeeeeee); b.setTextSize(15); b.setAllCaps(false); b.setBackground(panel(0xff101010,0xff303030,12)); b.setPadding(dp(10),0,dp(10),0); LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,dp(44)); bp.setMargins(dp(3),0,dp(3),0); b.setLayoutParams(bp); b.setMinWidth(0); b.setMinimumWidth(0); b.setOnClickListener(v->action.run()); return b;
 }
 @Override public void onCreate(Bundle state) {
   super.onCreate(state); prefs=getSharedPreferences("browser_settings",MODE_PRIVATE);
   getWindow().setStatusBarColor(Color.BLACK); getWindow().setNavigationBarColor(Color.BLACK); getWindow().getDecorView().setSystemUiVisibility(0);
   LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(Color.BLACK);
   root.setFocusableInTouchMode(true);
   LinearLayout island=new LinearLayout(this); island.setOrientation(LinearLayout.VERTICAL); island.setPadding(dp(8),dp(5),dp(8),dp(5)); island.setBackground(panel(0xff101010,0xff383838,26));
   LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,-2);ip.setMargins(dp(12),dp(8),dp(12),dp(8));root.addView(island,ip);
   LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);island.addView(bar);
   TextView mark=new TextView(this);mark.setText("◈");mark.setTextColor(Color.WHITE);mark.setTextSize(22);mark.setPadding(dp(8),0,dp(8),0);bar.addView(mark);
   address=new EditText(this);address.setSingleLine(true);address.setTextColor(Color.WHITE);address.setHintTextColor(0xff999999);address.setTextSize(14);address.setPadding(dp(6),0,dp(6),0);address.setBackgroundColor(Color.TRANSPARENT);address.setHint("Search or enter URL");address.setInputType(17);address.setImeOptions(EditorInfo.IME_ACTION_GO);bar.addView(address,new LinearLayout.LayoutParams(0,dp(46),1));
   LinearLayout controls=new LinearLayout(this);controls.setOrientation(LinearLayout.VERTICAL);controls.setVisibility(View.GONE);island.addView(controls);
   LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);controls.addView(nav);
   nav.addView(button("‹",()->{if(web.canGoBack())web.goBack();}));nav.addView(button("›",()->{if(web.canGoForward())web.goForward();}));nav.addView(button("↻",()->web.reload()));nav.addView(button("Home",()->go(home())));nav.addView(button("Go",()->go(address.getText().toString())));
   LinearLayout tools=new LinearLayout(this);tools.setGravity(Gravity.CENTER);controls.addView(tools);tabButton=button("Tabs 0",()->showTabs());tools.addView(tabButton);tools.addView(button("+",()->newTab()));tools.addView(button("Settings",()->showSettings()));
   Button expand=button("⋯",()->{if(controls.getVisibility()==View.VISIBLE){address.clearFocus();controls.setVisibility(View.GONE);}else controls.setVisibility(View.VISIBLE);});bar.addView(expand);
   address.setOnFocusChangeListener((v,focused)->{if(focused){controls.setVisibility(View.VISIBLE);controls.setAlpha(0f);controls.animate().alpha(1f).setDuration(160).start();}else controls.setVisibility(View.GONE);});
   address.setOnClickListener(v->controls.setVisibility(View.VISIBLE));
   progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); progress.setProgressTintList(android.content.res.ColorStateList.valueOf(0xffdddddd)); progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff222222)); root.addView(progress,new LinearLayout.LayoutParams(-1,dp(2)));
   viewport=new FrameLayout(this);root.addView(viewport,new LinearLayout.LayoutParams(-1,0,1));
   address.setOnEditorActionListener((v,id,event)->{if(id==EditorInfo.IME_ACTION_GO){go(address.getText().toString());return true;}return false;});
   setContentView(root); root.requestFocus(); newTab(); if(state!=null)web.restoreState(state);
 }
 private WebView createWeb(){
   WebView web=new WebView(this);web.setBackgroundColor(Color.BLACK);
   WebSettings settings=web.getSettings(); settings.setJavaScriptEnabled(prefs.getBoolean("js",true)); settings.setTextZoom(prefs.getInt("zoom",100)); settings.setGeolocationEnabled(false); settings.setSafeBrowsingEnabled(true); settings.setDomStorageEnabled(true); settings.setAllowFileAccess(false); settings.setAllowFileAccessFromFileURLs(false); settings.setAllowUniversalAccessFromFileURLs(false); settings.setAllowContentAccess(false); settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
   CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
   web.setWebViewClient(new WebViewClient(){
      @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){String scheme=req.getUrl().getScheme();if ("http".equalsIgnoreCase(scheme)) { if(req.isForMainFrame()) v.loadUrl(req.getUrl().buildUpon().scheme("https").build().toString()); return true; } return !"https".equalsIgnoreCase(scheme);}
      @Override public void onPageFinished(WebView v,String url){if(v==Main.this.web&&!address.hasFocus())address.setText(url);}
   });
   web.setWebChromeClient(new WebChromeClient(){ @Override public void onPermissionRequest(PermissionRequest request){request.deny();} @Override public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback){callback.invoke(origin,false,false);}@Override public void onProgressChanged(WebView v,int p){if(v==Main.this.web){progress.setProgress(p);progress.setVisibility(p==100?View.GONE:View.VISIBLE);}}});
   return web;
 }
 @Override protected void onSaveInstanceState(Bundle out){web.saveState(out);super.onSaveInstanceState(out);}
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}

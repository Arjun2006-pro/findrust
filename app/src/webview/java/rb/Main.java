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
   super.onCreate(state);
   getWindow().setStatusBarColor(Color.BLACK); getWindow().setNavigationBarColor(Color.BLACK); getWindow().getDecorView().setSystemUiVisibility(0);
   LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(Color.BLACK);
   TextView brand=new TextView(this); brand.setText("O B S I D I A N   /   RUSTBROWSER"); brand.setTextColor(0xffaaaaaa); brand.setTextSize(11); brand.setLetterSpacing(0.08f); brand.setPadding(dp(16),dp(12),dp(16),dp(10)); root.addView(brand);
   LinearLayout bar=new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL); bar.setPadding(dp(5),dp(4),dp(5),dp(8)); bar.setBackgroundColor(Color.BLACK);
   address=new EditText(this); address.setSingleLine(true); address.setTextColor(0xffeeeeee); address.setHintTextColor(0xff888888); address.setTextSize(14); address.setPadding(dp(12),0,dp(12),0); address.setBackground(panel(0xff141414,0xff333333,16)); address.setHint("Search or enter URL"); address.setInputType(17); address.setImeOptions(EditorInfo.IME_ACTION_GO);
   bar.addView(button("‹",()->{if(web.canGoBack())web.goBack();}));
   bar.addView(button("›",()->{if(web.canGoForward())web.goForward();}));
   bar.addView(address,new LinearLayout.LayoutParams(0,dp(44),1));
   bar.addView(button("Go",()->go(address.getText().toString())));
   bar.addView(button("↻",()->web.reload()));
   root.addView(bar);
   Button security=button("SECURITY  /  HTTPS FIRST",()->new android.app.AlertDialog.Builder(this).setTitle("Privacy & Security").setMessage("HTTPS-first navigation\nThird-party cookies blocked\nCamera, microphone and location denied\nLocal file access disabled\nSafe Browsing enabled\nInvalid certificates rejected by WebView\n\nThese protections do not hide activity from network providers or device administrators.").setPositiveButton("Close",null).show()); root.addView(security,new LinearLayout.LayoutParams(-1,dp(38)));
   progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); progress.setProgressTintList(android.content.res.ColorStateList.valueOf(0xffdddddd)); progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff222222)); root.addView(progress,new LinearLayout.LayoutParams(-1,dp(2)));
   web=new WebView(this); web.setBackgroundColor(Color.BLACK); root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
   WebSettings settings=web.getSettings(); settings.setJavaScriptEnabled(true); settings.setGeolocationEnabled(false); settings.setSafeBrowsingEnabled(true); settings.setDomStorageEnabled(true); settings.setAllowFileAccess(false); settings.setAllowFileAccessFromFileURLs(false); settings.setAllowUniversalAccessFromFileURLs(false); settings.setAllowContentAccess(false); settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
   CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
   web.setWebViewClient(new WebViewClient(){
      @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){String scheme=req.getUrl().getScheme();if ("http".equalsIgnoreCase(scheme)) { if(req.isForMainFrame()) v.loadUrl(req.getUrl().buildUpon().scheme("https").build().toString()); return true; } return !"https".equalsIgnoreCase(scheme);}
      @Override public void onPageFinished(WebView v,String url){if(!address.hasFocus())address.setText(url);}
   });
   web.setWebChromeClient(new WebChromeClient(){ @Override public void onPermissionRequest(PermissionRequest request){request.deny();} @Override public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback){callback.invoke(origin,false,false);}@Override public void onProgressChanged(WebView v,int p){progress.setProgress(p);progress.setVisibility(p==100?View.GONE:View.VISIBLE);}});
   address.setOnEditorActionListener((v,id,event)->{if(id==EditorInfo.IME_ACTION_GO){go(address.getText().toString());return true;}return false;});
   setContentView(root);
   if(state==null||web.restoreState(state)==null)go("https://duckduckgo.com");
 }
 @Override protected void onSaveInstanceState(Bundle out){web.saveState(out);super.onSaveInstanceState(out);}
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}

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
   if (!"https".equalsIgnoreCase(uri.getScheme()) && !"http".equalsIgnoreCase(uri.getScheme())) return;
   web.loadUrl(url);
   ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(address.getWindowToken(),0);
   address.clearFocus();
 }
 private Button button(String label, Runnable action) {
   Button b=new Button(this); b.setText(label); b.setMinWidth(0); b.setMinimumWidth(0); b.setOnClickListener(v->action.run()); return b;
 }
 @Override public void onCreate(Bundle state) {
   super.onCreate(state);
   LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
   LinearLayout bar=new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL);
   address=new EditText(this); address.setSingleLine(true); address.setHint("Search or enter URL"); address.setInputType(17); address.setImeOptions(EditorInfo.IME_ACTION_GO);
   bar.addView(button("‹",()->{if(web.canGoBack())web.goBack();}));
   bar.addView(button("›",()->{if(web.canGoForward())web.goForward();}));
   bar.addView(address,new LinearLayout.LayoutParams(0,-2,1));
   bar.addView(button("Go",()->go(address.getText().toString())));
   bar.addView(button("↻",()->web.reload()));
   root.addView(bar);
   progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); root.addView(progress,new LinearLayout.LayoutParams(-1,6));
   web=new WebView(this); root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
   WebSettings settings=web.getSettings(); settings.setJavaScriptEnabled(true); settings.setGeolocationEnabled(false); settings.setSafeBrowsingEnabled(true); settings.setDomStorageEnabled(true); settings.setAllowFileAccess(false); settings.setAllowContentAccess(false); settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
   CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
   web.setWebViewClient(new WebViewClient(){
      @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){String scheme=req.getUrl().getScheme();return !"http".equalsIgnoreCase(scheme)&&!"https".equalsIgnoreCase(scheme);}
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

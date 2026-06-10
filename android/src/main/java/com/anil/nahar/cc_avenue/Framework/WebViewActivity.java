package com.anil.nahar.cc_avenue.Framework;

import android.annotation.TargetApi;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.view.View; // ✅ ADD THIS LINE
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.anil.nahar.cc_avenue.R;
import com.anil.nahar.cc_avenue.Utility.AvenuesParams;
import com.anil.nahar.cc_avenue.Utility.LoadingDialog;
import com.anil.nahar.cc_avenue.Utility.RSAUtility;
import com.anil.nahar.cc_avenue.Utility.ServiceUtility;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONObject;
import android.view.KeyEvent;
import android.os.Handler;
import android.os.Looper;
import com.anil.nahar.cc_avenue.CcAvenuePlugin;
import android.net.Uri;
import android.content.ActivityNotFoundException;
import java.net.URISyntaxException;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import android.view.Window;
import android.view.WindowManager;
import android.view.WindowInsets;
import android.graphics.Insets;
import android.widget.FrameLayout;

public class WebViewActivity extends AppCompatActivity implements Communicator {
    WebView myBrowser;
    WebSettings webSettings;
    private BroadcastReceiver mIntentReceiver;
    String bankUrl = "";
    FragmentManager manager;
    ActionDialog actionDialog = new ActionDialog();
    Timer timer = new Timer();
    TimerTask timerTask;
    //we are going to use a handler to be able to run in our TimerTask
    final Handler handler = new Handler();
    public int loadCounter = 0;

    Intent mainIntent;
    String html, encVal;
    int MyDeviceAPI;
    public boolean isPaymentFinished = false; // ✅ Added line
    private boolean hasReturnedFromUpi = false;
    private boolean isReturningFromUpi = false;
    private boolean isPaymentInProgress = false; // tracks only "active" payment inside WebView
    private static final int UPI_PAYMENT = 7777;
    private boolean isFinalResponseSent = false;

    private String lastLoadedUrl = "";


    private class RenderView extends AsyncTask<Void, Void, Void> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            Log.i("RenderView", "✅ onPreExecute() → Showing loading dialog...");
            LoadingDialog.showLoadingDialog(WebViewActivity.this, "Loading...");
        }
        @Override
        protected Void doInBackground(Void... arg0) {
            Log.i("RenderView", "⚙️ doInBackground() → Starting encryption process...");
            try {
                if (!ServiceUtility.chkNull(vResponse).equals("")
                        && ServiceUtility.chkNull(vResponse).toString().indexOf("ERROR") == -1) {
                    Log.d("RenderView", "🔐 vResponse is valid, generating encrypted value...");

                    StringBuffer vEncVal = new StringBuffer("");
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.AMOUNT,
                            mainIntent.getStringExtra(AvenuesParams.AMOUNT)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.CURRENCY,
                            mainIntent.getStringExtra(AvenuesParams.CURRENCY)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.LANGUAGE,
                            mainIntent.getStringExtra(AvenuesParams.LANGUAGE)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.BILLING_NAME,
                            mainIntent.getStringExtra(AvenuesParams.BILLING_NAME)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.BILLING_ADDRESS,
                            mainIntent.getStringExtra(AvenuesParams.BILLING_ADDRESS)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.BILLING_CITY,
                            mainIntent.getStringExtra(AvenuesParams.BILLING_CITY)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.BILLING_STATE,
                            mainIntent.getStringExtra(AvenuesParams.BILLING_STATE)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.BILLING_ZIP,
                            mainIntent.getStringExtra(AvenuesParams.BILLING_ZIP)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.BILLING_COUNTRY,
                            mainIntent.getStringExtra(AvenuesParams.BILLING_COUNTRY)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.BILLING_TEL,
                            mainIntent.getStringExtra(AvenuesParams.BILLING_TEL)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.BILLING_EMAIL,
                            mainIntent.getStringExtra(AvenuesParams.BILLING_EMAIL)));

                    // Add Shipping Info
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.DELIVERY_NAME,
                            mainIntent.getStringExtra(AvenuesParams.DELIVERY_NAME)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.DELIVERY_ADDRESS,
                            mainIntent.getStringExtra(AvenuesParams.DELIVERY_ADDRESS)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.DELIVERY_CITY,
                            mainIntent.getStringExtra(AvenuesParams.DELIVERY_CITY)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.DELIVERY_STATE,
                            mainIntent.getStringExtra(AvenuesParams.DELIVERY_STATE)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.DELIVERY_ZIP,
                            mainIntent.getStringExtra(AvenuesParams.DELIVERY_ZIP)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.DELIVERY_COUNTRY,
                            mainIntent.getStringExtra(AvenuesParams.DELIVERY_COUNTRY)));
                    vEncVal.append(ServiceUtility.addToPostParams(AvenuesParams.DELIVERY_TEL,
                            mainIntent.getStringExtra(AvenuesParams.DELIVERY_TEL)));
                    encVal = RSAUtility.encrypt(vEncVal.substring(0, vEncVal.length() - 1), vResponse);
                    Log.i("RenderView", "✅ Encryption completed.");
                } else {
                    Log.w("RenderView", "⚠️ Invalid or empty vResponse, skipping encryption.");
                }
            } catch (Exception e) {
                Log.e("RenderView", "❌ Exception in doInBackground: " + e.getMessage(), e);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            Log.i("RenderView", "🏁 onPostExecute() → Setting up WebView and JS interface...");
            super.onPostExecute(result);
            // Dismiss the progress dialog
            // LoadingDialog.cancelLoading();
            @SuppressWarnings("unused")
            class MyJavaScriptInterface {

                @JavascriptInterface
                public void processHTML(String html) {
                    Log.i("RenderView", "🌐 processHTML() → HTML received from WebView thread: " + Thread.currentThread().getName());
                    Log.v("RenderView", "Payment response HTML received.");
                    try {
                        String status;
                        if (html.toLowerCase().contains("failure")) {
                            status = "failure";
                        } else if (html.toLowerCase().contains("success")) {
                            status = "success";
                        } else if (html.toLowerCase().contains("aborted") || html.toLowerCase().contains("cancel")) {
                            status = "cancelled";
                        } else {
                            status = "unknown";
                        }
                        Log.i("RenderView", "📊 Parsed Transaction Status: " + status);
                        JSONObject response = new JSONObject();
                        response.put("status", status);
                        isPaymentInProgress = false;
                        response.put("html", html);
                        response.put("timestamp", System.currentTimeMillis());
                        Log.i("RenderView", "📊 Parsed Transactio: " + response);
                        new Handler(Looper.getMainLooper()).post(() -> {
                            try {
                                Log.i("RenderView", "🧭 Running on Main Thread: " + Thread.currentThread().getName());
                                    sendFinalResponse(status);
//                                if (CcAvenuePlugin.channel != null) {
//                                    Log.d("RenderView", "📤 Sending response to Flutter: " + response.toString());
//                                    if (isFinalResponseSent) {
//                                        Log.w("RenderView", "⚠️ Final response already sent… ignoring");
//                                        return;
//                                    }
//                                    sendFinalResponse(status);
//                                    //CcAvenuePlugin.channel.invokeMethod("paymentResponse", response.toString());
//                                } else {
//                                    sendFinalResponse(status);
//                                    Log.e("RenderView", "⚠️ CcAvenuePlugin.channel is null — cannot send data to Flutter");
//                                }
                            } catch (Exception e) {
                                Log.e("RenderView", "💥 Exception in main-thread block: " + e.getMessage(), e);
                            }
                        });

                    } catch (Exception e) {
                        Log.e("RenderView", "❌ Error inside processHTML(): " + e.getMessage(), e);
                    }
                }

            }
            Log.d("RenderView", "🧠 Adding JavaScript Interface (HTMLOUT)...");
            myBrowser.getSettings().setJavaScriptEnabled(true);
            myBrowser.getSettings().setDomStorageEnabled(true);
            myBrowser.getSettings().setLoadWithOverviewMode(true);
            myBrowser.getSettings().setUseWideViewPort(true);
            myBrowser.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
            myBrowser.addJavascriptInterface(new MyJavaScriptInterface(), "HTMLOUT");
            myBrowser.setWebViewClient(new WebViewClient() {
                @SuppressWarnings("deprecation")
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    bankUrl = url;
                    Log.d("RenderView", "➡️ shouldOverrideUrlLoading (Deprecated) → " + url);
//                    if (handleExternalUrl(url)) {
//                        Log.d("RenderView", "🚀 External URL handled → returning true");
//                        return true; // Prevent WebView from loading it internally
//                    }
                    if (url.startsWith("upi:") || url.startsWith("upi://")) {
                        Log.i("UPIHandler", "➡ Detected UPI link → Launching app");
                        handleExternalUrl(url);
                        return true;
                    }

                    return false;
                }

                @TargetApi(Build.VERSION_CODES.N)
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    String url = request.getUrl().toString();
                    bankUrl = url;
                    if (url.startsWith("upi:") || url.startsWith("upi://")) {
                        Log.i("UPIHandler", "➡ Detected UPI link → Launching app");
                        handleExternalUrl(url);
                        return true;
                    }
                    Log.d("RenderView", "➡️ shouldOverrideUrlLoading (API>=N) → " + url);
                    return false;
                }
                private void launchUpiApp(String url) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
//                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        isPaymentInProgress = true;
                        isReturningFromUpi = true;
                        startActivityForResult(intent, UPI_PAYMENT);  // ✅ MUST
                    } catch (Exception e) {
                        Log.e("UPIHandler", "UPI Launch Error: " + e.getMessage());
                    }
                }
                private boolean handleExternalUrl(String url) {
                    if (url == null || url.trim().isEmpty()) return false;

                    Log.d("UPIHandler", "🔗 Checking external URL: " + url);

                    try {
                        if (url.startsWith("upi:") || url.startsWith("upi://")) {
                            Log.i("UPIHandler", "✅ Detected UPI link → " + url);
                            runOnUiThread(() -> launchUpiApp(url));  // <-- FIXED
                            return true;
                        }

                        if (url.startsWith("intent://")) {
                            Log.i("UPIHandler", "Intent:// detected");

                            Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);

                            if (isResolvable(intent)) {
                                runOnUiThread(() -> {
                                    isPaymentInProgress = true;
                                    isReturningFromUpi = true;
                                    startActivityForResult(intent, UPI_PAYMENT);   // <-- FIXED
                                });
                            }
                            return true;
                        }

                    } catch (Exception e) {
                        Log.e("UPIHandler", "💥 Error in handleExternalUrl(): " + e.getMessage());
                    }

                    return false;
                }


                private boolean isResolvable(Intent intent) {
                    PackageManager pm = getPackageManager();

                    ResolveInfo info = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
                    return info != null;
                }
                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    Log.i("RenderView", "✅ onPageFinished() → URL: " + url);
                    LoadingDialog.cancelLoading();
                    try {
                        if (url == null) url = "";
                        String lower = url.toLowerCase().trim();
                        if (url.contains("/ccavResponseHandler")) {
                            Log.i("RenderView", "📩 ccavResponseHandler.jsp detected → Extracting HTML to determine status");
                            view.setVisibility(View.INVISIBLE);
                            hasReturnedFromUpi = false;
                            myBrowser.loadUrl("javascript:window.HTMLOUT.processHTML('<head>'+document.getElementsByTagName('html')[0].innerHTML+'</head>');");
                            return;
                        }

                        if (!isFinalResponseSent && (url.contains("cancel") || url.contains("cancelpayment") || url.contains("aborted"))) {
                            Log.w("RenderView", "❌ Payment Cancel Detected via URL");
                            sendFinalResponse("cancelled");
                            return;
                        }
                        if (url.toLowerCase().contains("failure") || url.toLowerCase().contains("success")) {
                            Log.i("RenderView", "📊 Payment completion URL detected (Success/Failure) → Extracting HTML for final status");
                            myBrowser.loadUrl("javascript:window.HTMLOUT.processHTML('<head>'+document.getElementsByTagName('html')[0].innerHTML+'</head>');");
                            return;
                        }
                        if (loadCounter < 1) {
                            Log.d("RenderView", "⏳ First page load detected → Checking for authentication flow or OTP screen");
                            if (MyDeviceAPI >= 19) {
                                loadCitiBankAuthenticateOption(url);
                                loadWaitingFragment(url);
                                isPaymentInProgress = true; // <-- set here
                            }
                            loadCounter++;
                        }
                        if (lower.startsWith("upi:") || lower.startsWith("upi://") || lower.startsWith("intent://")) {
                            Log.i("RenderView", "💰 UPI or Intent URL detected in onPageFinished → Launching external handler");
                            hasReturnedFromUpi = true;
                            lastLoadedUrl = bankUrl; // remember where we left off
                            boolean handled = handleExternalUrl(url);
                            if (handled) return;
                        }
                        bankUrl = url;
                        Log.d("RenderView", "🔁 Updated bankUrl reference → " + bankUrl);
                        // 🔹 Default case: nothing special, normal page load
                        Log.d("RenderView", "ℹ️ No special handler matched for this URL → Continuing");

                    } catch (Exception e) {
                        Log.e("RenderView", "❌ Exception in onPageFinished(): " + e.getMessage(), e);
                    }
                }

                @Override
                public void onPageStarted(WebView view, String url, Bitmap favicon) {
                    Log.i("RenderView", "📄 onPageStarted() → URL: " + url);
                    LoadingDialog.showLoadingDialog(WebViewActivity.this, "Loading...");
                    super.onPageStarted(view, url, favicon);
                }
            });
            try {
                String accessCode = mainIntent.getStringExtra(AvenuesParams.ACCESS_CODE);
                String merchantId = mainIntent.getStringExtra(AvenuesParams.MERCHANT_ID);
                String orderId = mainIntent.getStringExtra(AvenuesParams.ORDER_ID);
                String redirectUrl = mainIntent.getStringExtra(AvenuesParams.REDIRECT_URL);
                String cancelUrl = mainIntent.getStringExtra(AvenuesParams.CANCEL_URL);
                String transUrl = mainIntent.getStringExtra(AvenuesParams.TRANS_URL).trim();
                Log.e("CCAVENUE_DEBUG", "========== CCAvenue Post Parameters ==========");
                Log.e("CCAVENUE_DEBUG", "REDIRECT_URL: " + redirectUrl);
                Log.e("CCAVENUE_DEBUG", "CANCEL_URL: " + cancelUrl);
                Log.e("CCAVENUE_DEBUG", "TRANS_URL: " + transUrl);
                Log.e("CCAVENUE_DEBUG", "=============================================");
                String postData =
                        AvenuesParams.ACCESS_CODE + "=" + URLEncoder.encode(accessCode, "UTF-8") + "&" +
                                AvenuesParams.MERCHANT_ID + "=" + URLEncoder.encode(merchantId, "UTF-8") + "&" +
                                AvenuesParams.ORDER_ID + "=" + URLEncoder.encode(orderId, "UTF-8") + "&" +
                                AvenuesParams.REDIRECT_URL + "=" + URLEncoder.encode(redirectUrl, "UTF-8") + "&" +
                                AvenuesParams.CANCEL_URL + "=" + URLEncoder.encode(cancelUrl, "UTF-8") + "&" +
                                AvenuesParams.ENC_VAL + "=" + URLEncoder.encode(encVal, "UTF-8");

                Log.i("RenderView", "🚀 Posting data to transaction URL...");
                Log.i("RenderView", "🌍 Transaction URL → " + transUrl);
                try {
                    myBrowser.postUrl(transUrl, postData.getBytes("UTF-8"));
                    //myBrowser.postUrl(transUrl, postData.getBytes("UTF-8"));
                    Log.i("RenderView", "🚀 Post data sent successfully to transaction URL: " + transUrl);
                } catch (UnsupportedEncodingException e) {
                    Log.e("RenderView", "❌ UnsupportedEncodingException: " + e.getMessage(), e);
                }
            } catch (Exception e) {
                Log.e("RenderView", "❌ Exception during postUrl setup: " + e.getMessage(), e);
            }
        }
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LoadingDialog.showLoadingDialog(WebViewActivity.this, "Loading...");

        Log.i("AnilWeb", "🚀 onCreate started | SDK=" + Build.VERSION.SDK_INT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            Log.i("AnilWeb", "✅ Edge-to-edge mode enabled for Android 11+");
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            Log.i("AnilWeb", "✅ Normal window layout for Android 10 and below");
        }
        setContentView(R.layout.activity_main);
        Log.i("AnilWeb", "✅ setContentView done");
        mainIntent = getIntent();
        manager = getFragmentManager();
        Log.i("AnilWeb", "✅ Intent and FragmentManager ready");

        // ✅ Setup WebView
        myBrowser = findViewById(R.id.webView);
        webSettings = myBrowser.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        webSettings.setSupportMultipleWindows(true);
        Log.i("AnilWeb", "✅ WebView initialized and JavaScript enabled");

        // ✅ Apply insets for Android 11+ (to handle gesture nav safely)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            View rootView = findViewById(R.id.relativeId);
            rootView.setOnApplyWindowInsetsListener((v, insets) -> {
                Insets sysBars = insets.getInsets(WindowInsets.Type.systemBars());
                int topPadding = sysBars.top;
                int bottomPadding = sysBars.bottom;

                v.setPadding(0, topPadding, 0, 0);
                FrameLayout otpFrame = findViewById(R.id.otp_frame);
                otpFrame.setPadding(0, 0, 0, bottomPadding);
                Log.i("AnilWeb", "✅ Insets applied → top=" + topPadding + ", bottom=" + bottomPadding);
                return insets;
            });
        } else {
            myBrowser.setPadding(0, getStatusBarHeight(), 0, getNavigationBarHeight());
            Log.i("AnilWeb", "✅ Insets applied (Legacy API) → top=" + getStatusBarHeight() + ", bottom=" + getNavigationBarHeight());
        }

        MyDeviceAPI = Build.VERSION.SDK_INT;
        Log.i("AnilWeb", "✅ API Level: " + MyDeviceAPI);

        // ✅ Handle BACK pressed safely (Android 13+ compatible)
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (myBrowser != null && myBrowser.getUrl() != null) {
                    String currentUrl = myBrowser.getUrl();
                    Log.d("CCAvenueBack", "🌐 Current WebView URL: " + currentUrl);
                    if (currentUrl.contains("cancel")
                            || currentUrl.contains("failure")
                            || currentUrl.contains("failed")
                            || currentUrl.contains("paymentresponse")
                            || currentUrl.contains("ccavResponseHandler")) {
                        setEnabled(false);
                        WebViewActivity.super.onBackPressed();
                    } else {
                        Log.d("CCAvenueBack", "🚫 Back blocked (payment in progress)");
                        Toast.makeText(WebViewActivity.this,
                                "Payment in progress, please wait...", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.d("CCAvenueBack", "⚠️ WebView or URL null, blocking back just to be safe");
                }
            }
        });
        Log.i("AnilWeb", "✅ Back handler ready");

        // ✅ Fetch RSA key
        Log.i("AnilWeb", "🔑 Calling RSA key method...");
        get_RSA_key(
                mainIntent.getStringExtra(AvenuesParams.ACCESS_CODE),
                mainIntent.getStringExtra(AvenuesParams.ORDER_ID)
        );
        Log.i("AnilWeb", "✅ RSA key method called successfully");
    }



    private int getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) result = getResources().getDimensionPixelSize(resourceId);
        return result;
    }

    private int getNavigationBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        if (resourceId > 0) result = getResources().getDimensionPixelSize(resourceId);
        return result;
    }





    // Method to start Timer for 30 sec. delay
    public void startTimer() {
        try {
            //set a new Timer
            if (timer == null) {
                timer = new Timer();
            }
            //initialize the TimerTask's job
            initializeTimerTask();

            //schedule the timer, after the first 5000ms the TimerTask will run every 10000ms
            timer.schedule(timerTask, 30000, 30000);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to Initialize Task
    public void initializeTimerTask() {
        try {
            timerTask = new TimerTask() {
                public void run() {

                    //use a handler to run a toast that shows the current timestamp
                    handler.post(new Runnable() {
                        public void run() {
                        /*int duration = Toast.LENGTH_SHORT;
                        Toast toast = Toast.makeText(getApplicationContext(), "I M Called ..", duration);
                        toast.show();*/
                            loadActionDialog();
                        }
                    });
                }
            };
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to stop timer
    public void stopTimerTask() {
        //stop the timer, if it's not already null
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    public void loadCitiBankAuthenticateOption(String url) {
        if (url.contains("https://www.citibank.co.in/acspage/cap_nsapi.so")) {
            CityBankFragment citiFrag = new CityBankFragment();
            FragmentTransaction transaction = manager.beginTransaction();
            transaction.add(R.id.otp_frame, citiFrag, "CitiBankAuthFrag");
            transaction.commit();
            loadCounter++;
        }
    }

    public void removeCitiBankAuthOption() {
        CityBankFragment cityFrag = (CityBankFragment) manager.findFragmentByTag("CitiBankAuthFrag");
        FragmentTransaction transaction = manager.beginTransaction();
        if (cityFrag != null) {
            transaction.remove(cityFrag);
            transaction.commit();
        }
    }

    // Method to load Waiting for OTP fragment
    public void loadWaitingFragment(String url) {

        // SBI Debit Card
        if (url.contains("https://acs.onlinesbi.com/sbi/")) {
            OtpFragment waitingFragment = new OtpFragment();
            FragmentTransaction transaction = manager.beginTransaction();
            transaction.add(R.id.otp_frame, waitingFragment, "OTPWaitingFrag");
            transaction.commit();
            startTimer();
        }

        // Kotak Bank Visa Debit card
        else if (url.contains("https://cardsecurity.enstage.com/ACSWeb/")) {
            OtpFragment waitingFragment = new OtpFragment();
            FragmentTransaction transaction = manager.beginTransaction();
            transaction.add(R.id.otp_frame, waitingFragment, "OTPWaitingFrag");
            transaction.commit();
            startTimer();
        }
        // For SBI and All its Asscocites Net Banking
        else if (url.contains("https://merchant.onlinesbi.com/merchant/smsenablehighsecurity.htm") || url.contains("https://merchant.onlinesbi.com/merchant/resendsmsotp.htm") || url.contains("https://m.onlinesbi.com/mmerchant/smsenablehighsecurity.htm")
                || url.contains("https://merchant.onlinesbh.com/merchant/smsenablehighsecurity.htm") || url.contains("https://merchant.onlinesbh.com/merchant/resendsmsotp.htm")
                || url.contains("https://merchant.sbbjonline.com/merchant/smsenablehighsecurity.htm") || url.contains("https://merchant.sbbjonline.com/merchant/resendsmsotp.htm")
                || url.contains("https://merchant.onlinesbm.com/merchant/smsenablehighsecurity.htm") || url.contains("https://merchant.onlinesbm.com/merchant/resendsmsotp.htm")
                || url.contains("https://merchant.onlinesbp.com/merchant/smsenablehighsecurity.htm") || url.contains("https://merchant.onlinesbp.com/merchant/resendsmsotp.htm")
                || url.contains("https://merchant.sbtonline.in/merchant/smsenablehighsecurity.htm") || url.contains("https://merchant.sbtonline.in/merchant/resendsmsotp.htm")) {
            OtpFragment waitingFragment = new OtpFragment();
            FragmentTransaction transaction = manager.beginTransaction();
            transaction.add(R.id.otp_frame, waitingFragment, "OTPWaitingFrag");
            transaction.commit();
            startTimer();
        }

        // For ICICI Credit Card
        else if (url.contains("https://www.3dsecure.icicibank.com/ACSWeb/EnrollWeb/ICICIBank/server/OtpServer")) {
            OtpFragment waitingFragment = new OtpFragment();
            FragmentTransaction transaction = manager.beginTransaction();
            transaction.add(R.id.otp_frame, waitingFragment, "OTPWaitingFrag");
            transaction.commit();
            startTimer();
        }
        // City bank Debit card
        else if (url.equals("cityBankAuthPage")) {
            removeCitiBankAuthOption();
            OtpFragment waitingFragment = new OtpFragment();
            FragmentTransaction transaction = manager.beginTransaction();
            transaction.add(R.id.otp_frame, waitingFragment, "OTPWaitingFrag");
            transaction.commit();
            startTimer();
        }
        // HDFC Debit Card and Credit Card
        else if (url.contains("https://netsafe.hdfcbank.com/ACSWeb/jsp/dynamicAuth.jsp?transType=payerAuth")) {
            //removeCitiBankAuthOption();
            OtpFragment waitingFragment = new OtpFragment();
            FragmentTransaction transaction = manager.beginTransaction();
            transaction.add(R.id.otp_frame, waitingFragment, "OTPWaitingFrag");
            transaction.commit();
            startTimer();
        }
        // For SBI  Visa credit Card
        else if (url.contains("https://secure4.arcot.com/acspage/cap")) {
            OtpFragment waitingFragment = new OtpFragment();
            FragmentTransaction transaction = manager.beginTransaction();
            transaction.add(R.id.otp_frame, waitingFragment, "OTPWaitingFrag");
            transaction.commit();
            startTimer();
        }

        // For Kotak Bank Visa Credit Card
        else if (url.contains("https://cardsecurity.enstage.com/ACSWeb/EnrollWeb/KotakBank/server/OtpServer")) {
            OtpFragment waitingFragment = new OtpFragment();
            FragmentTransaction transaction = manager.beginTransaction();
            transaction.add(R.id.otp_frame, waitingFragment, "OTPWaitingFrag");
            transaction.commit();
            startTimer();
        } else {
            removeWaitingFragment();
            removeApprovalFragment();
            stopTimerTask();
        }
    }

    // Method to remove Waiting fragment
    public void removeWaitingFragment() {
        OtpFragment waitingFragment = (OtpFragment) manager.findFragmentByTag("OTPWaitingFrag");
        if (waitingFragment != null) {
            FragmentTransaction transaction = manager.beginTransaction();
            transaction.remove(waitingFragment);
            transaction.commit();
        } else {
            // DO nothing
            //Toast.makeText(this," --test-- ",Toast.LENGTH_SHORT).show();
        }
    }

    // Method to load Approve Otp Fragment
    public void loadApproveOTP(String otpText, String senderNo) {
        try {
            Integer vTemp = Integer.parseInt(otpText);

            if (bankUrl.contains("https://acs.onlinesbi.com/sbi/") && senderNo.contains("SBI") && (otpText.length() == 6 || otpText.length() == 8)) {
                removeWaitingFragment();
                stopTimerTask();
                ApproveOTPFragment approveFragment = new ApproveOTPFragment();
                FragmentTransaction transaction = manager.beginTransaction();
                transaction.add(R.id.otp_frame, approveFragment, "OTPApproveFrag");
                transaction.commit();
                approveFragment.setOtpText(otpText);
            }
            // For Kotak bank Debit Card
            else if (bankUrl.contains("https://cardsecurity.enstage.com/ACSWeb/") && senderNo.contains("KOTAK") && (otpText.length() == 6 || otpText.length() == 8)) {
                removeWaitingFragment();
                stopTimerTask();
                ApproveOTPFragment approveFragment = new ApproveOTPFragment();
                FragmentTransaction transaction = manager.beginTransaction();
                transaction.add(R.id.otp_frame, approveFragment, "OTPApproveFrag");
                transaction.commit();
                approveFragment.setOtpText(otpText);
            }
            // for SBI Net Banking
            else if ((((bankUrl.contains("https://merchant.onlinesbi.com/merchant/smsenablehighsecurity.htm") || bankUrl.contains("https://merchant.onlinesbi.com/merchant/resendsmsotp.htm") || bankUrl.contains("https://m.onlinesbi.com/mmerchant/smsenablehighsecurity.htm")) && senderNo.contains("SBI"))
                    || ((bankUrl.contains("https://merchant.onlinesbh.com/merchant/smsenablehighsecurity.htm") || bankUrl.contains("https://merchant.onlinesbh.com/merchant/resendsmsotp.htm")) && senderNo.contains("SBH"))
                    || ((bankUrl.contains("https://merchant.sbbjonline.com/merchant/smsenablehighsecurity.htm") || bankUrl.contains("https://merchant.sbbjonline.com/merchant/resendsmsotp.htm")) && senderNo.contains("SBBJ"))
                    || ((bankUrl.contains("https://merchant.onlinesbm.com/merchant/smsenablehighsecurity.htm") || bankUrl.contains("https://merchant.onlinesbm.com/merchant/resendsmsotp.htm")) && senderNo.contains("SBM"))
                    || ((bankUrl.contains("https://merchant.onlinesbp.com/merchant/smsenablehighsecurity.htm") || bankUrl.contains("https://merchant.onlinesbp.com/merchant/resendsmsotp.htm")) && senderNo.contains("SBP"))
                    || ((bankUrl.contains("https://merchant.sbtonline.in/merchant/smsenablehighsecurity.htm") || bankUrl.contains("https://merchant.sbtonline.in/merchant/resendsmsotp.htm")) && senderNo.contains("SBT"))) && (otpText.length() == 6 || otpText.length() == 8)) {
                removeWaitingFragment();
                stopTimerTask();
                ApproveOTPFragment approveFragment = new ApproveOTPFragment();
                FragmentTransaction transaction = manager.beginTransaction();
                transaction.add(R.id.otp_frame, approveFragment, "OTPApproveFrag");
                transaction.commit();
                approveFragment.setOtpText(otpText);
            }
            // For ICICI Visa Credit Card
            else if (bankUrl.contains("https://www.3dsecure.icicibank.com/ACSWeb/EnrollWeb/ICICIBank/server/OtpServer") && senderNo.contains("ICICI") && (otpText.length() == 6 || otpText.length() == 8)) {
                removeWaitingFragment();
                stopTimerTask();
                ApproveOTPFragment approveFragment = new ApproveOTPFragment();
                FragmentTransaction transaction = manager.beginTransaction();
                transaction.add(R.id.otp_frame, approveFragment, "OTPApproveFrag");
                transaction.commit();
                approveFragment.setOtpText(otpText);
            }
            // For ICICI Debit card
            else if (bankUrl.contains("https://acs.icicibank.com/acspage/cap?") && senderNo.contains("ICICI") && (otpText.length() == 6 || otpText.length() == 8)) {
                removeWaitingFragment();
                stopTimerTask();
                ApproveOTPFragment approveFragment = new ApproveOTPFragment();
                FragmentTransaction transaction = manager.beginTransaction();
                transaction.add(R.id.otp_frame, approveFragment, "OTPApproveFrag");
                transaction.commit();
                approveFragment.setOtpText(otpText);
            }
            // For CITI bank Debit card
            else if (bankUrl.contains("https://www.citibank.co.in/acspage/cap_nsapi.so") && senderNo.contains("CITI") && (otpText.length() == 6 || otpText.length() == 8)) {
                removeWaitingFragment();
                stopTimerTask();
                ApproveOTPFragment approveFragment = new ApproveOTPFragment();
                FragmentTransaction transaction = manager.beginTransaction();
                transaction.add(R.id.otp_frame, approveFragment, "OTPApproveFrag");
                transaction.commit();
                approveFragment.setOtpText(otpText);
            }
            // For HDFC bank debit card and Credit Card
            else if (bankUrl.contains("https://netsafe.hdfcbank.com/ACSWeb/jsp/dynamicAuth.jsp?transType=payerAuth") && senderNo.contains("HDFC") && (otpText.length() == 6 || otpText.length() == 8)) {
                removeWaitingFragment();
                stopTimerTask();
                ApproveOTPFragment approveFragment = new ApproveOTPFragment();
                FragmentTransaction transaction = manager.beginTransaction();
                transaction.add(R.id.otp_frame, approveFragment, "OTPApproveFrag");
                transaction.commit();
                approveFragment.setOtpText(otpText);
            }
            // For HDFC Netbanking
            else if (bankUrl.contains("https://netbanking.hdfcbank.com/netbanking/entry") && senderNo.contains("HDFC") && (otpText.length() == 6 || otpText.length() == 8)) {
                removeWaitingFragment();
                stopTimerTask();
                ApproveOTPFragment approveFragment = new ApproveOTPFragment();
                FragmentTransaction transaction = manager.beginTransaction();
                transaction.add(R.id.otp_frame, approveFragment, "OTPApproveFrag");
                transaction.commit();
                approveFragment.setOtpText(otpText);
            }
            // For SBI Visa credit Card
            else if (bankUrl.contains("https://secure4.arcot.com/acspage/cap") && senderNo.contains("SBI") && (otpText.length() == 6 || otpText.length() == 8)) {
                removeWaitingFragment();
                stopTimerTask();
                ApproveOTPFragment approveFragment = new ApproveOTPFragment();
                FragmentTransaction transaction = manager.beginTransaction();
                transaction.add(R.id.otp_frame, approveFragment, "OTPApproveFrag");
                transaction.commit();
                approveFragment.setOtpText(otpText);
            } else if (bankUrl.contains("https://cardsecurity.enstage.com/ACSWeb/EnrollWeb/KotakBank/server/OtpServer") && senderNo.contains("KOTAK") && (otpText.length() == 6 || otpText.length() == 8)) {
                removeWaitingFragment();
                stopTimerTask();
                ApproveOTPFragment approveFragment = new ApproveOTPFragment();
                FragmentTransaction transaction = manager.beginTransaction();
                transaction.add(R.id.otp_frame, approveFragment, "OTPApproveFrag");
                transaction.commit();
                approveFragment.setOtpText(otpText);
            } else {
                removeApprovalFragment();
                stopTimerTask();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void removeApprovalFragment() {
        ApproveOTPFragment approveOTPFragment = (ApproveOTPFragment) manager.findFragmentByTag("OTPApproveFrag");
        if (approveOTPFragment != null) {
            FragmentTransaction transaction = manager.beginTransaction();
            transaction.remove(approveOTPFragment);
            transaction.commit();
        }
    }

    public void loadActionDialog() {

        try {
            actionDialog.show(getFragmentManager(), "ActionDialog");
            stopTimerTask();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    @Override
    protected void onResume() {
        super.onResume();
        Log.d("CCAvenueBack", "🔁 onResume() called (OTP + UPI check)"+hasReturnedFromUpi);
        if (hasReturnedFromUpi) {
            Log.d("CCAvenueBack", "📱 User returned from UPI app → skipping OTP re-register");
            hasReturnedFromUpi = false; // reset flag for next cycle
            return;
        }
        IntentFilter intentFilter = new IntentFilter("SmsMessage.intent.MAIN");
        mIntentReceiver = new BroadcastReceiver() {
            @TargetApi(Build.VERSION_CODES.KITKAT)
            @Override
            public void onReceive(Context context, Intent intent) {
                try {
                    removeApprovalFragment(); // remove any existing fragment

                    String msgText = intent.getStringExtra("get_otp");
                    if (msgText == null) return;

                    String[] parts = msgText.split("\\|");
                    if (parts.length < 2) return;

                    String otp = parts[0];
                    String senderNo = parts[1];

                    if (MyDeviceAPI >= Build.VERSION_CODES.KITKAT) {
                        loadApproveOTP(otp, senderNo);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(getApplicationContext(),
                            "Exception: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        };

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(mIntentReceiver, intentFilter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(mIntentReceiver, intentFilter);
        }

        Log.d("OTPReceiver", "✅ OTP BroadcastReceiver registered");
    }

//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//
//        if (requestCode == UPI_PAYMENT) {
//            Log.d("UPI", "↩ Returned from UPI App → resultCode=" + resultCode);
//            if (isFinalResponseSent) {
//                Log.w("UPI", "⚠️ Response already sent (maybe WebView handled it). Ignoring…");
//                return;
//            }
//            if (resultCode == RESULT_OK && data != null) {
//                String response = data.getStringExtra("response");
//                Log.d("UPI", "📄 Raw UPI Response → " + response);
//                if (response != null && response.toLowerCase().contains("success")) {
//                    sendFinalResponse("success");
//                } else {
//                    sendFinalResponse("failure");
//                }
//            } else {
//                Log.w("UPI", "❌ User backed out or no data returned → Treated as cancellation");
//                sendFinalResponse("cancelled");
//            }
//        }
//    }
//
//
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode != UPI_PAYMENT) return;
    Log.d("UPI", "↩ Returned from UPI App → resultCode=" + resultCode);
    if (isFinalResponseSent) {
        Log.w("UPI", "⚠️ Response already sent. Just finishing activity");
        return;
    }
    if (resultCode == RESULT_OK && data != null) {
        String response = data.getStringExtra("response");
        Log.d("UPI", "📄 Raw UPI Response → " + response);
//            if (isFinalResponseSent) {
//                Log.w("UPI", "⚠️ Response already sent. Just finishing activity");
//                return;
//            }
        if (response != null && response.toLowerCase().contains("success")) {
            sendFinalResponse("success");
        } else {
            sendFinalResponse("failure");
        }
    } else {
        Log.w("UPI", "❌ User cancelled UPI");
        sendFinalResponse("cancelled");
    }
}

    // -----------------------------------------------------
    //  SEND RESULT BACK TO FLUTTER
    // -----------------------------------------------------
//    private void sendFinalResponse(String status) {
//        synchronized (this) { // 👈 important
//            if (isFinalResponseSent) {
//                Log.w("RenderView", "⚠️ Final response already sent… ignoring");
//                return;
//            }
//            isFinalResponseSent = true;
//        }
//        try {
//            JSONObject response = new JSONObject();
//            response.put("status", status);
//            if (CcAvenuePlugin.channel != null) {
//                CcAvenuePlugin.channel.invokeMethod(
//                        "paymentResponse",
//                        response.toString()
//                );
//            }
//            finish(); // ✅ safe
//        } catch (Exception e) {
//            Log.e("RenderView", "Error sending final response", e);
//        }
//    }
//    private void sendFinalResponse(String status) {
//        synchronized (this) {
//            if (isFinalResponseSent) {
//                Log.w("RenderView", "⚠️ Final response already sent… ignoring");
//                return;
//            }
//            isFinalResponseSent = true;
//        }
//        runOnUiThread(() -> {
//            if (!isFinalResponseSent) {
//                Log.w("RenderView", "⚠️ sendFinalResponse skipped on UI thread; already sent");
//                return;
//            }
//            try {
//                JSONObject response = new JSONObject();
//                response.put("status", status);
//
//                if (CcAvenuePlugin.channel != null) {
//                    CcAvenuePlugin.channel.invokeMethod(
//                            "paymentResponse",
//                            response.toString()
//                    );
//                }
//
//                // ✅ SAFE FINISH
//                if (!isFinishing() && !isDestroyed()) {
//                    finish();
//                }
//
//            } catch (Exception e) {
//                Log.e("RenderView", "Error sending final response", e);
//            }
//        });
//    }

// -- Replace or add these methods in your WebViewActivity --

    @Override
    protected void onDestroy() {
        // cleanup to prevent crashes after navigation
        try {
            stopTimerTask();
        } catch (Exception ignored) {}

        try {
            if (mIntentReceiver != null) {
                unregisterReceiver(mIntentReceiver);
                mIntentReceiver = null;
            }
        } catch (IllegalArgumentException ignored) {}

        try {
            // Remove any fragments safely
            removeWaitingFragment();
            removeApprovalFragment();
            try {
                // if you're using native fragments:
                // getFragmentManager().beginTransaction().remove(actionDialog).commitAllowingStateLoss();
                // if support fragments, use getSupportFragmentManager() consistently
            } catch (Exception ignored) {}
        } catch (Exception ignored) {}

        try {
            if (myBrowser != null) {
                myBrowser.loadUrl("about:blank");
                myBrowser.stopLoading();
                myBrowser.setWebViewClient(null);
                // API >= 17
                try { myBrowser.removeJavascriptInterface("HTMLOUT"); } catch (Exception ignored) {}
                myBrowser.destroy();
                myBrowser = null;
            }
        } catch (Exception e) {
            Log.e("AnilWeb", "Error destroying WebView: " + e.getMessage(), e);
        }

        super.onDestroy();
    }

    private void safeDismissDialog() {
        try {
            if (actionDialog != null && actionDialog.isAdded()) {
                actionDialog.dismissAllowingStateLoss();
            }
        } catch (Exception ignored) {}
    }

    private void stopAllAsyncWorkBeforeFinish() {
        // stop Timer
        stopTimerTask();

        // remove fragments (use commitAllowingStateLoss if necessary)
        try {
            FragmentTransaction transaction = manager.beginTransaction();
            ApproveOTPFragment approve = (ApproveOTPFragment) manager.findFragmentByTag("OTPApproveFrag");
            if (approve != null) transaction.remove(approve);
            OtpFragment waiting = (OtpFragment) manager.findFragmentByTag("OTPWaitingFrag");
            if (waiting != null) transaction.remove(waiting);
            // if you used native fragments, use commitAllowingStateLoss()
            transaction.commitAllowingStateLoss();
        } catch (Exception e) {
            Log.w("AnilWeb", "Fragment cleanup failed: " + e.getMessage());
        }

        safeDismissDialog();
    }

    // Improved sendFinalResponse — stops async work, notifies Flutter then finishes safely
    private void sendFinalResponse(String status) {
        synchronized (this) {
            if (isFinalResponseSent) {
                Log.w("RenderView", "⚠️ Final response already sent… ignoring");
                return;
            }
            isFinalResponseSent = true;
        }

        // Ensure cleanup runs on UI thread
        new Handler(Looper.getMainLooper()).post(() -> {
            // Stop timers and async jobs immediately
            try {
                stopAllAsyncWorkBeforeFinish();
            } catch (Exception e) {
                Log.w("RenderView", "Cleanup before finish failed: " + e.getMessage());
            }
            try {
                JSONObject response = new JSONObject();
                response.put("status", status);
                if (CcAvenuePlugin.channel != null) {
                    try {
                        CcAvenuePlugin.channel.invokeMethod("paymentResponse", response.toString());
                    } catch (Exception e) {
                        Log.e("RenderView", "Channel invoke failed: " + e.getMessage(), e);
                    }
                } else {
                    Log.w("RenderView", "CcAvenuePlugin.channel is null");
                }
            } catch (Exception e) {
                Log.e("RenderView", "Error preparing final JSON: " + e.getMessage(), e);
            }

            // give Flutter a moment to receive the callback and navigate,
            // avoids races between Activity.finish() and Flutter UI updates
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    if (!isFinishing() && !isDestroyed()) {
                        // extra webview cleanup just before finish
                        try {
                            if (myBrowser != null) {
                                myBrowser.loadUrl("about:blank");
                                myBrowser.stopLoading();
                                myBrowser.setWebViewClient(null);
                                try { myBrowser.removeJavascriptInterface("HTMLOUT"); } catch (Exception ignored) {}
                                myBrowser.destroy();
                                myBrowser = null;
                            }
                        } catch (Exception e) {
                            Log.w("RenderView", "WebView cleanup before finish failed: " + e.getMessage());
                        }
                        finish();
                    }
                } catch (Exception e) {
                    Log.e("RenderView", "Error finishing activity: " + e.getMessage(), e);
                }
            }, 350); // 350ms delay; tune if needed
        });
    }
//    private void sendFinalResponse(String status) {
//        if (isFinalResponseSent) {
//            Log.w("RenderView", "⚠️ Final response already sent… ignoring");
//            return;
//        }
//        isFinalResponseSent = true;
//        try {
//            JSONObject response = new JSONObject();
//            response.put("status", status);
////            response.put("html", html);
//            //response.put("timestamp", System.currentTimeMillis());
//            if (CcAvenuePlugin.channel != null) {
//                CcAvenuePlugin.channel.invokeMethod("paymentResponse", response.toString());
//            }
//            finish();
//        } catch (Exception e) {
//            Log.e("RenderView", "Error sending final response: " + e.getMessage());
//        }
//    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            if (mIntentReceiver != null) {
                unregisterReceiver(mIntentReceiver);
                mIntentReceiver = null;
            }
        } catch (IllegalArgumentException ignored) {}
    }


    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }


    // On click of Approve button
    @TargetApi(Build.VERSION_CODES.KITKAT)
    @Override
    public void respond(String otpText) {
        String data = otpText;
        try {
            // For SBI and all the associates
            if (bankUrl.contains("https://acs.onlinesbi.com/sbi/")) {
                myBrowser.evaluateJavascript("javascript:document.getElementById('otp').value = '" + otpText + "'", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {

                    }
                });
            }
            // For Kotak Bank Debit card
            else if (bankUrl.contains("https://cardsecurity.enstage.com/ACSWeb/EnrollWeb/KotakBank")) {
                myBrowser.evaluateJavascript("javascript:document.getElementById('txtOtp').value = '" + otpText + "'", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {

                    }
                });
            }
            // For SBI Visa credit card
            else if (bankUrl.contains("https://secure4.arcot.com/acspage/cap")) {
                myBrowser.evaluateJavascript("javascript:document.getElementsByName('pin1')[0].value = '" + otpText + "'", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {

                    }
                });
            }
            // For SBI and associates banks Net Banking
            else if (bankUrl.contains("https://merchant.onlinesbi.com/merchant/smsenablehighsecurity.htm") || bankUrl.contains("https://merchant.onlinesbi.com/merchant/resendsmsotp.htm") || bankUrl.contains("https://m.onlinesbi.com/mmerchant/smsenablehighsecurity.htm")
                    || bankUrl.contains("https://merchant.onlinesbh.com/merchant/smsenablehighsecurity.htm") || bankUrl.contains("https://merchant.onlinesbh.com/merchant/resendsmsotp.htm")
                    || bankUrl.contains("https://merchant.sbbjonline.com/merchant/smsenablehighsecurity.htm") || bankUrl.contains("https://merchant.sbbjonline.com/merchant/resendsmsotp.htm")
                    || bankUrl.contains("https://merchant.onlinesbm.com/merchant/smsenablehighsecurity.htm") || bankUrl.contains("https://merchant.onlinesbm.com/merchant/resendsmsotp.htm")
                    || bankUrl.contains("https://merchant.onlinesbp.com/merchant/smsenablehighsecurity.htm") || bankUrl.contains("https://merchant.onlinesbp.com/merchant/resendsmsotp.htm")
                    || bankUrl.contains("https://merchant.sbtonline.in/merchant/smsenablehighsecurity.htm") || bankUrl.contains("https://merchant.sbtonline.in/merchant/resendsmsotp.htm")) {
                myBrowser.evaluateJavascript("javascript:document.getElementsByName('securityPassword')[0].value = '" + otpText + "'", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {

                    }
                });
            }
            // For ICICI credit card
            else if (bankUrl.contains("https://www.3dsecure.icicibank.com/ACSWeb/EnrollWeb/ICICIBank/server/OtpServer")) {
                myBrowser.evaluateJavascript("javascript:document.getElementById('txtAutoOtp').value = '" + otpText + "'", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {

                    }
                });
            }
            // For ICICI bank Debit card
            else if (bankUrl.contains("https://acs.icicibank.com/acspage/cap?")) {
                myBrowser.evaluateJavascript("javascript:document.getElementById('txtAutoOtp').value = '" + otpText + "'", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {

                    }
                });
            }
            // For Citi Bank debit card
            else if (bankUrl.contains("https://www.citibank.co.in/acspage/cap_nsapi.so")) {
                myBrowser.evaluateJavascript("javascript:document.getElementsByName('otp')[0].value = '" + otpText + "'", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {

                    }
                });
            }
            // For HDFC Debit card and Credit card
            else if (bankUrl.contains("https://netsafe.hdfcbank.com/ACSWeb/jsp/dynamicAuth.jsp?transType=payerAuth")) {
                myBrowser.evaluateJavascript("javascript:document.getElementById('txtOtpPassword').value = '" + otpText + "'", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {

                    }
                });
            }
            // HDFC Net Banking
            else if (bankUrl.contains("https://netbanking.hdfcbank.com/netbanking/entry")) {
                myBrowser.evaluateJavascript("javascript:document.getElementsByName('fldOtpToken')[0].value = '" + otpText + "'", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {

                    }
                });
            }
            // For Kotak Band visa Credit Card
            else if (bankUrl.contains("https://cardsecurity.enstage.com/ACSWeb/EnrollWeb/KotakBank/server/OtpServer")) {
                myBrowser.evaluateJavascript("javascript:document.getElementById('otpValue').value = '" + otpText + "'", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {

                    }
                });
            }
            // for CITI Bank Authenticate with option selection
            if (data.equals("password")) {
                myBrowser.evaluateJavascript("javascript:document.getElementById('uid_tb_r').click();", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {

                    }
                });
            }
            if (data.equals("smsOtp")) {
                myBrowser.evaluateJavascript("javascript:document.getElementById('otp_tb_r').click();", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {

                    }
                });
                loadWaitingFragment("cityBankAuthPage");
            }
            loadCounter++;
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @TargetApi(Build.VERSION_CODES.KITKAT)
    @Override
    public void actionSelected(String data) {
        try {
            if (data.equals("ResendOTP")) {
                stopTimerTask();
                removeWaitingFragment();
                if (bankUrl.contains("https://cardsecurity.enstage.com/ACSWeb/EnrollWeb/KotakBank")) {
                    myBrowser.evaluateJavascript("javascript:reSendOtp();", new ValueCallback<String>() {
                        @Override
                        public void onReceiveValue(String value) {

                        }
                    });
                }
                // For HDFC Credit and Debit Card
                else if (bankUrl.contains("https://netsafe.hdfcbank.com/ACSWeb/jsp/dynamicAuth.jsp?transType=payerAuth")) {
                    myBrowser.evaluateJavascript("javascript:generateOTP();", new ValueCallback<String>() {
                        @Override
                        public void onReceiveValue(String value) {

                        }
                    });
                }
                // SBI Visa Credit Card
                else if (bankUrl.contains("https://secure4.arcot.com/acspage/cap")) {
                    myBrowser.evaluateJavascript("javascript:OnSubmitHandlerResend();", new ValueCallback<String>() {
                        @Override
                        public void onReceiveValue(String value) {

                        }
                    });
                }
                // For Kotak Visa Credit Card
                else if (bankUrl.contains("https://cardsecurity.enstage.com/ACSWeb/EnrollWeb/KotakBank/server/OtpServer")) {
                    myBrowser.evaluateJavascript("javascript:doSendOTP();", new ValueCallback<String>() {
                        @Override
                        public void onReceiveValue(String value) {

                        }
                    });
                }
                // For ICICI Credit Card
                else if (bankUrl.contains("https://www.3dsecure.icicibank.com/ACSWeb/EnrollWeb/ICICIBank/server/OtpServer")) {
                    myBrowser.evaluateJavascript("javascript:resend_otp();", new ValueCallback<String>() {
                        @Override
                        public void onReceiveValue(String value) {
                        }
                    });
                } else {
                    myBrowser.evaluateJavascript("javascript:resendOTP();", new ValueCallback<String>() {
                        @Override
                        public void onReceiveValue(String value) {

                        }
                    });
                }
                //loadCounter=0;
            } else if (data.equals("EnterOTPManually")) {
                stopTimerTask();
                removeWaitingFragment();
            } else if (data.equals("Cancel")) {
                stopTimerTask();
                removeWaitingFragment();
            }
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "Action not available for this Payment Option !", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
    public void get_RSA_key(final String ac, final String od) {
        Log.i("AnilWeb", "Preparing RSA key request.");

        LoadingDialog.showLoadingDialog(WebViewActivity.this, "Loading...");
        Log.i("AnilWeb", "get_RSA_key called");

        StringRequest stringRequest = new StringRequest(Request.Method.POST, mainIntent.getStringExtra(AvenuesParams.RSA_KEY_URL),
                new Response.Listener<String>() {

                    @Override
                    public void onResponse(String response) {
                        vResponse = response;
                        if (vResponse.contains("!ERROR!")) {
                            show_alert(vResponse);
                            LoadingDialog.cancelLoading();
                        } else {
                            Log.i("AnilWeb", "RSA key response received.");
                            try {
                                JSONObject jsonObject = new JSONObject(response);
                                vResponse = jsonObject.getString("rsaKey");
                                Log.i("AnilWeb", "Extracted RSA key from response.");
                                vResponse = jsonObject.getString("rsaKey")
                                        .replaceAll("\\n", "")
                                        .replaceAll("\\r", "");
                                Log.i("AnilWeb", "Cleaned RSA key response.");
                                new RenderView().execute();
                            } catch (Exception e) {
                                Log.e("AnilWeb", "Failed to parse RSA Key: " + e.getMessage());
                                show_alert("Invalid RSA Key Response");
                                LoadingDialog.cancelLoading();
                            }
                        }

                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        LoadingDialog.cancelLoading();
                                                finish();

//                        Toast.makeText(WebViewActivity.this,error.toString(),Toast.LENGTH_LONG).show();
                    }
                }) {
            @Override
             protected  Map<String, String> getParams() {
                Map<String, String> params = new HashMap<String, String>();
                params.put(AvenuesParams.ACCESS_CODE, ac);
                params.put(AvenuesParams.ORDER_ID, od);
                return params;
            }
        };
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }

    String vResponse;


    public void show_alert(String msg) {
        AlertDialog alertDialog = new AlertDialog.Builder(
                WebViewActivity.this).create();


        alertDialog.setTitle("Error!!!");
        if (msg.contains("\n"))
            msg = msg.replaceAll("\\\n", "");

        alertDialog.setMessage(msg);


        alertDialog.setButton(Dialog.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                finish();
            }
        });


        alertDialog.show();
    }

}

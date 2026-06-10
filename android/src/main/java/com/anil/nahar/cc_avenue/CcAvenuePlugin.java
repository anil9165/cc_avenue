
package com.anil.nahar.cc_avenue;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;
import com.anil.nahar.cc_avenue.Framework.WebViewActivity;
import com.anil.nahar.cc_avenue.Utility.AvenuesParams;

import org.jetbrains.annotations.NotNull;

import io.flutter.embedding.engine.plugins.FlutterPlugin;
import io.flutter.embedding.engine.plugins.activity.ActivityAware;
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding;
import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;
import io.flutter.plugin.common.MethodChannel.MethodCallHandler;
import io.flutter.plugin.common.MethodChannel.Result;

/**
 * ✅ CcAvenuePlugin
 * Handles native CCAvenue WebView launch from Flutter
 */
public class CcAvenuePlugin implements FlutterPlugin, MethodCallHandler, ActivityAware {

    private static final String TAG = "CcAvenuePlugin";
    private Activity activity;
    public static MethodChannel channel;

    private String accessCode, merchantId, currencyType, amount,
            orderId, rsaKeyUrl, redirectUrl, cancelUrl, transUrl, language; // Added 'language'

    // Variables for billing/shipping data
    private String billingName, billingAddress, billingCity, billingState, billingZip, billingCountry, billingTel, billingEmail;
    private String deliveryName, deliveryAddress, deliveryCity, deliveryState, deliveryZip, deliveryCountry, deliveryTel;

    @Override
    public void onAttachedToEngine(@NonNull FlutterPluginBinding flutterPluginBinding) {
        Log.d(TAG, "onAttachedToEngine called");
        channel = new MethodChannel(flutterPluginBinding.getBinaryMessenger(), "cc_avenue");
        channel.setMethodCallHandler(this);
    }

    @Override
    public void onDetachedFromEngine(@NonNull FlutterPluginBinding binding) {
        Log.d(TAG, "onDetachedFromEngine called");
        channel.setMethodCallHandler(null);
    }

    @Override
    public void onMethodCall(@NonNull MethodCall call, @NonNull Result result) {
        Log.d(TAG, "onMethodCall: " + call.method);
        Log.d(TAG, "onMethodCall: " + android.os.Build.VERSION.RELEASE);

        if (call.method.equals("getPlatformVersion")) {
            result.success("Android " + android.os.Build.VERSION.RELEASE);
        } else if (call.method.equals("CC_Avenue")) {
            transUrl = call.argument("transUrl");
            rsaKeyUrl = call.argument("rsaKeyUrl");
            accessCode = call.argument("accessCode");
            merchantId = call.argument("merchantId");
            orderId = call.argument("orderId");
            currencyType = call.argument("currencyType");
            amount = call.argument("amount");
            cancelUrl = call.argument("cancelUrl");
            redirectUrl = call.argument("redirectUrl");
             language = call.argument("language");
            if (language == null || language.isEmpty()) {
                language = "EN";
            }
            billingName = call.argument(AvenuesParams.BILLING_NAME);
            billingAddress = call.argument(AvenuesParams.BILLING_ADDRESS);
            billingCity = call.argument(AvenuesParams.BILLING_CITY);
            billingState = call.argument(AvenuesParams.BILLING_STATE);
            billingZip = call.argument(AvenuesParams.BILLING_ZIP);
            billingCountry = call.argument(AvenuesParams.BILLING_COUNTRY);
            billingTel = call.argument(AvenuesParams.BILLING_TEL);
            billingEmail = call.argument(AvenuesParams.BILLING_EMAIL);
            deliveryName = call.argument(AvenuesParams.DELIVERY_NAME);
            deliveryAddress = call.argument(AvenuesParams.DELIVERY_ADDRESS);
            deliveryCity = call.argument(AvenuesParams.DELIVERY_CITY);
            deliveryState = call.argument(AvenuesParams.DELIVERY_STATE);
            deliveryZip = call.argument(AvenuesParams.DELIVERY_ZIP);
            deliveryCountry = call.argument(AvenuesParams.DELIVERY_COUNTRY);
            deliveryTel = call.argument(AvenuesParams.DELIVERY_TEL);
            Log.d(TAG, "Initializing payment with orderId=" + orderId + ", amount=" + amount);
            Log.d(TAG, "Initializing payment with language=" + language);
            if (activity != null) {
                cCAvenueInit();
                result.success("Payment initialized");
            } else {
                Log.e(TAG, "Activity is null — cannot start WebViewActivity");
                result.error("NO_ACTIVITY", "Activity is not attached", null);
            }
        } else {
            result.notImplemented();
        }
    }

    private void cCAvenueInit() {
        Log.d(TAG, "Launching WebViewActivity...");
        Intent intent = new Intent(activity, WebViewActivity.class);

        // Add core parameters
        intent.putExtra(AvenuesParams.ACCESS_CODE, accessCode);
        intent.putExtra(AvenuesParams.MERCHANT_ID, merchantId);
        intent.putExtra(AvenuesParams.ORDER_ID, orderId);
        intent.putExtra(AvenuesParams.CURRENCY, currencyType);
        intent.putExtra(AvenuesParams.AMOUNT, amount);
        intent.putExtra(AvenuesParams.REDIRECT_URL, redirectUrl);
        intent.putExtra(AvenuesParams.CANCEL_URL, cancelUrl);
        intent.putExtra(AvenuesParams.RSA_KEY_URL, rsaKeyUrl);
        intent.putExtra(AvenuesParams.TRANS_URL, transUrl);
        if (language != null) {
            intent.putExtra(AvenuesParams.LANGUAGE, language);
        }
        if (billingName != null) intent.putExtra(AvenuesParams.BILLING_NAME, billingName);
        if (billingAddress != null) intent.putExtra(AvenuesParams.BILLING_ADDRESS, billingAddress);
        if (billingCity != null) intent.putExtra(AvenuesParams.BILLING_CITY, billingCity);
        if (billingState != null) intent.putExtra(AvenuesParams.BILLING_STATE, billingState);
        if (billingZip != null) intent.putExtra(AvenuesParams.BILLING_ZIP, billingZip);
        if (billingCountry != null) intent.putExtra(AvenuesParams.BILLING_COUNTRY, billingCountry);
        if (billingTel != null) intent.putExtra(AvenuesParams.BILLING_TEL, billingTel);
        if (billingEmail != null) intent.putExtra(AvenuesParams.BILLING_EMAIL, billingEmail);
        if (deliveryName != null) intent.putExtra(AvenuesParams.DELIVERY_NAME, deliveryName);
        if (deliveryAddress != null) intent.putExtra(AvenuesParams.DELIVERY_ADDRESS, deliveryAddress);
        if (deliveryCity != null) intent.putExtra(AvenuesParams.DELIVERY_CITY, deliveryCity);
        if (deliveryState != null) intent.putExtra(AvenuesParams.DELIVERY_STATE, deliveryState);
        if (deliveryZip != null) intent.putExtra(AvenuesParams.DELIVERY_ZIP, deliveryZip);
        if (deliveryCountry != null) intent.putExtra(AvenuesParams.DELIVERY_COUNTRY, deliveryCountry);
        if (deliveryTel != null) intent.putExtra(AvenuesParams.DELIVERY_TEL, deliveryTel);
        Log.d(TAG, "Launching WebViewActivity..."+intent);
        activity.startActivity(intent);
    }
    // Handle activity lifecycle (methods remain unchanged)
    @Override
    public void onAttachedToActivity(@NonNull @NotNull ActivityPluginBinding binding) {
        this.activity = binding.getActivity();
        Log.d(TAG, "onAttachedToActivity: " + activity);
    }

    @Override
    public void onDetachedFromActivityForConfigChanges() {
        Log.d(TAG, "onDetachedFromActivityForConfigChanges");
        this.activity = null;
    }

    @Override
    public void onReattachedToActivityForConfigChanges(@NonNull @NotNull ActivityPluginBinding binding) {
        this.activity = binding.getActivity();
        Log.d(TAG, "onReattachedToActivityForConfigChanges: " + activity);
    }

    @Override
    public void onDetachedFromActivity() {
        Log.d(TAG, "onDetachedFromActivity");
        this.activity = null;
    }
}


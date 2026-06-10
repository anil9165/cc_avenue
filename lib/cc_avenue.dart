import 'dart:async';
import 'dart:convert';

import 'package:flutter/services.dart';

class CcAvenueParams {
  static const String billingName = 'billing_name';
  static const String billingAddress = 'billing_address';
  static const String billingCity = 'billing_city';
  static const String billingState = 'billing_state';
  static const String billingZip = 'billing_zip';
  static const String billingCountry = 'billing_country';
  static const String billingTel = 'billing_tel';
  static const String billingEmail = 'billing_email';
  static const String deliveryName = 'delivery_name';
  static const String deliveryAddress = 'delivery_address';
  static const String deliveryCity = 'delivery_city';
  static const String deliveryState = 'delivery_state';
  static const String deliveryZip = 'delivery_zip';
  static const String deliveryCountry = 'delivery_country';
  static const String deliveryTel = 'delivery_tel';
  static const String language = 'language';
}

class CcAvenuePaymentResult {
  const CcAvenuePaymentResult({
    required this.status,
    this.raw,
    this.data = const <String, dynamic>{},
  });

  final String status;
  final String? raw;
  final Map<String, dynamic> data;

  bool get isSuccess => status == 'success';
  bool get isFailure => status == 'failure';
  bool get isCancelled => status == 'cancelled';
  bool get isUnknown => status == 'unknown';

  factory CcAvenuePaymentResult.fromNative(dynamic value) {
    if (value is Map) {
      final data = Map<String, dynamic>.from(value);
      return CcAvenuePaymentResult(
        status: _normalizeStatus(data['status']?.toString()),
        data: data,
      );
    }

    if (value is String) {
      try {
        final decoded = jsonDecode(value);
        if (decoded is Map) {
          final data = Map<String, dynamic>.from(decoded);
          return CcAvenuePaymentResult(
            status: _normalizeStatus(data['status']?.toString()),
            raw: value,
            data: data,
          );
        }
      } catch (_) {
        // Some integrations return a plain status string.
      }

      return CcAvenuePaymentResult(status: _normalizeStatus(value), raw: value);
    }

    return CcAvenuePaymentResult(status: 'unknown', raw: value?.toString());
  }

  static String _normalizeStatus(String? status) {
    final value = status?.trim().toLowerCase();
    if (value == null || value.isEmpty) {
      return 'unknown';
    }
    if (value == 'success') {
      return 'success';
    }
    if (value == 'failure' || value == 'failed') {
      return 'failure';
    }
    if (value == 'cancelled' || value == 'canceled' || value == 'cancel') {
      return 'cancelled';
    }
    if (value == 'aborted' || value == 'timeout' || value == 'timedout') {
      return 'cancelled';
    }
    return 'unknown';
  }
}

class CcAvenue {
  static const MethodChannel _channel = MethodChannel('cc_avenue');
  static final StreamController<CcAvenuePaymentResult> _paymentController =
      StreamController<CcAvenuePaymentResult>.broadcast();

  static bool _handlerAttached = false;

  static Stream<CcAvenuePaymentResult> get paymentStream {
    _attachHandler();
    return _paymentController.stream;
  }

  static Future<String?> get platformVersion async {
    _attachHandler();
    final String? version = await _channel.invokeMethod('getPlatformVersion');
    return version;
  }

  static Future<void> initPayment({
    required String transUrl,
    required String rsaKeyUrl,
    required String accessCode,
    required String merchantId,
    required String orderId,
    required String currencyType,
    required String amount,
    required String cancelUrl,
    required String redirectUrl,
    Map<String, String>? billingData,
    Map<String, String>? shippingData,
    String language = 'EN',
  }) async {
    _attachHandler();

    _validateUrl(transUrl, 'transUrl');
    _validateUrl(rsaKeyUrl, 'rsaKeyUrl');
    _validateUrl(cancelUrl, 'cancelUrl');
    _validateUrl(redirectUrl, 'redirectUrl');
    _validateRequired(accessCode, 'accessCode');
    _validateRequired(merchantId, 'merchantId');
    _validateRequired(orderId, 'orderId');
    _validateRequired(currencyType, 'currencyType');
    _validateAmount(amount);

    final params = <String, dynamic>{
      'transUrl': transUrl.trim(),
      'rsaKeyUrl': rsaKeyUrl.trim(),
      'accessCode': accessCode.trim(),
      'merchantId': merchantId.trim(),
      'orderId': orderId.trim(),
      'currencyType': currencyType.trim(),
      'amount': amount.trim(),
      'cancelUrl': cancelUrl.trim(),
      'redirectUrl': redirectUrl.trim(),
      CcAvenueParams.language: language.trim().isEmpty ? 'EN' : language.trim(),
      ...?billingData,
      ...?shippingData,
    };

    await _channel.invokeMethod<void>('CC_Avenue', params);
  }

  @Deprecated('Use initPayment instead. This method is kept for compatibility.')
  static Future<void> cCAvenueInit({
    required String transUrl,
    required String rsaKeyUrl,
    required String accessCode,
    required String merchantId,
    required String orderId,
    required String currencyType,
    required String amount,
    required String cancelUrl,
    required String redirectUrl,
    Map<String, String>? billingData,
    Map<String, String>? shippingData,
    String? billing_name,
    String? billing_address,
    String? billing_city,
    String? billing_state,
    String? billing_zip,
    String? billing_country,
    String? billing_tel,
    String? billing_email,
    String? delivery_name,
    String? delivery_address,
    String? delivery_city,
    String? delivery_state,
    String? delivery_zip,
    String? delivery_country,
    String? delivery_tel,
    String? language,
  }) async {
    final billing = <String, String>{
      if (billing_name != null) CcAvenueParams.billingName: billing_name,
      if (billing_address != null)
        CcAvenueParams.billingAddress: billing_address,
      if (billing_city != null) CcAvenueParams.billingCity: billing_city,
      if (billing_state != null) CcAvenueParams.billingState: billing_state,
      if (billing_zip != null) CcAvenueParams.billingZip: billing_zip,
      if (billing_country != null)
        CcAvenueParams.billingCountry: billing_country,
      if (billing_tel != null) CcAvenueParams.billingTel: billing_tel,
      if (billing_email != null) CcAvenueParams.billingEmail: billing_email,
      ...?billingData,
    };

    final shipping = <String, String>{
      if (delivery_name != null) CcAvenueParams.deliveryName: delivery_name,
      if (delivery_address != null)
        CcAvenueParams.deliveryAddress: delivery_address,
      if (delivery_city != null) CcAvenueParams.deliveryCity: delivery_city,
      if (delivery_state != null) CcAvenueParams.deliveryState: delivery_state,
      if (delivery_zip != null) CcAvenueParams.deliveryZip: delivery_zip,
      if (delivery_country != null)
        CcAvenueParams.deliveryCountry: delivery_country,
      if (delivery_tel != null) CcAvenueParams.deliveryTel: delivery_tel,
      ...?shippingData,
    };

    await initPayment(
      transUrl: transUrl,
      rsaKeyUrl: rsaKeyUrl,
      accessCode: accessCode,
      merchantId: merchantId,
      orderId: orderId,
      currencyType: currencyType,
      amount: amount,
      cancelUrl: cancelUrl,
      redirectUrl: redirectUrl,
      billingData: billing,
      shippingData: shipping,
      language: language ?? 'EN',
    );
  }

  static void _attachHandler() {
    if (_handlerAttached) {
      return;
    }

    _channel.setMethodCallHandler((call) async {
      if (call.method == 'paymentResponse') {
        _paymentController
            .add(CcAvenuePaymentResult.fromNative(call.arguments));
      }
    });
    _handlerAttached = true;
  }

  static void _validateRequired(String value, String name) {
    if (value.trim().isEmpty) {
      throw ArgumentError.value(value, name, 'must not be empty');
    }
  }

  static void _validateAmount(String value) {
    final amount = double.tryParse(value.trim());
    if (amount == null || amount <= 0) {
      throw ArgumentError.value(value, 'amount', 'must be a positive number');
    }
  }

  static void _validateUrl(String value, String name) {
    final uri = Uri.tryParse(value.trim());
    if (uri == null ||
        uri.host.isEmpty ||
        (uri.scheme != 'https' && uri.scheme != 'http')) {
      throw ArgumentError.value(value, name, 'must be a valid http/https URL');
    }
  }
}

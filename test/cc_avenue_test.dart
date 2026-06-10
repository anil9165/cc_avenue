import 'dart:async';

import 'package:cc_avenue/cc_avenue.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  const channel = MethodChannel('cc_avenue');
  final binding = TestWidgetsFlutterBinding.ensureInitialized();
  final methodCalls = <MethodCall>[];

  setUp(() {
    methodCalls.clear();
    binding.defaultBinaryMessenger.setMockMethodCallHandler(
      channel,
      (methodCall) async {
        methodCalls.add(methodCall);
        if (methodCall.method == 'getPlatformVersion') {
          return 'Android 15';
        }
        return null;
      },
    );
  });

  tearDown(() {
    binding.defaultBinaryMessenger.setMockMethodCallHandler(channel, null);
  });

  test('getPlatformVersion returns native platform version', () async {
    expect(await CcAvenue.platformVersion, 'Android 15');
  });

  test('initPayment sends sanitized payment parameters to native Android',
      () async {
    await CcAvenue.initPayment(
      transUrl: ' https://test.ccavenue.com/transaction/initTrans ',
      rsaKeyUrl: ' https://example.com/rsa-key ',
      accessCode: ' TEST_ACCESS ',
      merchantId: ' TEST_MERCHANT ',
      orderId: ' ORDER123 ',
      currencyType: ' INR ',
      amount: ' 10.00 ',
      cancelUrl: ' https://example.com/cancel ',
      redirectUrl: ' https://example.com/success ',
      billingData: const {
        CcAvenueParams.billingName: 'Test User',
        CcAvenueParams.billingEmail: 'test@example.com',
      },
      shippingData: const {
        CcAvenueParams.deliveryTel: '9876543210',
      },
    );

    expect(methodCalls, hasLength(1));
    expect(methodCalls.single.method, 'CC_Avenue');

    final args = Map<String, dynamic>.from(methodCalls.single.arguments as Map);
    expect(args['transUrl'], 'https://test.ccavenue.com/transaction/initTrans');
    expect(args['rsaKeyUrl'], 'https://example.com/rsa-key');
    expect(args['accessCode'], 'TEST_ACCESS');
    expect(args['merchantId'], 'TEST_MERCHANT');
    expect(args['orderId'], 'ORDER123');
    expect(args['currencyType'], 'INR');
    expect(args['amount'], '10.00');
    expect(args['cancelUrl'], 'https://example.com/cancel');
    expect(args['redirectUrl'], 'https://example.com/success');
    expect(args[CcAvenueParams.language], 'EN');
    expect(args[CcAvenueParams.billingName], 'Test User');
    expect(args[CcAvenueParams.billingEmail], 'test@example.com');
    expect(args[CcAvenueParams.deliveryTel], '9876543210');
  });

  test('initPayment rejects invalid payment input before native launch',
      () async {
    Future<void> initWith({
      String transUrl = 'https://test.ccavenue.com/transaction/initTrans',
      String rsaKeyUrl = 'https://example.com/rsa-key',
      String accessCode = 'TEST_ACCESS',
      String merchantId = 'TEST_MERCHANT',
      String orderId = 'ORDER123',
      String currencyType = 'INR',
      String amount = '10.00',
      String cancelUrl = 'https://example.com/cancel',
      String redirectUrl = 'https://example.com/success',
    }) {
      return CcAvenue.initPayment(
        transUrl: transUrl,
        rsaKeyUrl: rsaKeyUrl,
        accessCode: accessCode,
        merchantId: merchantId,
        orderId: orderId,
        currencyType: currencyType,
        amount: amount,
        cancelUrl: cancelUrl,
        redirectUrl: redirectUrl,
      );
    }

    expect(() => initWith(accessCode: ' '), throwsArgumentError);
    expect(() => initWith(orderId: ''), throwsArgumentError);
    expect(() => initWith(amount: '0'), throwsArgumentError);
    expect(() => initWith(amount: '-1'), throwsArgumentError);
    expect(() => initWith(amount: 'abc'), throwsArgumentError);
    expect(() => initWith(transUrl: 'not-a-url'), throwsArgumentError);
    expect(() => initWith(rsaKeyUrl: 'ftp://example.com/key'),
        throwsArgumentError);
    expect(methodCalls, isEmpty);
  });

  test('initPayment propagates native platform errors', () async {
    binding.defaultBinaryMessenger.setMockMethodCallHandler(
      channel,
      (methodCall) async {
        throw PlatformException(
          code: 'NO_ACTIVITY',
          message: 'Activity is not attached',
        );
      },
    );

    await expectLater(
      CcAvenue.initPayment(
        transUrl: 'https://test.ccavenue.com/transaction/initTrans',
        rsaKeyUrl: 'https://example.com/rsa-key',
        accessCode: 'TEST_ACCESS',
        merchantId: 'TEST_MERCHANT',
        orderId: 'ORDER123',
        currencyType: 'INR',
        amount: '10.00',
        cancelUrl: 'https://example.com/cancel',
        redirectUrl: 'https://example.com/success',
      ),
      throwsA(isA<PlatformException>()),
    );
  });

  test('cCAvenueInit remains backward compatible', () async {
    await CcAvenue.cCAvenueInit(
      transUrl: 'https://test.ccavenue.com/transaction/initTrans',
      rsaKeyUrl: 'https://example.com/rsa-key',
      accessCode: 'TEST_ACCESS',
      merchantId: 'TEST_MERCHANT',
      orderId: 'ORDER123',
      currencyType: 'INR',
      amount: '10.00',
      cancelUrl: 'https://example.com/cancel',
      redirectUrl: 'https://example.com/success',
      billing_name: 'Old API User',
      billing_email: 'old@example.com',
      delivery_tel: '9876543210',
    );

    final args = Map<String, dynamic>.from(methodCalls.single.arguments as Map);
    expect(args[CcAvenueParams.billingName], 'Old API User');
    expect(args[CcAvenueParams.billingEmail], 'old@example.com');
    expect(args[CcAvenueParams.deliveryTel], '9876543210');
  });

  test('paymentStream handles success/failure/cancelled/unknown responses',
      () async {
    final results = <CcAvenuePaymentResult>[];
    final subscription = CcAvenue.paymentStream.listen(results.add);

    await _sendNativePaymentResponse(
      binding,
      channel,
      '{"status":"success","order_id":"ORDER123"}',
    );
    await _sendNativePaymentResponse(binding, channel, {'status': 'failure'});
    await _sendNativePaymentResponse(binding, channel, {'status': 'aborted'});
    await _sendNativePaymentResponse(binding, channel, {'status': 'pending'});
    await _sendNativePaymentResponse(binding, channel, 'bad-json');
    await _sendNativePaymentResponse(binding, channel, {'status': 'failed'});
    await _sendNativePaymentResponse(binding, channel, {'status': 'canceled'});
    await _sendNativePaymentResponse(binding, channel, {'status': 'timeout'});
    await _sendNativePaymentResponse(binding, channel, <String, dynamic>{});

    await pumpEventQueue();
    await subscription.cancel();

    expect(results.map((result) => result.status), [
      'success',
      'failure',
      'cancelled',
      'unknown',
      'unknown',
      'failure',
      'cancelled',
      'cancelled',
      'unknown',
    ]);
    expect(results.first.isSuccess, isTrue);
    expect(results[1].isFailure, isTrue);
    expect(results[2].isCancelled, isTrue);
    expect(results[3].isUnknown, isTrue);
    expect(results.first.data['order_id'], 'ORDER123');
  });
}

Future<void> _sendNativePaymentResponse(
  TestWidgetsFlutterBinding binding,
  MethodChannel channel,
  Object? arguments,
) {
  final completer = Completer<void>();
  binding.defaultBinaryMessenger.handlePlatformMessage(
    channel.name,
    channel.codec.encodeMethodCall(MethodCall('paymentResponse', arguments)),
    (_) => completer.complete(),
  );
  return completer.future;
}

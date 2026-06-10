import 'dart:async';

import 'package:cc_avenue/cc_avenue.dart';
import 'package:flutter/material.dart';

void main() {
  runApp(const CcAvenueExampleApp());
}

class CcAvenueExampleApp extends StatelessWidget {
  const CcAvenueExampleApp({super.key});

  @override
  Widget build(BuildContext context) {
    return const MaterialApp(
      home: PaymentExamplePage(),
    );
  }
}

class PaymentExamplePage extends StatefulWidget {
  const PaymentExamplePage({super.key});

  @override
  State<PaymentExamplePage> createState() => _PaymentExamplePageState();
}

class _PaymentExamplePageState extends State<PaymentExamplePage> {
  StreamSubscription<CcAvenuePaymentResult>? _subscription;
  String _status = 'Waiting';

  @override
  void initState() {
    super.initState();
    _subscription = CcAvenue.paymentStream.listen((result) {
      setState(() {
        _status = result.status;
      });
    });
  }

  @override
  void dispose() {
    _subscription?.cancel();
    super.dispose();
  }

  Future<void> _startPayment() async {
    await CcAvenue.initPayment(
      transUrl: 'https://test.ccavenue.com/transaction/initTrans',
      rsaKeyUrl: 'https://your-domain.com/ccavenue/rsa-key',
      accessCode: 'YOUR_ACCESS_CODE',
      merchantId: 'YOUR_MERCHANT_ID',
      orderId: 'ORDER123',
      currencyType: 'INR',
      amount: '10.00',
      cancelUrl: 'https://your-domain.com/payment/cancel',
      redirectUrl: 'https://your-domain.com/payment/success',
      billingData: const {
        CcAvenueParams.billingName: 'John Doe',
        CcAvenueParams.billingEmail: 'john@example.com',
        CcAvenueParams.billingTel: '9876543210',
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('CCAvenue Example')),
      body: Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text('Payment status: $_status'),
            const SizedBox(height: 16),
            ElevatedButton(
              onPressed: _startPayment,
              child: const Text('Start test payment'),
            ),
          ],
        ),
      ),
    );
  }
}

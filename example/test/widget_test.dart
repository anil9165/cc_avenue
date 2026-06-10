import 'package:flutter_test/flutter_test.dart';

import 'package:cc_avenue_example/main.dart';

void main() {
  testWidgets('shows payment example controls', (tester) async {
    await tester.pumpWidget(const CcAvenueExampleApp());

    expect(find.text('CCAvenue Example'), findsOneWidget);
    expect(find.text('Payment status: Waiting'), findsOneWidget);
    expect(find.text('Start test payment'), findsOneWidget);
  });
}

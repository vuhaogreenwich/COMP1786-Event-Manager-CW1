import 'package:flutter_test/flutter_test.dart';

import 'package:event_manager_user/main.dart';

void main() {
  testWidgets('EventManagerApp builds smoke test', (WidgetTester tester) async {
    await tester.pumpWidget(const EventManagerApp());
    await tester.pump();

    expect(find.text('Explore Events'), findsOneWidget);
  });
}
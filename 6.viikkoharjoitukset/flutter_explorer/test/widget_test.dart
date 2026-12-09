import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:flutter_explorer/main.dart';

void main() {
  testWidgets('Weather Card updates city on search', (WidgetTester tester) async {
    await tester.pumpWidget(const WeatherApp());

    // Verify initial city is Helsinki
    expect(find.text('Helsinki'), findsOneWidget);

    // Enter 'Tampere' into the TextField
    await tester.enterText(find.byType(TextField), 'Tampere');
    await tester.tap(find.byType(FilledButton));
    await tester.pump();

    // Verify city changed to Tampere
    expect(find.text('Tampere'), findsOneWidget);
  });
}

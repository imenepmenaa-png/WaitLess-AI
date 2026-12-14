import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:frontend/screens/home_screen.dart';
import 'package:frontend/screens/my_queue_screen.dart';
import 'package:frontend/screens/smart_visit_screen.dart';
import 'package:frontend/services/api_client.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:material_ui/material_ui.dart';
import 'package:shared_preferences/shared_preferences.dart';

// Réponses du faux backend, par chemin
const _ticket = {
  'numero': 'TCK-TEST',
  'statut': 'WAITING',
  'heureCreation': '2026-01-05T09:00:00',
  'service': {'idService': 's1', 'nomService': 'Carte grise'},
};
const _responses = <String, Object>{
  '/api/users/me': {'nomComplet': 'Sami Test'},
  '/api/notifications': [],
  '/api/tickets/my': [_ticket],
  '/api/tickets/TCK-TEST': _ticket,
  '/api/queue/TCK-TEST': {
    'statut': 'WAITING',
    'personnesDevant': 2,
    'tempsAttenteEstimee': 10,
    'guichet': 'G2',
    'sourceEstimation': 'SIMPLE',
  },
  '/api/services': [
    {'idService': 's1', 'nomService': 'Carte grise'},
  ],
  '/api/smart-visit/s1': {
    'affluence': 'MOYENNE',
    'personnesEnAttente': 4,
    'guichetsOuverts': 1,
    'tempsAttenteEstime': 18,
    'source': 'IA',
    'conseil': 'Meilleur moment : demain vers 9 h',
  },
  '/api/queue/TCK-TEST/parcours': [
    {'ordre': 1, 'guichet': 'G1', 'statut': 'COMPLETED'},
    {'ordre': 2, 'guichet': 'G2', 'statut': 'WAITING'},
  ],
};

Future<void> _show(WidgetTester tester, Widget screen) async {
  // Taille d'un téléphone
  tester.view.physicalSize = const Size(480, 1400);
  tester.view.devicePixelRatio = 1;
  addTearDown(tester.view.reset);
  await tester.pumpWidget(MaterialApp(home: screen));
  await tester.pumpAndSettle();
}

// Ferme l'écran : arrête les minuteries du polling
Future<void> _close(WidgetTester tester) =>
    tester.pumpWidget(const SizedBox());

void main() {
  setUp(() {
    SharedPreferences.setMockInitialValues({});
    ApiClient.client = MockClient((request) async {
      final body = _responses[request.url.path];
      return http.Response(jsonEncode(body), body == null ? 404 : 200);
    });
  });

  testWidgets('home greets the client and shows the current ticket',
      (tester) async {
    await _show(tester, const HomeScreen());

    expect(find.text('Bonjour Sami'), findsOneWidget);
    expect(find.text('TCK-TEST'), findsOneWidget);
    expect(find.text('≈ 10 min'), findsOneWidget);
    await _close(tester);
  });

  testWidgets('tracking shows the transfer and allows cancelling',
      (tester) async {
    await _show(tester, const MyQueueScreen());

    expect(find.text('Guichet G1'), findsOneWidget);
    expect(find.text('Transfert · En attente'), findsOneWidget);
    expect(find.text('Annuler le ticket'), findsOneWidget);
    await _close(tester);
  });

  testWidgets('smart visit shows the crowd, the estimate and the advice',
      (tester) async {
    await _show(tester, const SmartVisitScreen());
    await tester.tap(find.text('Choisissez un service'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Carte grise').last);
    await tester.pumpAndSettle();
    await tester.tap(find.text('Analyser ma visite'));
    await tester.pumpAndSettle();

    expect(find.text('Affluence moyenne'), findsOneWidget);
    expect(find.text('≈ 18 min'), findsOneWidget);
    expect(find.text('estimé par l’IA'), findsOneWidget);
    expect(find.text('Meilleur moment : demain vers 9 h'), findsOneWidget);
  });

  testWidgets('an unreachable server shows an error and a retry button',
      (tester) async {
    ApiClient.client = MockClient((request) async => throw Exception('down'));
    await _show(tester, const MyQueueScreen());

    expect(find.textContaining('Serveur injoignable'), findsOneWidget);
    expect(find.text('Réessayer'), findsOneWidget);
    await _close(tester);
  });
}

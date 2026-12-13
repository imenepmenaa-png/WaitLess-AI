import 'package:flutter_test/flutter_test.dart';
import 'package:frontend/main.dart';
import 'package:frontend/services/api_client.dart';
import 'package:frontend/services/auth_service.dart';
import 'package:frontend/services/session.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:shared_preferences/shared_preferences.dart';

// Le backend est remplacé par un faux client HTTP
void answer(int status, String body) {
  ApiClient.client = MockClient((request) async => http.Response(body, status));
}

void main() {
  setUp(() => SharedPreferences.setMockInitialValues({}));

  testWidgets('app starts on the login screen', (tester) async {
    await tester.pumpWidget(const WaitLessApp());
    await tester.pumpAndSettle();

    expect(find.text('Welcome back!'), findsOneWidget);
  });

  test('a client gets a session', () async {
    answer(200, '{"token":"jwt","type":"CLIENT"}');
    await AuthService.login('client@example.test', 'secret1');
    expect(await Session.token(), 'jwt');
  });

  test('an agent or admin is refused', () async {
    for (final role in ['AGENT', 'ADMIN']) {
      answer(200, '{"token":"jwt","type":"$role"}');
      await expectLater(AuthService.login('a@example.test', 'secret1'),
          throwsA(isA<ApiException>()));
      expect(await Session.token(), isNull);
    }
  });

  test('an expired token closes the session', () async {
    await Session.save('old');
    answer(401, '{"message":"Authentication required"}');
    expect(await AuthService.hasSession(), isFalse);
    expect(await Session.token(), isNull);
  });
}

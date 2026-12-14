import 'dart:convert';

import 'package:http/http.dart' as http;

import '../config.dart';
import 'session.dart';

/// Erreur à afficher à l'utilisateur. status vaut null si le serveur est injoignable.
class ApiException implements Exception {
  ApiException(this.message, [this.status]);

  final String message;
  final int? status;

  @override
  String toString() => message;
}

/// Point de passage unique vers le backend : JWT, JSON et erreurs.
class ApiClient {
  /// Remplacé par un faux client dans les tests.
  static http.Client client = http.Client();

  /// Appelé quand le serveur refuse le jeton (expiré ou compte désactivé).
  static void Function()? onSessionExpired;

  static Future<dynamic> get(String path) => _send('GET', path);

  static Future<dynamic> post(String path, [Object? body]) =>
      _send('POST', path, body);

  static Future<dynamic> put(String path, [Object? body]) =>
      _send('PUT', path, body);

  static Future<dynamic> _send(String method, String path, [Object? body]) async {
    final token = await Session.token();
    final request = http.Request(method, Uri.parse('$apiBaseUrl$path'));
    request.headers['Content-Type'] = 'application/json';
    // Les routes /api/auth sont publiques : un ancien jeton n'y sert à rien
    final authenticated = token != null && !path.startsWith('/api/auth/');
    if (authenticated) {
      request.headers['Authorization'] = 'Bearer $token';
    }
    if (body != null) {
      request.body = jsonEncode(body);
    }

    final http.Response response;
    try {
      final streamed = await client.send(request).timeout(
            const Duration(seconds: 15),
          );
      response = await http.Response.fromStream(streamed);
    } catch (_) {
      throw ApiException('Serveur injoignable. Vérifiez votre connexion.');
    }

    final data = _decode(response);
    if (response.statusCode >= 200 && response.statusCode < 300) {
      return data;
    }
    if (response.statusCode == 401 && authenticated) {
      await Session.clear();
      onSessionExpired?.call();
      throw ApiException('Session expirée, reconnectez-vous.', 401);
    }
    final message = data is Map ? data['message'] : null;
    throw ApiException(
      _messages[message] ?? message ?? 'Erreur ${response.statusCode}',
      response.statusCode,
    );
  }

  // Une réponse vide ou non JSON ne doit pas faire planter l'application
  static dynamic _decode(http.Response response) {
    try {
      return jsonDecode(utf8.decode(response.bodyBytes));
    } on FormatException {
      return null;
    }
  }

  // Messages du backend affichés en français
  static const _messages = {
    'Invalid email or password': 'Email ou mot de passe incorrect.',
    'Email already exists': 'Un compte existe déjà avec cet email.',
    'Invalid email address': 'Adresse email invalide.',
    'Service not found': 'Ce service n’est plus disponible.',
    'Ticket not found': 'Ticket introuvable.',
    'This ticket can no longer be cancelled':
        'Ce ticket ne peut plus être annulé.',
    'Appointment date cannot be in the past': 'Cette date est déjà passée.',
    'Appointment is already cancelled': 'Ce rendez-vous est déjà annulé.',
  };
}

import 'api_client.dart';
import 'session.dart';

/// Connexion, inscription et déconnexion. L'application mobile est réservée aux CLIENT.
class AuthService {
  static Future<void> login(String email, String password) async {
    await _openSession(await ApiClient.post('/api/auth/login', {
      'email': email,
      'motDePasse': password,
    }));
  }

  static Future<void> register({
    required String nomComplet,
    required String email,
    required String telephone,
    required String motDePasse,
  }) async {
    await _openSession(await ApiClient.post('/api/auth/register', {
      'nomComplet': nomComplet,
      'email': email,
      'telephone': telephone,
      'motDePasse': motDePasse,
    }));
  }

  static Future<void> logout() => Session.clear();

  /// Vrai si une session existe et que le serveur l'accepte toujours.
  static Future<bool> hasSession() async {
    if (await Session.token() == null) return false;
    try {
      await ApiClient.get('/api/users/me');
      return true;
    } on ApiException catch (e) {
      // Jeton refusé : déjà effacé par ApiClient. Serveur injoignable : on garde la session.
      return e.status != 401;
    }
  }

  // Le rôle est vérifié avant d'enregistrer le jeton : un AGENT ou ADMIN n'a pas de session.
  // La vraie protection reste côté backend (les routes client exigent le rôle CLIENT).
  static Future<void> _openSession(dynamic data) async {
    if (data is! Map || data['token'] is! String) {
      throw ApiException('Réponse du serveur invalide.');
    }
    if (data['type'] != 'CLIENT') {
      throw ApiException(
        'Cette application est réservée aux clients. '
        'Agents et administrateurs : utilisez le site web.',
      );
    }
    await Session.save(data['token']);
  }
}

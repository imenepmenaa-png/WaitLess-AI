import 'package:shared_preferences/shared_preferences.dart';

/// Session conservée sur l'appareil (dans le stockage du navigateur sur Chrome).
class Session {
  static const _tokenKey = 'jwt_token';

  static Future<String?> token() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString(_tokenKey);
  }

  static Future<void> save(String token) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(_tokenKey, token);
  }

  static Future<void> clear() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(_tokenKey);
  }
}

import 'api_client.dart';

/// Un objet JSON renvoyé par le backend.
typedef Json = Map<String, dynamic>;

/// Les lectures de l'espace client, et la mise en forme des valeurs reçues.
class ClientApi {
  static Future<Json> me() => _object('/api/users/me');
  static Future<List<Json>> services() => _list('/api/services');
  static Future<List<Json>> procedures() => _list('/api/procedures');
  static Future<List<Json>> myTickets() => _list('/api/tickets/my');
  static Future<Json> ticket(String numero) => _object('/api/tickets/$numero');
  static Future<Json> queue(String numero) => _object('/api/queue/$numero');
  static Future<List<Json>> parcours(String numero) =>
      _list('/api/queue/$numero/parcours');
  static Future<Json> smartVisit(String idService) =>
      _object('/api/smart-visit/$idService');
  static Future<List<Json>> appointments() => _list('/api/appointments/my');
  static Future<List<Json>> notifications() => _list('/api/notifications');

  /// Le ticket en cours le plus récent, ou null.
  static Future<Json?> activeTicket() async {
    for (final ticket in await myTickets()) {
      if (isActive(ticket['statut'])) return ticket;
    }
    return null;
  }

  static bool isActive(String statut) =>
      const ['WAITING', 'CALLED', 'IN_PROGRESS', 'ON_HOLD'].contains(statut);

  static Future<Json> _object(String path) async =>
      await ApiClient.get(path) as Json;

  static Future<List<Json>> _list(String path) async =>
      (await ApiClient.get(path) as List).cast<Json>();
}

String statusLabel(String statut) =>
    const {
      'WAITING': 'En attente',
      'CALLED': 'Appelé',
      'IN_PROGRESS': 'En cours',
      'ON_HOLD': 'En pause',
      'TRANSFERRED': 'Transféré',
      'COMPLETED': 'Terminé',
      'CANCELLED': 'Annulé',
      'MISSED': 'Absent',
      'CONFIRMED': 'Confirmé',
    }[statut] ??
    statut;

/// Origine du temps estimé : le modèle d'IA ou la formule de repli.
String estimationLabel(String? source) =>
    source == 'IA' ? 'estimé par l’IA' : 'estimation simple';

String frDate(DateTime date) {
  const months = [
    'janvier', 'février', 'mars', 'avril', 'mai', 'juin', 'juillet', 'août',
    'septembre', 'octobre', 'novembre', 'décembre'
  ];
  return '${date.day} ${months[date.month - 1]} ${date.year}';
}

/// Date et heure envoyées par le backend (ex. 2026-12-14T09:30:00).
String frDateTime(String value) {
  final date = DateTime.parse(value);
  String two(int n) => n.toString().padLeft(2, '0');
  return '${frDate(date)} à ${two(date.hour)}:${two(date.minute)}';
}

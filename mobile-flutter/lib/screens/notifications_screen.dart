import 'package:material_ui/material_ui.dart';

import '../services/api_client.dart';
import '../services/client_api.dart';
import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/load_view.dart';
import '../widgets/rail_widgets.dart';

class NotificationsScreen extends StatelessWidget {
  const NotificationsScreen({super.key});

  static IconData _icon(String type) => switch (type) {
        'TURN_APPROACHING' || 'TICKET_CALLED' => Icons.notifications_none,
        'TICKET_TRANSFERRED' => Icons.swap_horiz,
        'TICKET_CREATED' ||
        'TICKET_CANCELLED' =>
          Icons.confirmation_number_outlined,
        _ => Icons.calendar_today_outlined,
      };

  Future<void> markAsRead(BuildContext context, Iterable<Json> items,
      Future<void> Function() reload) async {
    await runAction(context, () async {
      for (final item in items) {
        await ApiClient.put('/api/notifications/${item['id']}/read');
      }
    });
    await reload();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Notifications')),
      body: SafeArea(
        child: LoadView<List<Json>>(
          load: ClientApi.notifications,
          every: const Duration(seconds: 5),
          builder: (context, notifications, reload) {
            final unread =
                notifications.where((item) => item['lue'] == false).toList();
            return ListView(
              padding: const EdgeInsets.fromLTRB(18, 8, 18, 18),
              children: [
                PageHero(
                  title: 'Restez informé',
                  subtitle: unread.isEmpty
                      ? 'Vous êtes à jour.'
                      : 'Notifications non lues : ${unread.length}',
                  image: RailImages.robot,
                ),
                if (unread.isNotEmpty)
                  Align(
                    alignment: Alignment.centerRight,
                    child: TextButton(
                      onPressed: () => markAsRead(context, unread, reload),
                      child: const Text('Tout lire'),
                    ),
                  ),
                const SizedBox(height: 14),
                if (notifications.isEmpty)
                  Center(
                    child:
                        Text('Aucune notification', style: RailText.title(17)),
                  ),
                for (final item in notifications)
                  _card(context, item, reload),
              ],
            );
          },
        ),
      ),
    );
  }

  Widget _card(
      BuildContext context, Json item, Future<void> Function() reload) {
    final bool isRead = item['lue'];
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: RailCard(
        radius: 20,
        padding: const EdgeInsets.all(14),
        onTap: isRead ? null : () => markAsRead(context, [item], reload),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            IconSquare(_icon(item['type'])),
            const SizedBox(width: 13),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(item['titre'],
                      style: RailText.body(14,
                          weight:
                              isRead ? FontWeight.w500 : FontWeight.w700)),
                  Text(item['message'], style: RailText.secondary),
                  const SizedBox(height: 6),
                  Text(frDateTime(item['dateCreation']),
                      style: RailText.body(11, color: RailColors.secondary)),
                ],
              ),
            ),
            if (!isRead)
              const Padding(
                padding: EdgeInsets.only(left: 8),
                child: RailRing(size: 12),
              ),
          ],
        ),
      ),
    );
  }
}

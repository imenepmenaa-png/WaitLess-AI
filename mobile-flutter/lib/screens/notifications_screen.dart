import 'package:material_ui/material_ui.dart';

import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/rail_widgets.dart';

class NotificationsScreen extends StatefulWidget {
  const NotificationsScreen({super.key});

  @override
  State<NotificationsScreen> createState() =>
      _NotificationsScreenState();
}

class _NotificationsScreenState extends State<NotificationsScreen> {

  final List<Map<String, dynamic>> notifications = [
    {
      'title': 'Votre tour approche',
      'message':
          'Plus que 3 personnes avant vous. Préparez-vous.',
      'time': 'Il y a 10 min',
      'icon': Icons.notifications_none,
      'read': false,
    },
    {
      'title': 'Ticket créé',
      'message':
          'Votre ticket de démonstration A-024 (carte grise) a été créé.',
      'time': 'Aujourd’hui, 09:30',
      'icon': Icons.confirmation_number_outlined,
      'read': false,
    },
    {
      'title': 'Rappel de rendez-vous',
      'message':
          'Vérifiez les détails de votre rendez-vous avant de venir.',
      'time': 'Hier',
      'icon': Icons.calendar_today_outlined,
      'read': true,
    },
    {
      'title': 'Bienvenue sur WaitLess AI',
      'message':
          'Organisez plus simplement vos visites au Service des Mines.',
      'time': 'Il y a 2 jours',
      'icon': Icons.info_outline,
      'read': true,
    },
  ];

  int get unreadCount =>
      notifications.where((item) => item['read'] == false).length;

  void markAllAsRead() {
    setState(() {
      for (var notification in notifications) {
        notification['read'] = true;
      }
    });
  }

  void markAsRead(int index) {
    setState(() {
      notifications[index]['read'] = true;
    });
  }

  void deleteNotification(int index) {
    setState(() {
      notifications.removeAt(index);
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Notifications'),
        actions: [
          if (unreadCount > 0)
            TextButton(
              onPressed: markAllAsRead,
              child: const Text('Tout lire'),
            ),
          const SizedBox(width: 8),
        ],
      ),
      body: SafeArea(
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(18, 8, 18, 14),
              child: PageHero(
                title: 'Restez informé',
                subtitle: unreadCount == 0
                    ? 'Vous êtes à jour.'
                    : 'Notifications non lues : $unreadCount',
                image: RailImages.robot,
              ),
            ),
            Expanded(
              child: notifications.isEmpty
                  ? Center(
                      child: Text('Aucune notification',
                          style: RailText.title(17)),
                    )
                  : ListView.builder(
                      padding: const EdgeInsets.fromLTRB(18, 0, 18, 18),
                      itemCount: notifications.length,
                      itemBuilder: (context, index) {
                        final item = notifications[index];
                        final bool isRead = item['read'];

                        return Dismissible(
                          key: ValueKey(item['title']),
                          direction: DismissDirection.endToStart,
                          onDismissed: (_) => deleteNotification(index),
                          background: Container(
                            margin: const EdgeInsets.only(bottom: 12),
                            padding: const EdgeInsets.only(right: 20),
                            alignment: Alignment.centerRight,
                            decoration: BoxDecoration(
                              color: RailColors.error,
                              borderRadius: BorderRadius.circular(20),
                            ),
                            child: const Icon(Icons.delete_outline,
                                color: Colors.white),
                          ),
                          child: Padding(
                            padding: const EdgeInsets.only(bottom: 12),
                            child: RailCard(
                              radius: 20,
                              padding: const EdgeInsets.all(14),
                              onTap: () => markAsRead(index),
                              child: Row(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  IconSquare(item['icon']),
                                  const SizedBox(width: 13),
                                  Expanded(
                                    child: Column(
                                      crossAxisAlignment:
                                          CrossAxisAlignment.start,
                                      children: [
                                        Text(item['title'],
                                            style: RailText.body(14,
                                                weight: isRead
                                                    ? FontWeight.w500
                                                    : FontWeight.w700)),
                                        Text(item['message'],
                                            style: RailText.secondary),
                                        const SizedBox(height: 6),
                                        Text(item['time'],
                                            style: RailText.body(11,
                                                color: RailColors.secondary)),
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
                          ),
                        );
                      },
                    ),
            ),
            Padding(
              padding: const EdgeInsets.only(bottom: 12),
              child: Text(
                'Exemples : les alertes en direct seront connectées plus tard.',
                style: RailText.body(11, color: RailColors.secondary),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

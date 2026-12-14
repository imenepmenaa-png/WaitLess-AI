
import 'dart:async';

import 'package:material_ui/material_ui.dart';

import 'services_screen.dart';
import 'my_queue_screen.dart';
import 'appointments_screen.dart';
import 'smart_visit_screen.dart';
import 'notifications_screen.dart';
import 'profile_screen.dart';
import '../services/api_client.dart';
import '../services/client_api.dart';
import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/load_view.dart';
import '../widgets/rail_widgets.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {

  int selectedIndex = 0;

  String firstName = '';
  int unread = 0;
  // Change après un retour sur l'accueil : la carte ticket est rechargée
  int version = 0;
  Timer? timer;

  @override
  void initState() {
    super.initState();
    refresh();
    // Polling des notifications pour la pastille de la cloche
    timer = Timer.periodic(const Duration(seconds: 15), (_) {
      if (ModalRoute.of(context)?.isCurrent ?? true) refresh();
    });
  }

  @override
  void dispose() {
    timer?.cancel();
    super.dispose();
  }

  // Prénom et nombre de notifications non lues. En cas d'échec, la carte ticket
  // affiche l'erreur et le bouton « Réessayer ».
  Future<void> refresh() async {
    try {
      final user = await ClientApi.me();
      final notifications = await ClientApi.notifications();
      if (!mounted) return;
      setState(() {
        firstName = (user['nomComplet'] as String).trim().split(' ').first;
        unread = notifications.where((n) => n['lue'] == false).length;
      });
    } on ApiException {
      return;
    }
  }

  Future<void> openPage(Widget page) async {
    await Navigator.push(
      context,
      MaterialPageRoute(builder: (context) => page),
    );
    if (!mounted) return;
    setState(() => version++);
    await refresh();
  }

  void onBottomTap(int index) {
    setState(() {
      selectedIndex = index;
    });

    switch (index) {
      case 0:
        break;
      case 1:
        openPage(const MyQueueScreen());
        break;
      case 2:
        openPage(const AppointmentsScreen());
        break;
      case 3:
        openPage(const ProfileScreen());
        break;
    }

    if (index != 0) {
      Future.delayed(const Duration(milliseconds: 200), () {
        if (mounted) {
          setState(() {
            selectedIndex = 0;
          });
        }
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.only(bottom: 20),
          children: [
            _header(),
            _hero(),
            // La carte ticket remonte sur l'illustration
            Transform.translate(
              offset: const Offset(0, -18),
              child: Padding(
                padding: const EdgeInsets.symmetric(horizontal: 16),
                child: _ticketCard(),
              ),
            ),
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  _smartVisitCard(),
                  const SizedBox(height: 22),
                  Row(
                    children: [
                      const Icon(Icons.event_note_outlined,
                          color: RailColors.action, size: 28),
                      const SizedBox(width: 10),
                      Text('Mes services', style: RailText.title(18)),
                    ],
                  ),
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      _tile(Icons.description, 'Mes\ndocuments',
                          () => openPage(const ProceduresScreen())),
                      const SizedBox(width: 10),
                      _tile(Icons.event_available, 'Réserver un\nrendez-vous',
                          () => openPage(const AppointmentsScreen())),
                    ],
                  ),
                  const SizedBox(height: 10),
                  Row(
                    children: [
                      _tile(Icons.bar_chart_rounded, 'Consulter ma\nfile d’attente',
                          () => openPage(const MyQueueScreen())),
                      const SizedBox(width: 10),
                      _tile(Icons.support_agent, 'Plus\nd’infos',
                          () => openPage(const ServicesScreen())),
                    ],
                  ),
                  const SizedBox(height: 16),
                  _banner(),
                ],
              ),
            ),
          ],
        ),
      ),
      bottomNavigationBar: _bottomBar(),
    );
  }

  Widget _header() {
    return Padding(
      padding: const EdgeInsets.fromLTRB(18, 14, 14, 0),
      child: Row(
        children: [
          const Expanded(
            child: Align(
              alignment: Alignment.centerLeft,
              child: FittedBox(
                fit: BoxFit.scaleDown,
                child: RailLogo(subtitle: 'Votre temps compte'),
              ),
            ),
          ),
          IconButton(
            onPressed: () => openPage(const NotificationsScreen()),
            tooltip: 'Notifications',
            style: IconButton.styleFrom(backgroundColor: RailColors.surface),
            icon: Badge(
              smallSize: 9,
              isLabelVisible: unread > 0,
              child: const Icon(Icons.notifications_none),
            ),
          ),
          const SizedBox(width: 6),
          InkWell(
            onTap: () => openPage(const ProfileScreen()),
            borderRadius: BorderRadius.circular(30),
            child: const Row(
              children: [
                CircleAvatar(
                  radius: 22,
                  backgroundColor: RailColors.softGreen,
                  child: Icon(Icons.person, color: RailColors.greenDark),
                ),
                Icon(Icons.keyboard_arrow_down, size: 20),
              ],
            ),
          ),
        ],
      ),
    );
  }

  // Salutation à gauche, Service des Mines à droite
  Widget _hero() {
    return AspectRatio(
      aspectRatio: 1.75,
      child: Stack(
        fit: StackFit.expand,
        children: [
          const FadedImage(
            RailImages.building,
            begin: Alignment(-0.6, 0),
            end: Alignment(0.45, 0),
            alignment: Alignment(0, 0.52),
            fade: 1,
          ),
          Align(
            alignment: Alignment.centerLeft,
            child: FractionallySizedBox(
              widthFactor: 0.62,
              child: Padding(
                padding: const EdgeInsets.fromLTRB(18, 0, 0, 16),
                child: FittedBox(
                  fit: BoxFit.scaleDown,
                  alignment: Alignment.centerLeft,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(firstName.isEmpty ? 'Bonjour' : 'Bonjour $firstName',
                          style: RailText.title(28)),
                      const SizedBox(height: 8),
                      Text(
                        'Gérez votre visite facilement\net gagnez du temps.',
                        style: RailText.body(14, weight: FontWeight.w500),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  // Le ticket en cours et sa place dans la file
  Widget _ticketCard() {
    return LoadView<(Json, Json)?>(
      key: ValueKey(version),
      every: const Duration(seconds: 10),
      load: () async {
        final ticket = await ClientApi.activeTicket();
        if (ticket == null) return null;
        return (ticket, await ClientApi.queue(ticket['numero']));
      },
      builder: (context, data, reload) =>
          data == null ? _noTicketCard() : _activeCard(data.$1, data.$2),
    );
  }

  Widget _noTicketCard() {
    return RailCard(
      radius: 26,
      shadow: true,
      child: Column(
        children: [
          Text('Aucun ticket en cours', style: RailText.title(18)),
          const SizedBox(height: 12),
          ElevatedButton(
            onPressed: () => openPage(const ServicesScreen()),
            child: const Text('Prendre un ticket'),
          ),
        ],
      ),
    );
  }

  Widget _activeCard(Json ticket, Json queue) {
    final String statut = queue['statut'];
    final waiting = statut == 'WAITING';
    return RailCard(
      radius: 26,
      shadow: true,
      padding: const EdgeInsets.all(8),
      onTap: () => openPage(MyQueueScreen(numero: ticket['numero'])),
      child: Column(
        children: [
          Container(
            padding: const EdgeInsets.fromLTRB(10, 14, 10, 14),
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(20),
              gradient: const LinearGradient(
                colors: [RailColors.softGreen, Color(0xFFEFF9F4)],
                begin: Alignment.centerLeft,
                end: Alignment.centerRight,
              ),
            ),
            child: Row(
              children: [
                const CircleAvatar(
                  radius: 28,
                  backgroundColor: Color(0x80FFFFFF),
                  child: RotationTransition(
                    turns: AlwaysStoppedAnimation(-0.08),
                    child: Icon(Icons.confirmation_number,
                        color: RailColors.emerald, size: 34),
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  flex: 6,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('Numéro', style: RailText.body(12)),
                      FittedBox(
                        child: Text(ticket['numero'],
                            style: RailText.title(36,
                                color: RailColors.greenDark)),
                      ),
                      RailBadge('● ${statusLabel(statut)}'),
                    ],
                  ),
                ),
                Container(
                  width: 1,
                  height: 66,
                  margin: const EdgeInsets.symmetric(horizontal: 10),
                  color: RailColors.dot,
                ),
                Expanded(
                  flex: 5,
                  child: FittedBox(
                    fit: BoxFit.scaleDown,
                    child: Column(
                      children: [
                        Row(
                          children: [
                            const Icon(Icons.access_time,
                                size: 18, color: RailColors.action),
                            const SizedBox(width: 5),
                            Text(waiting ? 'Temps estimé' : 'Guichet',
                                style: RailText.body(12)),
                          ],
                        ),
                        const SizedBox(height: 8),
                        Text(
                            waiting
                                ? '≈ ${queue['tempsAttenteEstimee']} min'
                                : '${queue['guichet'] ?? '—'}',
                            style: RailText.title(22,
                                color: RailColors.greenDark)),
                        if (waiting)
                          Text(estimationLabel(queue['sourceEstimation']),
                              style: RailText.body(11)),
                      ],
                    ),
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 14),
          ParcoursSteps(
            steps: const [
              'Ticket\npris',
              'Appelé',
              'Au\nguichet',
              'Terminé',
            ],
            current: switch (statut) {
              'CALLED' => 1,
              'IN_PROGRESS' || 'ON_HOLD' => 2,
              _ => 0,
            },
          ),
          const SizedBox(height: 6),
        ],
      ),
    );
  }

  Widget _smartVisitCard() {
    return RailCard(
      color: RailColors.softGreen,
      padding: EdgeInsets.zero,
      onTap: () => openPage(const SmartVisitScreen()),
      child: ClipRRect(
        borderRadius: BorderRadius.circular(24),
        child: SizedBox(
          height: 138,
          child: Row(
            children: [
              const SizedBox(
                width: 126,
                height: 138,
                child: FadedImage(
                  RailImages.robot,
                  begin: Alignment.centerRight,
                  end: Alignment.centerLeft,
                  fade: 0.4,
                ),
              ),
              Expanded(
                child: Padding(
                  padding: const EdgeInsets.fromLTRB(6, 10, 12, 10),
                  child: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      FittedBox(
                        child: Row(
                          children: [
                            Text('SmartVisit AI',
                                style: RailText.title(17,
                                    color: RailColors.onSoftGreen)),
                            const SizedBox(width: 6),
                            const Icon(Icons.auto_awesome,
                                size: 16, color: RailColors.action),
                          ],
                        ),
                      ),
                      Text('Dois-je venir maintenant ?',
                          style: RailText.body(13,
                              color: RailColors.onSoftGreen)),
                      const SizedBox(height: 8),
                      FittedBox(
                        child: OutlinedButton.icon(
                          onPressed: () => openPage(const SmartVisitScreen()),
                          style: OutlinedButton.styleFrom(
                            backgroundColor: Colors.transparent,
                            foregroundColor: RailColors.greenDark,
                            side: const BorderSide(color: RailColors.action),
                            minimumSize: const Size(64, 44),
                          ),
                          icon: const Icon(Icons.help_outline, size: 18),
                          label: const Text('Poser une question'),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _tile(IconData icon, String label, VoidCallback onTap) {
    return Expanded(
      child: RailCard(
        radius: 20,
        shadow: true,
        padding: const EdgeInsets.fromLTRB(12, 14, 6, 14),
        onTap: onTap,
        child: Row(
          children: [
            Icon(icon, color: RailColors.action, size: 30),
            const SizedBox(width: 10),
            Expanded(
              child: FittedBox(
                fit: BoxFit.scaleDown,
                alignment: Alignment.centerLeft,
                child: Text(label,
                    style: RailText.body(13, weight: FontWeight.w600)),
              ),
            ),
            const Icon(Icons.chevron_right, size: 20),
          ],
        ),
      ),
    );
  }

  Widget _banner() {
    return ClipRRect(
      borderRadius: BorderRadius.circular(24),
      child: Container(
        height: 96,
        color: RailColors.softGreen,
        child: Stack(
          children: [
            const Positioned(
              top: 0,
              bottom: 0,
              right: 0,
              width: 150,
              child: FadedImage(RailImages.city),
            ),
            Padding(
              padding: const EdgeInsets.fromLTRB(14, 0, 90, 0),
              child: Row(
                children: [
                  const Icon(Icons.timer_outlined,
                      color: RailColors.emerald, size: 46),
                  const SizedBox(width: 12),
                  Expanded(
                    child: FittedBox(
                      fit: BoxFit.scaleDown,
                      alignment: Alignment.centerLeft,
                      child: Text.rich(
                        TextSpan(
                          text: 'Avec ',
                          children: [
                            TextSpan(
                              text: 'WaitLess AI',
                              style: RailText.body(14,
                                  weight: FontWeight.w800),
                            ),
                            const TextSpan(
                                text: ',\nvotre temps est précieux'),
                          ],
                        ),
                        style: RailText.body(14),
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  // Navigation flottante : élément actif souligné
  Widget _bottomBar() {
    const items = [
      (Icons.home_filled, 'Accueil'),
      (Icons.confirmation_number_outlined, 'Mes Tickets'),
      (Icons.event_note_outlined, 'Rendez-vous'),
      (Icons.more_horiz, 'Plus'),
    ];
    return SafeArea(
      child: Container(
        margin: const EdgeInsets.fromLTRB(12, 0, 12, 10),
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(28),
          boxShadow: railShadow,
        ),
        child: Material(
          color: RailColors.surface,
          borderRadius: BorderRadius.circular(28),
          child: Padding(
            padding: const EdgeInsets.symmetric(vertical: 8),
            child: Row(
              children: [
                for (var i = 0; i < items.length; i++)
                  Expanded(
                    child: InkWell(
                      onTap: () => onBottomTap(i),
                      borderRadius: BorderRadius.circular(20),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Icon(items[i].$1,
                              color: i == selectedIndex
                                  ? RailColors.action
                                  : RailColors.secondary),
                          const SizedBox(height: 2),
                          Text(
                            items[i].$2,
                            style: RailText.body(11,
                                weight: FontWeight.w600,
                                color: i == selectedIndex
                                    ? RailColors.greenDark
                                    : RailColors.secondary),
                          ),
                          const SizedBox(height: 3),
                          Container(
                            width: 34,
                            height: 3,
                            color: i == selectedIndex
                                ? RailColors.action
                                : Colors.transparent,
                          ),
                        ],
                      ),
                    ),
                  ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

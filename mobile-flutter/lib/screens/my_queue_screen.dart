import 'package:material_ui/material_ui.dart';

import '../services/api_client.dart';
import '../services/client_api.dart';
import '../theme/rail_theme.dart';
import '../widgets/load_view.dart';
import '../widgets/rail_widgets.dart';
import 'services_screen.dart';
import 'tickets_history_screen.dart';

/// Le ticket, sa place dans la file et son parcours.
class _Tracking {
  _Tracking(this.ticket, this.queue, this.parcours);

  final Json ticket;
  final Json queue;
  final List<Json> parcours;
}

/// Suivi en direct : du ticket [numero], sinon du ticket en cours.
class MyQueueScreen extends StatefulWidget {
  const MyQueueScreen({super.key, this.numero});

  final String? numero;

  @override
  State<MyQueueScreen> createState() => _MyQueueScreenState();
}

class _MyQueueScreenState extends State<MyQueueScreen> {
  // Gardé une fois trouvé : un ticket qui se termine reste affiché
  late String? numero = widget.numero;

  Future<_Tracking?> load() async {
    numero ??= (await ClientApi.activeTicket())?['numero'];
    final n = numero;
    if (n == null) return null;
    final ticket = await ClientApi.ticket(n);
    final queue = await ClientApi.queue(n);
    return _Tracking(ticket, queue, await ClientApi.parcours(n));
  }

  Future<void> cancel(Future<void> Function() reload) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Annuler le ticket ?'),
        content: const Text('Vous perdrez votre place dans la file.'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(dialogContext, false),
            child: const Text('Garder'),
          ),
          TextButton(
            onPressed: () => Navigator.pop(dialogContext, true),
            child: const Text('Annuler le ticket'),
          ),
        ],
      ),
    );
    if (confirmed != true || !mounted) return;
    await runAction(
        context, () => ApiClient.put('/api/tickets/$numero/cancel'));
    await reload();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        backgroundColor: RailColors.softGreen,
        title: const Text('Mon ticket'),
        actions: [
          IconButton(
            onPressed: () => Navigator.push(
              context,
              MaterialPageRoute(
                  builder: (context) => const TicketsHistoryScreen()),
            ),
            icon: const Icon(Icons.history),
            tooltip: 'Historique',
          ),
          const SizedBox(width: 8),
        ],
      ),
      body: LoadView<_Tracking?>(
        load: load,
        every: const Duration(seconds: 5),
        builder: (context, data, reload) =>
            data == null ? _noTicket() : _tracking(data, reload),
      ),
    );
  }

  Widget _noTicket() {
    return ListView(
      padding: const EdgeInsets.all(18),
      children: [
        const RailNote("Vous n'avez pas de ticket en cours.",
            icon: Icons.confirmation_number_outlined),
        const SizedBox(height: 18),
        ElevatedButton(
          onPressed: () => Navigator.push(
            context,
            MaterialPageRoute(builder: (context) => const ServicesScreen()),
          ),
          child: const Text('Prendre un ticket'),
        ),
      ],
    );
  }

  Widget _tracking(_Tracking data, Future<void> Function() reload) {
    final String statut = data.queue['statut'];
    final String? guichet = data.queue['guichet'];
    final int ahead = data.queue['personnesDevant'];
    final waiting = statut == 'WAITING';
    // Plus d'une étape : le client a été transféré
    final transferred = data.parcours.length > 1;

    return ListView(
      padding: const EdgeInsets.only(bottom: 30),
      children: [
        _header(statut, guichet, ahead),
        Padding(
          padding: const EdgeInsets.all(18),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              RailCard(
                radius: 28,
                shadow: true,
                child: Row(
                  children: [
                    Expanded(
                        flex: 2,
                        child: RailStat('Ticket', data.ticket['numero'])),
                    const SizedBox(width: 10),
                    Expanded(
                        child: RailStat(
                            'Attente',
                            waiting
                                ? '${data.queue['tempsAttenteEstimee']} min'
                                : '—')),
                    Expanded(child: RailStat('Guichet', guichet ?? '—')),
                  ],
                ),
              ),
              if (waiting) ...[
                const SizedBox(height: 8),
                Text(
                  'Temps d’attente : '
                  '${estimationLabel(data.queue['sourceEstimation'])}',
                  style: RailText.secondary,
                ),
              ],
              const SizedBox(height: 24),
              Text('Votre parcours', style: RailText.title(19)),
              const SizedBox(height: 12),
              RailCard(
                padding: const EdgeInsets.fromLTRB(20, 20, 20, 0),
                child: ParcoursList(
                  // Toutes les étapes cochées quand le ticket est terminé
                  current: statut == 'COMPLETED'
                      ? data.parcours.length
                      : data.parcours.length - 1,
                  steps: [
                    for (final etape in data.parcours)
                      (
                        etape['guichet'] == null
                            ? 'File « ${data.ticket['service']['nomService']} »'
                            : 'Guichet ${etape['guichet']}',
                        '${etape['ordre'] > 1 ? 'Transfert · ' : ''}'
                            '${statusLabel(etape['statut'])}'
                      ),
                  ],
                ),
              ),
              if (waiting) ...[
                const SizedBox(height: 14),
                RailNote(transferred
                    ? 'Vous avez été transféré au guichet $guichet et vous y '
                        'êtes prioritaire. Pas besoin de reprendre un ticket.'
                    : 'Vous recevrez une notification quand votre tour '
                        'approchera.'),
                const SizedBox(height: 24),
                SizedBox(
                  width: double.infinity,
                  child: OutlinedButton(
                    onPressed: () => cancel(reload),
                    child: const Text('Annuler le ticket'),
                  ),
                ),
              ],
            ],
          ),
        ),
      ],
    );
  }

  Widget _header(String statut, String? guichet, int ahead) {
    final waiting = statut == 'WAITING';
    final atCounter = statut == 'CALLED' || statut == 'IN_PROGRESS';
    final label = switch (statut) {
      'WAITING' => 'Il reste avant vous',
      'CALLED' => "C'est votre tour : présentez-vous au",
      'IN_PROGRESS' => 'Vous êtes au',
      _ => 'Votre ticket',
    };
    final value = waiting
        ? '$ahead'
        : atCounter
            ? 'Guichet $guichet'
            : statusLabel(statut);
    final unit = !waiting
        ? ''
        : ahead > 1
            ? ' personnes'
            : ' personne';

    return Container(
      clipBehavior: Clip.antiAlias,
      decoration: const BoxDecoration(
        color: RailColors.softGreen,
        borderRadius: BorderRadius.vertical(bottom: Radius.circular(28)),
      ),
      child: Stack(
        children: [
          Positioned(
            right: -80,
            top: 10,
            child: Container(
              width: 260,
              height: 260,
              decoration: BoxDecoration(
                shape: BoxShape.circle,
                border: Border.all(
                  color: RailColors.emerald.withValues(alpha: 0.08),
                  width: 36,
                ),
              ),
            ),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(24, 8, 24, 28),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(label,
                    style: RailText.body(15,
                        color: RailColors.onSoftGreen,
                        weight: FontWeight.w600)),
                FittedBox(
                  fit: BoxFit.scaleDown,
                  child: Text.rich(
                    TextSpan(
                      text: value,
                      style: RailText.title(waiting ? 104 : 44),
                      children: [
                        TextSpan(text: unit, style: RailText.title(22)),
                      ],
                    ),
                  ),
                ),
                const SizedBox(height: 16),
                if (ClientApi.isActive(statut))
                  Rail(
                    peopleAhead: ahead,
                    label: 'vous',
                    dotColor: RailColors.surface,
                    line: false,
                  ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

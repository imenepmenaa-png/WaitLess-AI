import 'package:material_ui/material_ui.dart';

import '../services/api_client.dart';
import '../services/client_api.dart';
import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/load_view.dart';
import '../widgets/rail_widgets.dart';
import 'my_queue_screen.dart';

class GetTicketScreen extends StatefulWidget {
  const GetTicketScreen(
      {super.key, required this.serviceId, required this.title});

  final String serviceId;

  /// Nom de la démarche ou du service choisi.
  final String title;

  @override
  State<GetTicketScreen> createState() => _GetTicketScreenState();
}

class _GetTicketScreenState extends State<GetTicketScreen> {
  String? ticketNumber;
  bool sending = false;

  Future<void> createTicket() async {
    // Évite deux tickets si le bouton est touché deux fois
    setState(() => sending = true);
    await runAction(context, () async {
      final ticket = await ApiClient.post(
          '/api/tickets', {'idService': widget.serviceId});
      ticketNumber = ticket['numero'];
    });
    if (mounted) setState(() => sending = false);
  }

  @override
  Widget build(BuildContext context) {
    final numero = ticketNumber;
    return Scaffold(
      appBar: AppBar(title: const Text('Ticket virtuel')),
      body: ListView(
        padding: const EdgeInsets.all(18),
        children: [
          PageHero(
            title: numero != null
                ? 'Votre ticket est prêt'
                : 'Votre temps compte',
            subtitle: numero != null
                ? 'Suivez votre file depuis chez vous.'
                : "Prenez votre place avant d'arriver.",
          ),
          const SizedBox(height: 22),
          RailCard(
            child: Row(
              children: [
                const IconSquare(Icons.description_outlined),
                const SizedBox(width: 14),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('Démarche choisie', style: RailText.secondary),
                      Text(widget.title, style: RailText.title(17)),
                      Text('Service des Mines', style: RailText.secondary),
                    ],
                  ),
                ),
                const Icon(Icons.check_circle, color: RailColors.emerald),
              ],
            ),
          ),
          const SizedBox(height: 22),
          if (numero == null) ...[
            const RailNote(
              "Pas besoin d'être sur place pour demander un ticket virtuel.",
              icon: Icons.home_outlined,
            ),
            const SizedBox(height: 22),
            Text('Avant de continuer', style: RailText.title(19)),
            const SizedBox(height: 12),
            _infoRow(Icons.confirmation_number_outlined,
                'Un même ticket vous suit d’un guichet à l’autre'),
            _infoRow(Icons.notifications_none,
                'Suivez votre file avant de partir'),
            const SizedBox(height: 20),
            ElevatedButton(
              onPressed: sending ? null : createTicket,
              child: Text(sending ? 'Envoi…' : 'Confirmer mon ticket'),
            ),
          ] else ...[
            LoadView<Json>(
              load: () => ClientApi.queue(numero),
              every: const Duration(seconds: 10),
              builder: (context, queue, reload) => Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  RailCard(
                    radius: 28,
                    shadow: true,
                    padding: const EdgeInsets.all(22),
                    child: Column(
                      children: [
                        Text('Votre numéro', style: RailText.secondary),
                        FittedBox(
                            child: Text(numero, style: RailText.title(56))),
                        const SizedBox(height: 14),
                        Rail(
                            peopleAhead: queue['personnesDevant'],
                            label: 'vous'),
                      ],
                    ),
                  ),
                  const SizedBox(height: 14),
                  RailCard(
                    child: Row(
                      children: [
                        Expanded(
                            child: RailStat('Personnes devant',
                                '${queue['personnesDevant']}')),
                        Expanded(
                            child: RailStat('Attente estimée',
                                '${queue['tempsAttenteEstimee']} min')),
                      ],
                    ),
                  ),
                  const SizedBox(height: 8),
                  Text(
                    'Temps d’attente : '
                    '${estimationLabel(queue['sourceEstimation'])}',
                    style: RailText.secondary,
                  ),
                ],
              ),
            ),
            const SizedBox(height: 20),
            ElevatedButton(
              onPressed: () => Navigator.pushReplacement(
                context,
                MaterialPageRoute(
                    builder: (context) => MyQueueScreen(numero: numero)),
              ),
              child: const Text('Suivre mon ticket'),
            ),
            const SizedBox(height: 12),
            OutlinedButton(
              onPressed: () => Navigator.pop(context),
              child: const Text('Retour à la démarche'),
            ),
          ],
        ],
      ),
    );
  }

  Widget _infoRow(IconData icon, String text) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 13),
      child: Row(
        children: [
          Icon(icon, color: RailColors.greenDark, size: 21),
          const SizedBox(width: 12),
          Expanded(child: Text(text, style: RailText.body(14))),
        ],
      ),
    );
  }
}

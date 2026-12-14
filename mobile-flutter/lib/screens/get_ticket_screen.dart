import 'package:material_ui/material_ui.dart';

import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/rail_widgets.dart';

class GetTicketScreen extends StatefulWidget {
  final String procedureName;

  const GetTicketScreen({
    super.key,
    this.procedureName = 'Carte grise',
  });

  @override
  State<GetTicketScreen> createState() => _GetTicketScreenState();
}

class _GetTicketScreenState extends State<GetTicketScreen> {

  bool ticketCreated = false;

  // Demo values. Real values will come from Spring Boot later.
  final String ticketNumber = 'A-024';
  final int peopleAhead = 12;
  final int waitingMinutes = 35;

  void createTicket() {
    setState(() {
      ticketCreated = true;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Ticket virtuel')),
      body: ListView(
        padding: const EdgeInsets.all(18),
        children: [
          PageHero(
            title:
                ticketCreated ? 'Votre ticket est prêt' : 'Votre temps compte',
            subtitle: ticketCreated
                ? 'Suivez votre file depuis chez vous.'
                : "Prenez votre place avant d'arriver.",
          ),
          const SizedBox(height: 22),
          RailCard(
            child: Row(
              children: [
                const IconSquare(Icons.directions_car_outlined),
                const SizedBox(width: 14),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('Démarche choisie', style: RailText.secondary),
                      Text(widget.procedureName, style: RailText.title(17)),
                      Text('Service des Mines', style: RailText.secondary),
                    ],
                  ),
                ),
                const Icon(Icons.check_circle, color: RailColors.emerald),
              ],
            ),
          ),
          const SizedBox(height: 22),
          if (!ticketCreated) ...[
            const RailNote(
              "Pas besoin d'être sur place pour demander un ticket virtuel.",
              icon: Icons.home_outlined,
            ),
            const SizedBox(height: 22),
            Text('Avant de continuer', style: RailText.title(19)),
            const SizedBox(height: 12),
            _infoRow(Icons.confirmation_number_outlined,
                'Un seul ticket actif par citoyen'),
            _infoRow(Icons.access_time,
                'Tickets disponibles aux heures du service'),
            _infoRow(Icons.notifications_none,
                'Suivez votre file avant de partir'),
            const SizedBox(height: 20),
            ElevatedButton(
              onPressed: createTicket,
              child: const Text('Confirmer mon ticket'),
            ),
            const SizedBox(height: 10),
            Text("Démonstration : aucun ticket n'est réellement réservé.",
                textAlign: TextAlign.center, style: RailText.secondary),
          ] else ...[
            RailCard(
              radius: 28,
              shadow: true,
              padding: const EdgeInsets.all(22),
              child: Column(
                children: [
                  const RailBadge('Exemple'),
                  const SizedBox(height: 10),
                  Text('Votre numéro', style: RailText.secondary),
                  Text(ticketNumber, style: RailText.title(56)),
                  const SizedBox(height: 14),
                  Rail(peopleAhead: peopleAhead, label: 'vous'),
                ],
              ),
            ),
            const SizedBox(height: 14),
            RailCard(
              child: Row(
                children: [
                  Expanded(
                      child: RailStat('Personnes devant', '$peopleAhead')),
                  Expanded(
                      child: RailStat(
                          'Attente estimée', '$waitingMinutes min')),
                ],
              ),
            ),
            const SizedBox(height: 14),
            const RailNote(
              "Valeurs d'exemple. Le suivi en direct et les notifications "
              'seront connectés au serveur.',
            ),
            const SizedBox(height: 20),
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

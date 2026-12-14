import 'package:material_ui/material_ui.dart';

import '../services/client_api.dart';
import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/rail_widgets.dart';
import 'appointments_screen.dart';
import 'get_ticket_screen.dart';

class ProcedureDetailsScreen extends StatelessWidget {
  const ProcedureDetailsScreen({super.key, required this.procedure});

  final Json procedure;

  @override
  Widget build(BuildContext context) {
    final documents =
        (procedure['documentsRequis'] as List? ?? []).cast<Json>();
    final etapes = (procedure['etapes'] as List).cast<Json>();
    final String? serviceId = procedure['serviceId'];
    void open(Widget page) => Navigator.push(
        context, MaterialPageRoute(builder: (context) => page));

    return Scaffold(
      appBar: AppBar(title: const Text('Détail de la démarche')),
      body: ListView(
        padding: const EdgeInsets.all(18),
        children: [
          PageHero(
            title: procedure['nom'],
            subtitle: procedure['description'],
            image: RailImages.building,
          ),
          const SizedBox(height: 24),
          Text('Avant votre visite', style: RailText.title(19)),
          const SizedBox(height: 12),
          if (documents.isEmpty)
            const RailNote('Aucun document indiqué pour cette démarche.'),
          for (final document in documents) _documentItem(document),
          const SizedBox(height: 18),
          Text('Étapes de la démarche', style: RailText.title(19)),
          const SizedBox(height: 12),
          if (etapes.isEmpty)
            const RailNote('Aucune étape indiquée pour cette démarche.')
          else
            RailCard(
              padding: const EdgeInsets.fromLTRB(20, 20, 20, 0),
              child: ParcoursList(
                steps: [
                  for (final etape in etapes)
                    (
                      etape['libelle'] as String,
                      etape['dureeEstimee'] == null
                          ? ''
                          : 'Environ ${etape['dureeEstimee']} min'
                    ),
                ],
              ),
            ),
          if (procedure['dureeEstimee'] > 0) ...[
            const SizedBox(height: 14),
            RailNote(
              'Durée estimée de la démarche : ${procedure['dureeEstimee']} min.',
              icon: Icons.access_time,
            ),
          ],
          const SizedBox(height: 24),
          ElevatedButton(
            onPressed: serviceId == null
                ? null
                : () => open(GetTicketScreen(
                    serviceId: serviceId, title: procedure['nom'])),
            child: const Text('Prendre un ticket'),
          ),
          const SizedBox(height: 12),
          OutlinedButton(
            onPressed: () => open(const AppointmentsScreen()),
            child: const Text('Prendre rendez-vous'),
          ),
        ],
      ),
    );
  }

  static Widget _documentItem(Json document) {
    final String? description = document['description'];
    return Padding(
      padding: const EdgeInsets.only(bottom: 10),
      child: RailCard(
        radius: 20,
        padding: const EdgeInsets.all(12),
        child: Row(
          children: [
            const IconSquare(Icons.description_outlined),
            const SizedBox(width: 12),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(document['nom'],
                      style: RailText.body(14, weight: FontWeight.w600)),
                  if (description != null && description.isNotEmpty)
                    Text(description, style: RailText.secondary),
                  if (document['obligatoire'] == false)
                    Text('Facultatif', style: RailText.secondary),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}

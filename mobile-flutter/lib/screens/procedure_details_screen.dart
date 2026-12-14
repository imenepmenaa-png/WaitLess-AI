import 'package:material_ui/material_ui.dart';

import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/rail_widgets.dart';

class ProcedureDetailsScreen extends StatelessWidget {
  const ProcedureDetailsScreen({super.key});

  void showMessage(BuildContext context, String message) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(message)),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Détail de la démarche')),
      body: ListView(
        padding: const EdgeInsets.all(18),
        children: [
          const PageHero(
            title: 'Carte grise',
            subtitle: "Préparez l'immatriculation de votre véhicule.",
            image: RailImages.building,
          ),
          const SizedBox(height: 24),
          Text('Avant votre visite', style: RailText.title(19)),
          const SizedBox(height: 12),
          _documentItem("Votre pièce d'identité"),
          _documentItem('Les documents du véhicule'),
          _documentItem('Le formulaire de demande'),
          const SizedBox(height: 18),
          Text('Étapes de la démarche', style: RailText.title(19)),
          const SizedBox(height: 4),
          Text('Étapes indicatives, à confirmer avec le Service des Mines.',
              style: RailText.secondary),
          const SizedBox(height: 12),
          const RailCard(
            padding: EdgeInsets.fromLTRB(20, 20, 20, 0),
            child: ParcoursList(
              steps: [
                ('Administration', 'Dépôt du dossier et première vérification.'),
                ('Validation', 'Examen et validation de la demande.'),
                ('Caisse', 'Paiement, si la démarche le demande.'),
              ],
            ),
          ),
          const SizedBox(height: 14),
          const RailNote(
            "Le temps d'attente s'affichera quand la file sera connectée.",
            icon: Icons.access_time,
          ),
          const SizedBox(height: 24),
          ElevatedButton(
            onPressed: () => showMessage(
              context,
              'La prise de ticket sera bientôt connectée.',
            ),
            child: const Text('Prendre un ticket'),
          ),
          const SizedBox(height: 12),
          OutlinedButton(
            onPressed: () => showMessage(
              context,
              'La prise de rendez-vous sera bientôt connectée.',
            ),
            child: const Text('Prendre rendez-vous'),
          ),
        ],
      ),
    );
  }

  static Widget _documentItem(String title) {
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
              child: Text(title,
                  style: RailText.body(14, weight: FontWeight.w600)),
            ),
          ],
        ),
      ),
    );
  }
}

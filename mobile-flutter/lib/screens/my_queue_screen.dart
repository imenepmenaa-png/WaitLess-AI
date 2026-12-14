
import 'package:material_ui/material_ui.dart';

import '../theme/rail_theme.dart';
import '../widgets/rail_widgets.dart';

class MyQueueScreen extends StatelessWidget {
  const MyQueueScreen({super.key});


  void showDemoMessage(BuildContext context) {
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(
        content: Text('Le suivi en direct sera connecté plus tard.'),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    // Illustrative values. The backend will provide real queue data.
    const int peopleAhead = 12;
    const int waitingMinutes = 35;
    const int travelMinutes = 15;

    return Scaffold(
      appBar: AppBar(
        backgroundColor: RailColors.softGreen,
        title: const Text('Mon ticket'),
        actions: [
          const RailBadge('Exemple', color: RailColors.surface),
          IconButton(
            onPressed: () => showDemoMessage(context),
            icon: const Icon(Icons.refresh),
            tooltip: 'Actualiser',
          ),
          const SizedBox(width: 8),
        ],
      ),
      body: ListView(
        padding: const EdgeInsets.only(bottom: 30),
        children: [
          Container(
            clipBehavior: Clip.antiAlias,
            decoration: const BoxDecoration(
              color: RailColors.softGreen,
              borderRadius:
                  BorderRadius.vertical(bottom: Radius.circular(28)),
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
                Text('Il reste avant vous',
                    style: RailText.body(15,
                        color: RailColors.onSoftGreen,
                        weight: FontWeight.w600)),
                Text.rich(
                  TextSpan(
                    text: '$peopleAhead',
                    style: RailText.title(104),
                    children: [
                      TextSpan(text: ' personnes', style: RailText.title(22)),
                    ],
                  ),
                ),
                const SizedBox(height: 16),
                const Rail(
                  peopleAhead: peopleAhead,
                  label: 'vous',
                  dotColor: RailColors.surface,
                  line: false,
                ),
              ],
            ),
                ),
              ],
            ),
          ),
          Padding(
            padding: const EdgeInsets.all(18),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const RailCard(
                  radius: 28,
                  shadow: true,
                  child: Row(
                    children: [
                      Expanded(child: RailStat('Ticket', 'A-024')),
                      Expanded(
                          child: RailStat('Attente', '$waitingMinutes min')),
                      Expanded(child: RailStat('Guichet', '2')),
                    ],
                  ),
                ),
                const SizedBox(height: 24),
                Text('Votre parcours', style: RailText.title(19)),
                const SizedBox(height: 12),
                const RailCard(
                  padding: EdgeInsets.fromLTRB(20, 20, 20, 0),
                  child: ParcoursList(
                    current: 1,
                    steps: [
                      ('Guichet 1', 'Première vérification · terminé'),
                      ('Guichet 2', 'Vérification du dossier'),
                      ('Guichet 3', 'Validation'),
                    ],
                  ),
                ),
                const SizedBox(height: 14),
                const RailNote(
                  'Pas besoin de reprendre un ticket. Après le guichet 2, '
                  "l'agent vous transfère au guichet 3 et vous êtes prévenu.",
                ),
                const SizedBox(height: 24),
                Text('Quand partir de chez moi ?', style: RailText.title(19)),
                const SizedBox(height: 12),
                RailCard(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('Dans environ 20 minutes',
                          style: RailText.title(19,
                              color: RailColors.greenDark)),
                      const SizedBox(height: 8),
                      Text(
                        "Exemple de calcul : $waitingMinutes minutes d'attente "
                        'estimée - $travelMinutes minutes de trajet. Ce '
                        "n'est pas une prédiction de l'IA.",
                        style: RailText.secondary,
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 24),
                SizedBox(
                  width: double.infinity,
                  child: ElevatedButton(
                    onPressed: () => showDemoMessage(context),
                    child: const Text('Me prévenir à 3 personnes'),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

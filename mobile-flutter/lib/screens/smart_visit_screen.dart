import 'package:material_ui/material_ui.dart';

import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/rail_widgets.dart';

class SmartVisitScreen extends StatefulWidget {
  const SmartVisitScreen({super.key});

  @override
  State<SmartVisitScreen> createState() => _SmartVisitScreenState();
}

class _SmartVisitScreenState extends State<SmartVisitScreen> {

  String selectedService = 'Carte grise';
  bool analysisDone = false;

  void analyzeVisit() {
    setState(() {
      analysisDone = true;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('SmartVisit AI')),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.all(18),
          children: [
            const PageHero(
              title: 'Dois-je venir maintenant ?',
              subtitle: 'Une recommandation pour moins attendre.',
              image: RailImages.robot,
            ),
            const SizedBox(height: 22),
            Text('Démarche concernée',
                style: RailText.body(13, weight: FontWeight.w600)),
            const SizedBox(height: 8),
            RailCard(
              radius: 14,
              padding: const EdgeInsets.symmetric(horizontal: 16),
              child: DropdownButtonHideUnderline(
                child: DropdownButton<String>(
                  value: selectedService,
                  isExpanded: true,
                  style: RailText.body(15),
                  items: const [
                    DropdownMenuItem(
                      value: 'Carte grise',
                      child: Text('Carte grise'),
                    ),
                    DropdownMenuItem(
                      value: 'Other procedures',
                      child: Text('Autres démarches'),
                    ),
                  ],
                  onChanged: (value) {
                    if (value != null) {
                      setState(() {
                        selectedService = value;
                        analysisDone = false;
                      });
                    }
                  },
                ),
              ),
            ),
            const SizedBox(height: 18),
            RailCard(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text('Ce que fera SmartVisit', style: RailText.title(17)),
                  const SizedBox(height: 14),
                  _feature(Icons.groups_outlined, "Estimer l'affluence"),
                  _feature(Icons.access_time, "Estimer votre temps d'attente"),
                  _feature(Icons.directions_outlined,
                      'Vous aider à choisir quand partir'),
                ],
              ),
            ),
            const SizedBox(height: 22),
            ElevatedButton.icon(
              onPressed: analyzeVisit,
              icon: const Icon(Icons.auto_awesome_outlined),
              label: const Text('Analyser ma visite'),
            ),
            if (analysisDone) ...[
              const SizedBox(height: 22),
              RailCard(
                shadow: true,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const RailBadge('Exemple'),
                    const SizedBox(height: 12),
                    _result('Attente estimée', '35 minutes'),
                    _result('Arrivée conseillée', 'Dans environ 20 minutes'),
                    _result('Affluence', 'Modérée'),
                  ],
                ),
              ),
              const SizedBox(height: 14),
              const RailNote(
                'Démonstration : ces valeurs sont des exemples, pas des '
                "données du Service des Mines ni une prédiction de l'IA.",
              ),
            ],
          ],
        ),
      ),
    );
  }

  Widget _feature(IconData icon, String text) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Row(
        children: [
          Icon(icon, color: RailColors.greenDark, size: 22),
          const SizedBox(width: 12),
          Expanded(child: Text(text, style: RailText.body(14))),
        ],
      ),
    );
  }

  Widget _result(String title, String value) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Row(
        children: [
          Expanded(child: Text(title, style: RailText.secondary)),
          const SizedBox(width: 8),
          Text(value, style: RailText.body(14, weight: FontWeight.w700)),
        ],
      ),
    );
  }
}

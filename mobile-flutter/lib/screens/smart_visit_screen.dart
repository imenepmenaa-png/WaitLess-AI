import 'package:material_ui/material_ui.dart';

import '../services/client_api.dart';
import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/load_view.dart';
import '../widgets/rail_widgets.dart';

class SmartVisitScreen extends StatefulWidget {
  const SmartVisitScreen({super.key});

  @override
  State<SmartVisitScreen> createState() => _SmartVisitScreenState();
}

class _SmartVisitScreenState extends State<SmartVisitScreen> {

  String? selectedService;
  // Change à chaque demande : l'analyse est relancée
  int analysis = 0;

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
            LoadView<List<Json>>(
              load: ClientApi.services,
              builder: (context, services, reload) => RailCard(
                radius: 14,
                padding: const EdgeInsets.symmetric(horizontal: 16),
                child: DropdownButtonHideUnderline(
                  child: DropdownButton<String>(
                    value: selectedService,
                    hint: const Text('Choisissez un service'),
                    isExpanded: true,
                    style: RailText.body(15),
                    items: [
                      for (final service in services)
                        DropdownMenuItem(
                          value: service['idService'],
                          child: Text(service['nomService']),
                        ),
                    ],
                    onChanged: (value) => setState(() {
                      selectedService = value;
                      analysis = 0;
                    }),
                  ),
                ),
              ),
            ),
            const SizedBox(height: 18),
            RailCard(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text('Ce que fait SmartVisit', style: RailText.title(17)),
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
              onPressed: selectedService == null
                  ? null
                  : () => setState(() => analysis++),
              icon: const Icon(Icons.auto_awesome_outlined),
              label: const Text('Analyser ma visite'),
            ),
            if (analysis > 0) ...[
              const SizedBox(height: 22),
              LoadView<Json>(
                key: ValueKey((selectedService, analysis)),
                load: () => ClientApi.smartVisit(selectedService!),
                builder: (context, result, reload) => _result(result),
              ),
            ],
          ],
        ),
      ),
    );
  }

  Widget _result(Json result) {
    final int? minutes = result['tempsAttenteEstime'];
    final int waiting = result['personnesEnAttente'];
    final affluence = const {
          'FAIBLE': 'Affluence faible',
          'MOYENNE': 'Affluence moyenne',
          'ELEVEE': 'Affluence élevée',
        }[result['affluence']] ??
        '';
    return RailCard(
      shadow: true,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          RailBadge(affluence),
          const SizedBox(height: 8),
          Text(
              '$waiting ${waiting > 1 ? 'personnes' : 'personne'} en attente',
              style: RailText.secondary),
          const SizedBox(height: 14),
          if (minutes != null) ...[
            RailStat('Temps d’attente', '≈ $minutes min'),
            Text(estimationLabel(result['source']), style: RailText.secondary),
            const SizedBox(height: 14),
          ],
          Text(result['conseil'],
              style: RailText.title(17, color: RailColors.greenDark)),
        ],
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
}

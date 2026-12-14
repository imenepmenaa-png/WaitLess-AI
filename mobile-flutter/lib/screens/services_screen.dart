import 'package:material_ui/material_ui.dart';

import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/rail_widgets.dart';

class ServicesScreen extends StatefulWidget {
  const ServicesScreen({super.key});

  @override
  State<ServicesScreen> createState() => _ServicesScreenState();
}

class _ServicesScreenState extends State<ServicesScreen> {
  int selectedService = -1;

  final List<Map<String, dynamic>> services = [
    {
      'number': '01',
      'title': 'Carte grise',
      'subtitle': 'Immatriculation et documents du véhicule',
      'icon': Icons.directions_car_outlined,
    },
    {
      'number': '02',
      'title': 'Autres formalités',
      'subtitle': 'Démarches administratives liées au véhicule',
      'icon': Icons.description_outlined,
    },
  ];

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Démarches')),
      body: SafeArea(
        child: Column(
          children: [
            Expanded(
              child: ListView(
                padding: const EdgeInsets.all(18),
                children: [
                  const PageHero(
                    title: 'Service des Mines',
                    subtitle: 'Quelle démarche souhaitez-vous effectuer ?',
                    image: RailImages.building,
                  ),
                  const SizedBox(height: 22),
                  ...List.generate(services.length, (index) {
                    final service = services[index];
                    final isSelected = selectedService == index;

                    return Padding(
                      padding: const EdgeInsets.only(bottom: 12),
                      child: RailCard(
                        radius: 20,
                        color: isSelected
                            ? RailColors.softGreen
                            : RailColors.surface,
                        onTap: () {
                          setState(() {
                            selectedService = index;
                          });
                        },
                        child: Row(
                          children: [
                            IconSquare(service['icon']),
                            const SizedBox(width: 13),
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(service['title'],
                                      style: RailText.body(15,
                                          weight: FontWeight.w700)),
                                  Text(service['subtitle'],
                                      style: RailText.body(12,
                                          color: RailColors.secondary)),
                                ],
                              ),
                            ),
                            Icon(
                              isSelected
                                  ? Icons.check_circle
                                  : Icons.chevron_right,
                              color: RailColors.greenDark,
                              size: 20,
                            ),
                          ],
                        ),
                      ),
                    );
                  }),
                ],
              ),
            ),
            Padding(
              padding: const EdgeInsets.fromLTRB(18, 8, 18, 18),
              child: SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: selectedService == -1
                      ? null
                      : () {
                          ScaffoldMessenger.of(context).showSnackBar(
                            SnackBar(
                              content: Text(
                                'Démarche choisie : ${services[selectedService]['title']}',
                              ),
                            ),
                          );
                        },
                  child: const Text('Continuer'),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

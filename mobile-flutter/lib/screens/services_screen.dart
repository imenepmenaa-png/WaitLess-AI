import 'package:material_ui/material_ui.dart';

import '../services/client_api.dart';
import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/load_view.dart';
import '../widgets/rail_widgets.dart';
import 'get_ticket_screen.dart';
import 'procedure_details_screen.dart';

/// Choix d'un service.
class ServicesScreen extends StatefulWidget {
  const ServicesScreen({super.key});

  @override
  State<ServicesScreen> createState() => _ServicesScreenState();
}

class _ServicesScreenState extends State<ServicesScreen> {
  Json? selected;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Démarches')),
      body: SafeArea(
        child: Column(
          children: [
            Expanded(
              child: LoadView<List<Json>>(
                load: ClientApi.services,
                builder: (context, services, reload) => ListView(
                  padding: const EdgeInsets.all(18),
                  children: [
                    const PageHero(
                      title: 'Service des Mines',
                      subtitle: 'Quelle démarche souhaitez-vous effectuer ?',
                      image: RailImages.building,
                    ),
                    const SizedBox(height: 22),
                    if (services.isEmpty)
                      const RailNote('Aucun service disponible.'),
                    for (final service in services) _serviceCard(service),
                  ],
                ),
              ),
            ),
            Padding(
              padding: const EdgeInsets.fromLTRB(18, 8, 18, 18),
              child: SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: selected == null
                      ? null
                      : () => Navigator.push(
                            context,
                            MaterialPageRoute(
                              builder: (context) =>
                                  ProceduresScreen(service: selected),
                            ),
                          ),
                  child: const Text('Continuer'),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _serviceCard(Json service) {
    final isSelected = selected?['idService'] == service['idService'];
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: RailCard(
        radius: 20,
        color: isSelected ? RailColors.softGreen : RailColors.surface,
        onTap: () => setState(() => selected = service),
        child: Row(
          children: [
            const IconSquare(Icons.description_outlined),
            const SizedBox(width: 13),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(service['nomService'],
                      style: RailText.body(15, weight: FontWeight.w700)),
                  Text(service['description'],
                      style:
                          RailText.body(12, color: RailColors.secondary)),
                ],
              ),
            ),
            Icon(
              isSelected ? Icons.check_circle : Icons.chevron_right,
              color: RailColors.greenDark,
              size: 20,
            ),
          ],
        ),
      ),
    );
  }
}

/// Les démarches d'un service, ou toutes (« Mes documents ») si [service] est null.
class ProceduresScreen extends StatelessWidget {
  const ProceduresScreen({super.key, this.service});

  final Json? service;

  @override
  Widget build(BuildContext context) {
    void open(Widget page) => Navigator.push(
        context, MaterialPageRoute(builder: (context) => page));

    return Scaffold(
      appBar: AppBar(title: Text(service?['nomService'] ?? 'Mes documents')),
      body: SafeArea(
        child: LoadView<List<Json>>(
          load: () async => [
            for (final procedure in await ClientApi.procedures())
              if (service == null ||
                  procedure['serviceId'] == service!['idService'])
                procedure
          ],
          builder: (context, procedures, reload) => ListView(
            padding: const EdgeInsets.all(18),
            children: [
              if (service != null) ...[
                ElevatedButton(
                  onPressed: () => open(GetTicketScreen(
                    serviceId: service!['idService'],
                    title: service!['nomService'],
                  )),
                  child: const Text('Prendre un ticket'),
                ),
                const SizedBox(height: 22),
              ],
              Text('Choisissez une démarche', style: RailText.title(19)),
              const SizedBox(height: 12),
              if (procedures.isEmpty)
                const RailNote('Aucune démarche enregistrée.'),
              for (final procedure in procedures)
                Padding(
                  padding: const EdgeInsets.only(bottom: 12),
                  child: RailCard(
                    radius: 20,
                    onTap: () =>
                        open(ProcedureDetailsScreen(procedure: procedure)),
                    child: Row(
                      children: [
                        const IconSquare(Icons.description_outlined),
                        const SizedBox(width: 13),
                        Expanded(
                          child: Text(procedure['nom'],
                              style:
                                  RailText.body(15, weight: FontWeight.w700)),
                        ),
                        const Icon(Icons.chevron_right,
                            color: RailColors.greenDark, size: 20),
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
}

import 'package:material_ui/material_ui.dart';

import '../services/client_api.dart';
import '../theme/rail_theme.dart';
import '../widgets/load_view.dart';
import '../widgets/rail_widgets.dart';
import 'my_queue_screen.dart';

class TicketsHistoryScreen extends StatelessWidget {
  const TicketsHistoryScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Mes tickets')),
      body: SafeArea(
        child: LoadView<List<Json>>(
          load: ClientApi.myTickets,
          builder: (context, tickets, reload) => ListView(
            padding: const EdgeInsets.all(18),
            children: [
              if (tickets.isEmpty)
                const RailNote("Vous n'avez pas encore de ticket.",
                    icon: Icons.confirmation_number_outlined),
              for (final ticket in tickets)
                Padding(
                  padding: const EdgeInsets.only(bottom: 12),
                  child: RailCard(
                    radius: 20,
                    onTap: () async {
                      await Navigator.push(
                        context,
                        MaterialPageRoute(
                            builder: (context) =>
                                MyQueueScreen(numero: ticket['numero'])),
                      );
                      await reload();
                    },
                    child: Row(
                      children: [
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(ticket['numero'], style: RailText.title(17)),
                              Text(ticket['service']['nomService'],
                                  style: RailText.body(14)),
                              Text(frDateTime(ticket['heureCreation']),
                                  style: RailText.secondary),
                            ],
                          ),
                        ),
                        RailBadge(statusLabel(ticket['statut'])),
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

import 'package:material_ui/material_ui.dart';

import '../services/api_client.dart';
import '../services/client_api.dart';
import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/load_view.dart';
import '../widgets/rail_widgets.dart';

class AppointmentsScreen extends StatefulWidget {
  const AppointmentsScreen({super.key});

  @override
  State<AppointmentsScreen> createState() => _AppointmentsScreenState();
}

class _AppointmentsScreenState extends State<AppointmentsScreen> {
  DateTime selectedDate = DateTime.now().add(const Duration(days: 1));
  String? selectedTime;
  bool sending = false;
  // Change après une réservation : la liste est rechargée
  int version = 0;

  final List<String> timeSlots = [
    '08:00',
    '09:00',
    '10:00',
    '11:00',
    '13:00',
    '14:00',
    '15:00',
  ];

  Future<void> chooseDate() async {
    final DateTime? date = await showDatePicker(
      context: context,
      initialDate: selectedDate,
      firstDate: DateTime.now(),
      lastDate: DateTime.now().add(const Duration(days: 90)),
    );

    if (date != null) {
      setState(() {
        selectedDate = date;
        selectedTime = null;
      });
    }
  }

  // Un créneau déjà passé aujourd'hui n'est pas proposé
  bool isPast(String time) {
    final hour = int.parse(time.substring(0, 2));
    return DateUtils.isSameDay(selectedDate, DateTime.now()) &&
        hour <= DateTime.now().hour;
  }

  Future<void> bookAppointment() async {
    final time = selectedTime;
    if (time == null || isPast(time)) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Choisissez d’abord un créneau.'),
        ),
      );
      return;
    }

    final date = selectedDate;
    // Un créneau dure une heure
    final end =
        '${(int.parse(time.substring(0, 2)) + 1).toString().padLeft(2, '0')}:00';
    setState(() => sending = true);
    final ok = await runAction(
      context,
      () => ApiClient.post('/api/appointments', {
        'dateRendezVous': date.toIso8601String().substring(0, 10),
        'heureDebut': time,
        'heureFin': end,
      }),
    );
    if (!mounted) return;
    setState(() {
      sending = false;
      if (ok) {
        selectedTime = null;
        version++;
      }
    });
    if (!ok) return;

    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        icon: const Icon(Icons.check_circle,
            color: RailColors.emerald, size: 48),
        title: const Text('Rendez-vous enregistré'),
        content: Text(
          'Votre rendez-vous est prévu le ${frDate(date)} à $time.',
          textAlign: TextAlign.center,
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('Terminé'),
          ),
        ],
      ),
    );
  }

  Future<void> cancelAppointment(int id, Future<void> Function() reload) async {
    final ok = await runAction(
        context, () => ApiClient.put('/api/appointments/$id/cancel'));
    await reload();
    if (ok && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Rendez-vous annulé.')),
      );
    }
  }

  Widget _appointment(Json rdv, Future<void> Function() reload) {
    final date = DateTime.parse(rdv['dateRendezVous']);
    final upcoming = rdv['statut'] == 'CONFIRMED' &&
        !date.isBefore(DateUtils.dateOnly(DateTime.now()));
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: RailCard(
        shadow: upcoming,
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            RailBadge(statusLabel(rdv['statut'])),
            const SizedBox(height: 12),
            Text(frDate(date), style: RailText.title(21)),
            Text('Heure : ${(rdv['heureDebut'] as String).substring(0, 5)}',
                style: RailText.secondary),
            if (upcoming) ...[
              const SizedBox(height: 14),
              OutlinedButton(
                onPressed: () => cancelAppointment(rdv['idRdv'], reload),
                child: const Text('Annuler le rendez-vous'),
              ),
            ],
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Rendez-vous')),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.all(18),
          children: [
            const PageHero(
              title: 'Planifiez votre visite',
              subtitle: 'Choisissez une date et une heure.',
            ),
            const SizedBox(height: 24),
            Text('Mes rendez-vous', style: RailText.title(19)),
            const SizedBox(height: 12),
            LoadView<List<Json>>(
              key: ValueKey(version),
              load: ClientApi.appointments,
              builder: (context, list, reload) => Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  if (list.isEmpty)
                    const RailNote(
                      "Vous n'avez pas encore de rendez-vous.",
                      icon: Icons.event_busy_outlined,
                    ),
                  for (final rdv in list) _appointment(rdv, reload),
                ],
              ),
            ),
            const SizedBox(height: 24),
            Text('Choisissez une date', style: RailText.title(19)),
            const SizedBox(height: 12),
            RailCard(
              radius: 20,
              onTap: chooseDate,
              child: Row(
                children: [
                  const Icon(Icons.calendar_today_outlined,
                      color: RailColors.greenDark),
                  const SizedBox(width: 14),
                  Expanded(
                    child: Text(frDate(selectedDate),
                        style: RailText.body(16, weight: FontWeight.w600)),
                  ),
                  const Icon(Icons.keyboard_arrow_down,
                      color: RailColors.secondary),
                ],
              ),
            ),
            const SizedBox(height: 24),
            Text('Créneaux proposés', style: RailText.title(19)),
            const SizedBox(height: 12),
            Wrap(
              spacing: 10,
              runSpacing: 10,
              children: timeSlots.map((time) {
                final bool isSelected = selectedTime == time;

                return ChoiceChip(
                  label: SizedBox(
                    width: 56,
                    child: Text(time, textAlign: TextAlign.center),
                  ),
                  selected: isSelected,
                  showCheckmark: false,
                  shape: const StadiumBorder(),
                  side: const BorderSide(color: RailColors.border),
                  backgroundColor: RailColors.surface,
                  selectedColor: RailColors.action,
                  labelStyle: RailText.body(14,
                      weight: FontWeight.w700,
                      color: isSelected ? Colors.white : RailColors.ink),
                  onSelected: isPast(time)
                      ? null
                      : (_) {
                          setState(() {
                            selectedTime = time;
                          });
                        },
                );
              }).toList(),
            ),
            const SizedBox(height: 28),
            ElevatedButton(
              onPressed: sending ? null : bookAppointment,
              child: Text(sending ? 'Envoi…' : 'Confirmer le rendez-vous'),
            ),
          ],
        ),
      ),
    );
  }
}

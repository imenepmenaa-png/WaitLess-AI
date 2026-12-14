import 'package:material_ui/material_ui.dart';

import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/rail_widgets.dart';

class AppointmentsScreen extends StatefulWidget {
  const AppointmentsScreen({super.key});

  @override
  State<AppointmentsScreen> createState() => _AppointmentsScreenState();
}

class _AppointmentsScreenState extends State<AppointmentsScreen> {
  DateTime selectedDate = DateTime.now().add(const Duration(days: 1));
  String? selectedTime;
  DateTime? bookedDate;
  String? bookedTime;

  final List<String> timeSlots = [
    '08:00',
    '09:00',
    '10:00',
    '11:00',
    '13:00',
    '14:00',
    '15:00',
  ];

  String formatDate(DateTime date) {
    const months = [
      'janvier', 'février', 'mars', 'avril',
      'mai', 'juin', 'juillet', 'août',
      'septembre', 'octobre', 'novembre', 'décembre'
    ];

    return '${date.day} ${months[date.month - 1]} ${date.year}';
  }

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

  void bookAppointment() {
    if (selectedTime == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Choisissez d’abord un créneau.'),
        ),
      );
      return;
    }

    setState(() {
      bookedDate = selectedDate;
      bookedTime = selectedTime;
    });

    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        icon: const Icon(Icons.check_circle,
            color: RailColors.emerald, size: 48),
        title: const Text('Rendez-vous enregistré'),
        content: Text(
          'Votre rendez-vous (démonstration) est prévu le '
          '${formatDate(selectedDate)} à $selectedTime.',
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

  void cancelAppointment() {
    setState(() {
      bookedDate = null;
      bookedTime = null;
      selectedTime = null;
    });

    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Rendez-vous annulé.')),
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
            Text('Votre rendez-vous', style: RailText.title(19)),
            const SizedBox(height: 12),
            if (bookedDate != null)
              RailCard(
                shadow: true,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const RailBadge('Confirmé (démonstration)'),
                    const SizedBox(height: 12),
                    Text(formatDate(bookedDate!), style: RailText.title(21)),
                    Text('Heure : $bookedTime', style: RailText.secondary),
                    const SizedBox(height: 14),
                    OutlinedButton(
                      onPressed: cancelAppointment,
                      child: const Text('Annuler le rendez-vous'),
                    ),
                  ],
                ),
              )
            else
              const RailNote(
                "Vous n'avez pas encore de rendez-vous.",
                icon: Icons.event_busy_outlined,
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
                    child: Text(formatDate(selectedDate),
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
                  onSelected: (_) {
                    setState(() {
                      selectedTime = time;
                    });
                  },
                );
              }).toList(),
            ),
            const SizedBox(height: 28),
            ElevatedButton(
              onPressed: bookedDate == null ? bookAppointment : null,
              child: const Text('Confirmer le rendez-vous'),
            ),
            const SizedBox(height: 12),
            Text(
              'Démonstration : les disponibilités ne sont pas connectées au '
              'Service des Mines.',
              textAlign: TextAlign.center,
              style: RailText.secondary,
            ),
          ],
        ),
      ),
    );
  }
}

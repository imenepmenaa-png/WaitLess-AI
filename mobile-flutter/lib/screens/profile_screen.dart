import 'package:material_ui/material_ui.dart';

import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/rail_widgets.dart';
import '../services/auth_service.dart';
import 'login_screen.dart';

class ProfileScreen extends StatefulWidget {
  const ProfileScreen({super.key});

  @override
  State<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {

  String fullName = 'Mootaz Wartatani';
  String email = 'mootaz@example.com';
  String phone = '+216 20 000 000';

  void editProfile() {
    final nameController = TextEditingController(text: fullName);
    final emailController = TextEditingController(text: email);
    final phoneController = TextEditingController(text: phone);

    showDialog(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: Text('Modifier le profil'),
        content: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(
                controller: nameController,
                decoration: const InputDecoration(labelText: 'Nom complet'),
              ),
              TextField(
                controller: emailController,
                decoration: const InputDecoration(labelText: 'Email'),
              ),
              TextField(
                controller: phoneController,
                decoration: const InputDecoration(labelText: 'Téléphone'),
              ),
            ],
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(dialogContext),
            child: const Text('Annuler'),
          ),
          ElevatedButton(
            style: ElevatedButton.styleFrom(minimumSize: const Size(64, 44)),
            onPressed: () {
              setState(() {
                fullName = nameController.text;
                email = emailController.text;
                phone = phoneController.text;
              });
              Navigator.pop(dialogContext);
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('Modifié à l’écran seulement, non enregistré.')),
              );
            },
            child: const Text('Enregistrer'),
          ),
        ],
      ),
    );
  }

  void showLogoutDialog() {
    showDialog(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Se déconnecter ?'),
        content: const Text(
          'Voulez-vous vraiment quitter votre compte ?',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(dialogContext),
            child: const Text('Annuler'),
          ),
          ElevatedButton(
            onPressed: () async {
              Navigator.pop(dialogContext);
              await AuthService.logout();
              if (!mounted) return;
              // Vide la pile : « retour » ne doit pas revenir dans l'application
              Navigator.of(context).pushAndRemoveUntil(
                MaterialPageRoute(builder: (context) => const LoginScreen()),
                (route) => false,
              );
            },
            style: ElevatedButton.styleFrom(
              backgroundColor: RailColors.error,
              minimumSize: const Size(64, 44),
            ),
            child: const Text('Se déconnecter'),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Mon profil')),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.all(18),
          children: [
            RailCard(
              radius: 28,
              shadow: true,
              padding: const EdgeInsets.all(22),
              child: Column(
                children: [
                  ClipRRect(
                    borderRadius: BorderRadius.circular(20),
                    child: Image.asset(RailImages.city,
                        height: 96, width: double.infinity, fit: BoxFit.cover),
                  ),
                  const SizedBox(height: 14),
                  const CircleAvatar(
                    radius: 36,
                    backgroundColor: RailColors.ink,
                    child:
                        Icon(Icons.person_outline, size: 36, color: Colors.white),
                  ),
                  const SizedBox(height: 12),
                  Text(fullName,
                      textAlign: TextAlign.center, style: RailText.title(21)),
                  Text(email, style: RailText.secondary),
                  const SizedBox(height: 8),
                  const RailBadge('Informations d’exemple'),
                  const SizedBox(height: 14),
                  OutlinedButton.icon(
                    onPressed: editProfile,
                    icon: const Icon(Icons.edit_outlined, size: 17),
                    label: const Text('Modifier le profil'),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 24),
            _sectionTitle('Informations personnelles'),
            _infoCard(Icons.person_outline, 'Nom complet', fullName),
            _infoCard(Icons.email_outlined, 'Adresse email', email),
            _infoCard(Icons.phone_outlined, 'Téléphone', phone),
            const SizedBox(height: 14),
            _sectionTitle('Mon activité'),
            _menuItem(
              Icons.confirmation_number_outlined,
              'Mes tickets',
              'Consulter vos tickets',
              () => _showMessage("L'historique des tickets arrivera plus tard."),
            ),
            _menuItem(
              Icons.calendar_today_outlined,
              'Mes rendez-vous',
              'Gérer vos rendez-vous',
              () => _showMessage(
                  "L'historique des rendez-vous arrivera plus tard."),
            ),
            const SizedBox(height: 14),
            _sectionTitle('Paramètres'),
            _menuItem(
              Icons.notifications_none,
              'Notifications',
              'Préférences de notification',
              () => _showMessage('Les réglages arriveront plus tard.'),
            ),
            _menuItem(
              Icons.lock_outline,
              'Confidentialité et sécurité',
              'Votre compte et vos données',
              () => _showMessage('Les réglages arriveront plus tard.'),
            ),
            const SizedBox(height: 20),
            OutlinedButton.icon(
              onPressed: showLogoutDialog,
              style: OutlinedButton.styleFrom(
                  foregroundColor: RailColors.error),
              icon: const Icon(Icons.logout),
              label: const Text('Se déconnecter'),
            ),
          ],
        ),
      ),
    );
  }

  Widget _sectionTitle(String title) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Text(title, style: RailText.title(19)),
    );
  }

  Widget _infoCard(IconData icon, String title, String value) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 10),
      child: RailCard(
        radius: 20,
        padding: const EdgeInsets.all(12),
        child: Row(
          children: [
            IconSquare(icon),
            const SizedBox(width: 13),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(title, style: RailText.secondary),
                  Text(value,
                      style: RailText.body(14, weight: FontWeight.w600)),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _menuItem(
    IconData icon,
    String title,
    String subtitle,
    VoidCallback onTap,
  ) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 10),
      child: RailCard(
        radius: 20,
        padding: const EdgeInsets.all(12),
        onTap: onTap,
        child: Row(
          children: [
            IconSquare(icon),
            const SizedBox(width: 13),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(title,
                      style: RailText.body(14, weight: FontWeight.w700)),
                  Text(subtitle, style: RailText.secondary),
                ],
              ),
            ),
            const Icon(Icons.chevron_right, color: RailColors.secondary),
          ],
        ),
      ),
    );
  }

  void _showMessage(String message) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(message)),
    );
  }
}


import 'package:material_ui/material_ui.dart';
import '../services/api_client.dart';
import '../theme/rail_theme.dart';
import '../widgets/illustrations.dart';
import '../widgets/rail_widgets.dart';
import '../services/auth_service.dart';
import 'home_screen.dart';

class SignupScreen extends StatefulWidget {
  const SignupScreen({super.key});

  @override
  State<SignupScreen> createState() => _SignupScreenState();
}

class _SignupScreenState extends State<SignupScreen> {
  final _formKey = GlobalKey<FormState>();

  final nameController = TextEditingController();
  final emailController = TextEditingController();
  final phoneController = TextEditingController();
  final passwordController = TextEditingController();

  bool hidePassword = true;
  bool isLoading = false;

  @override
  void dispose() {
    nameController.dispose();
    emailController.dispose();
    phoneController.dispose();
    passwordController.dispose();
    super.dispose();
  }

  Future<void> signup() async {
    if (!_formKey.currentState!.validate()) return;

    setState(() => isLoading = true);

    try {
      await AuthService.register(
        nomComplet: nameController.text.trim(),
        email: emailController.text.trim(),
        telephone: phoneController.text.trim(),
        motDePasse: passwordController.text,
      );

      if (!mounted) return;

      Navigator.pushAndRemoveUntil(
        context,
        MaterialPageRoute(
          builder: (context) => const HomeScreen(),
        ),
        (route) => false,
      );
    } on ApiException catch (e) {
      if (!mounted) return;

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(e.message),
          backgroundColor: RailColors.error,
        ),
      );
    } finally {
      if (mounted) {
        setState(() => isLoading = false);
      }
    }
  }

  Widget buildInput({
    required String label,
    required String hint,
    required IconData icon,
    required TextEditingController controller,
    TextInputType keyboardType = TextInputType.text,
    bool password = false,
  }) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(label, style: RailText.body(13, weight: FontWeight.w600)),
        const SizedBox(height: 8),
        TextFormField(
          controller: controller,
          obscureText: password && hidePassword,
          keyboardType: keyboardType,
          decoration: InputDecoration(
            hintText: hint,
            prefixIcon: Icon(icon, size: 20),
            suffixIcon: password
                ? IconButton(
                    onPressed: () {
                      setState(() => hidePassword = !hidePassword);
                    },
                    icon: Icon(
                      hidePassword
                          ? Icons.visibility_off_outlined
                          : Icons.visibility_outlined,
                      color: RailColors.secondary,
                    ),
                  )
                : null,
          ),
          validator: (value) {
            if (value == null || value.trim().isEmpty) {
              return 'Ce champ est obligatoire';
            }

            if (controller == emailController &&
                !RegExp(r'^[^@]+@[^@]+\.[^@]+$').hasMatch(value.trim())) {
              return 'Saisissez une adresse email valide';
            }

            if (controller == phoneController &&
                value.trim().length < 8) {
              return 'Saisissez un numéro de téléphone valide';
            }

            if (controller == passwordController &&
                value.length < 6) {
              return 'Le mot de passe doit contenir au moins 6 caractères';
            }

            return null;
          },
        ),
      ],
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(20),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const RailLogo(subtitle: 'Votre temps compte'),
                const SizedBox(height: 14),
                const BuildingBanner(),
                const SizedBox(height: 18),
                Text('Créer un compte', style: RailText.title(28)),
                const SizedBox(height: 6),
                Text(
                  'Présentez-vous en quelques informations.',
                  style: RailText.body(14, color: RailColors.secondary),
                ),
                const SizedBox(height: 22),
                RailCard(
                  radius: 28,
                  shadow: true,
                  padding: const EdgeInsets.all(22),
                  child: Form(
                    key: _formKey,
                    child: Column(
                      children: [
                        buildInput(
                          label: 'Nom complet',
                          hint: 'Saisissez votre nom complet',
                          icon: Icons.person_outline,
                          controller: nameController,
                        ),
                        const SizedBox(height: 16),
                        buildInput(
                          label: 'Adresse email',
                          hint: 'exemple@email.com',
                          icon: Icons.email_outlined,
                          controller: emailController,
                          keyboardType: TextInputType.emailAddress,
                        ),
                        const SizedBox(height: 16),
                        buildInput(
                          label: 'Numéro de téléphone',
                          hint: 'Saisissez votre numéro',
                          icon: Icons.phone_outlined,
                          controller: phoneController,
                          keyboardType: TextInputType.phone,
                        ),
                        const SizedBox(height: 16),
                        buildInput(
                          label: 'Mot de passe',
                          hint: 'Choisissez un mot de passe',
                          icon: Icons.lock_outline,
                          controller: passwordController,
                          password: true,
                        ),
                        const SizedBox(height: 24),
                        SizedBox(
                          width: double.infinity,
                          child: ElevatedButton(
                            onPressed: isLoading ? null : signup,
                            child: isLoading
                                ? const SizedBox.square(
                                    dimension: 22,
                                    child: CircularProgressIndicator(
                                        strokeWidth: 2.5),
                                  )
                                : const Text('Créer mon compte'),
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
                const SizedBox(height: 14),
                Center(
                  child: TextButton(
                    onPressed: () => Navigator.pop(context),
                    child: const Text('Déjà un compte ? Se connecter'),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

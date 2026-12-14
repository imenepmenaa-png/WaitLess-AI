import 'dart:math';

import 'package:material_ui/material_ui.dart';

import '../theme/rail_theme.dart';
import 'illustrations.dart';

/// Carte blanche (ou zone colorée) à grands coins arrondis.
class RailCard extends StatelessWidget {
  const RailCard({
    super.key,
    required this.child,
    this.color = RailColors.surface,
    this.radius = 24,
    this.padding = const EdgeInsets.all(18),
    this.shadow = false,
    this.onTap,
  });

  final Widget child;
  final Color color;
  final double radius;
  final EdgeInsets padding;
  final bool shadow;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    final borderRadius = BorderRadius.circular(radius);
    return Container(
      width: double.infinity,
      decoration: BoxDecoration(
        borderRadius: borderRadius,
        boxShadow: shadow ? railShadow : null,
      ),
      child: Material(
        color: color,
        borderRadius: borderRadius,
        child: InkWell(
          onTap: onTap,
          borderRadius: borderRadius,
          child: Padding(padding: padding, child: child),
        ),
      ),
    );
  }
}

/// Badge de statut en pilule.
class RailBadge extends StatelessWidget {
  const RailBadge(this.label, {super.key, this.color = RailColors.softGreen});

  final String label;
  final Color color;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 6),
      decoration: ShapeDecoration(color: color, shape: const StadiumBorder()),
      child: Text(
        label,
        style: RailText.body(12,
            color: RailColors.greenDark, weight: FontWeight.w700),
      ),
    );
  }
}

/// Icône dans un carré arrondi vert doux.
class IconSquare extends StatelessWidget {
  const IconSquare(this.icon, {super.key});

  final IconData icon;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 46,
      height: 46,
      decoration: BoxDecoration(
        color: RailColors.softGreen,
        borderRadius: BorderRadius.circular(14),
      ),
      child: Icon(icon, color: RailColors.greenDark, size: 23),
    );
  }
}

/// L'anneau émeraude : « vous ».
class RailRing extends StatelessWidget {
  const RailRing({super.key, this.size = 20});

  final double size;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: size,
      height: size,
      decoration: BoxDecoration(
        color: RailColors.surface,
        shape: BoxShape.circle,
        border: Border.all(color: RailColors.emerald, width: size / 5),
      ),
    );
  }
}

class _Dot extends StatelessWidget {
  const _Dot(this.size, this.color);

  final double size;
  final Color color;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: size,
      height: size,
      margin: const EdgeInsets.only(right: 6),
      decoration: BoxDecoration(color: color, shape: BoxShape.circle),
    );
  }
}

/// Le rail : un point par personne devant, puis l'anneau du client.
class Rail extends StatelessWidget {
  const Rail({
    super.key,
    required this.peopleAhead,
    this.label,
    this.dotColor = RailColors.dot,
    this.line = true,
  });

  final int peopleAhead;
  final String? label;
  final Color dotColor;

  /// Ligne après l'anneau, jusqu'au guichet.
  final bool line;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        // On garde de la place pour l'anneau, la ligne et le libellé
        final fit = max(0, (constraints.maxWidth - 120) ~/ 15);
        return Row(
          children: [
            for (var i = 0; i < min(peopleAhead, fit); i++)
              _Dot(9, dotColor),
            const RailRing(),
            if (line)
              Expanded(
                child: Container(
                  height: 4,
                  margin: const EdgeInsets.symmetric(horizontal: 8),
                  color: RailColors.softGreen,
                ),
              )
            else
              const SizedBox(width: 10),
            if (label != null)
              Text(
                label!,
                style: RailText.body(13,
                    color: RailColors.greenDark, weight: FontWeight.w700),
              ),
          ],
        );
      },
    );
  }
}

/// Logo puis le nom de l'application.
class RailLogo extends StatelessWidget {
  const RailLogo({super.key, this.subtitle});

  final String? subtitle;

  @override
  Widget build(BuildContext context) {
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        const WLogo(),
        const SizedBox(width: 10),
        Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          mainAxisSize: MainAxisSize.min,
          children: [
            Text.rich(
              const TextSpan(
                text: 'WaitLess ',
                children: [
                  TextSpan(
                    text: 'AI',
                    style: TextStyle(color: RailColors.emerald),
                  ),
                ],
              ),
              style: RailText.title(19),
            ),
            if (subtitle != null)
              Text(subtitle!,
                  style: RailText.body(12, color: RailColors.secondary)),
          ],
        ),
      ],
    );
  }
}

/// Parcours vertical avec pastilles (suivi, étapes d'une démarche).
class ParcoursList extends StatelessWidget {
  const ParcoursList({super.key, required this.steps, this.current = -1});

  /// (titre, détail)
  final List<(String, String)> steps;

  /// Étape en cours ; les précédentes sont terminées. -1 : aucune commencée.
  final int current;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (var i = 0; i < steps.length; i++)
          IntrinsicHeight(
            child: Row(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Column(
                  children: [
                    _marker(i),
                    if (i < steps.length - 1)
                      Expanded(
                        child: Container(
                          width: 3,
                          color: i < current
                              ? RailColors.emerald
                              : RailColors.border,
                        ),
                      ),
                  ],
                ),
                const SizedBox(width: 14),
                Expanded(
                  child: Padding(
                    padding: const EdgeInsets.only(bottom: 20),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(steps[i].$1,
                            style: RailText.body(14, weight: FontWeight.w700)),
                        Text(
                          steps[i].$2,
                          style: RailText.body(13,
                              color: i == current
                                  ? RailColors.greenText
                                  : RailColors.secondary),
                        ),
                      ],
                    ),
                  ),
                ),
              ],
            ),
          ),
      ],
    );
  }

  Widget _marker(int i) {
    if (i == current) return const RailRing(size: 22);
    return Container(
      width: 22,
      height: 22,
      decoration: BoxDecoration(
        color: i < current ? RailColors.emerald : RailColors.border,
        shape: BoxShape.circle,
      ),
      child: i < current
          ? const Icon(Icons.check, size: 15, color: Colors.white)
          : null,
    );
  }
}

/// Zone vert doux avec une icône : conseil ou avertissement « démo ».
class RailNote extends StatelessWidget {
  const RailNote(this.text, {super.key, this.icon = Icons.info_outline});

  final String text;
  final IconData icon;

  @override
  Widget build(BuildContext context) {
    return RailCard(
      color: RailColors.softGreen,
      radius: 20,
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(icon, color: RailColors.greenDark, size: 22),
          const SizedBox(width: 12),
          Expanded(
            child: Text(text,
                style: RailText.body(13, color: RailColors.onSoftGreen)),
          ),
        ],
      ),
    );
  }
}

/// Un libellé et une grande valeur.
class RailStat extends StatelessWidget {
  const RailStat(this.label, this.value, {super.key});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(label, style: RailText.body(12, color: RailColors.secondary)),
        const SizedBox(height: 2),
        FittedBox(child: Text(value, style: RailText.title(21))),
      ],
    );
  }
}

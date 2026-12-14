import 'package:material_ui/material_ui.dart';

import '../theme/rail_theme.dart';

/// Chemins des images déclarées dans pubspec.yaml.
class RailImages {
  static const robot = 'assets/images/robot.png';
  static const building = 'assets/images/service-mobile.png';
  static const city = 'assets/images/ville.png';
}

/// Image qui se fond dans le décor : transparente en [begin], visible vers [end].
class FadedImage extends StatelessWidget {
  const FadedImage(
    this.asset, {
    super.key,
    this.begin = Alignment.centerLeft,
    this.end = Alignment.centerRight,
    this.alignment = Alignment.center,
    this.fade = 0.5,
  });

  final String asset;
  final Alignment begin;
  final Alignment end;
  final Alignment alignment;

  /// Part de l'image où le fondu a lieu.
  final double fade;

  @override
  Widget build(BuildContext context) {
    return ShaderMask(
      blendMode: BlendMode.dstIn,
      shaderCallback: (bounds) => LinearGradient(
        begin: begin,
        end: end,
        colors: const [Colors.transparent, Colors.black],
        stops: [0, fade],
      ).createShader(bounds),
      // Léger agrandissement : cache le liseré blanc présent sur les images
      child: ClipRect(
        child: Transform.scale(
          scale: 1.05,
          child: Image.asset(asset, fit: BoxFit.cover, alignment: alignment),
        ),
      ),
    );
  }
}

/// Le bâtiment du Service des Mines (bas de l'image service-mobile.png).
class BuildingBanner extends StatelessWidget {
  const BuildingBanner({super.key});

  @override
  Widget build(BuildContext context) {
    return ClipRRect(
      borderRadius: BorderRadius.circular(28),
      child: const AspectRatio(
        aspectRatio: 1.7,
        child: FadedImage(
          RailImages.building,
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          alignment: Alignment(0, 0.52),
          fade: 0.2,
        ),
      ),
    );
  }
}

/// En-tête illustré des écrans secondaires.
class PageHero extends StatelessWidget {
  const PageHero({
    super.key,
    required this.title,
    required this.subtitle,
    this.image = RailImages.city,
  });

  final String title;
  final String subtitle;
  final String image;

  @override
  Widget build(BuildContext context) {
    return ClipRRect(
      borderRadius: BorderRadius.circular(28),
      child: Container(
        constraints: const BoxConstraints(minHeight: 142),
        color: RailColors.softGreen,
        child: Stack(
          children: [
            Positioned(
              top: 0,
              bottom: 0,
              right: 0,
              width: 170,
              child: FadedImage(image),
            ),
            // Le texte laisse la droite à l'illustration
            Padding(
              padding: const EdgeInsets.fromLTRB(20, 20, 130, 20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(title,
                      style: RailText.title(20,
                          color: RailColors.onSoftGreen)),
                  const SizedBox(height: 6),
                  Text(subtitle,
                      style:
                          RailText.body(13, color: RailColors.onSoftGreen)),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}

/// Logo de la maquette : un « W » surmonté de trois têtes.
class WLogo extends StatelessWidget {
  const WLogo({super.key, this.size = 44});

  final double size;

  @override
  Widget build(BuildContext context) {
    return CustomPaint(size: Size(size, size * 0.8), painter: _WPainter());
  }
}

// CustomPainter : dessine directement des traits et des cercles
class _WPainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    final w = size.width;
    final h = size.height;
    final stroke = Paint()
      ..color = RailColors.emerald
      ..style = PaintingStyle.stroke
      ..strokeWidth = w * 0.19
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round;
    canvas.drawPath(
      Path()
        ..moveTo(w * 0.12, h * 0.42)
        ..lineTo(w * 0.31, h * 0.88)
        ..lineTo(w * 0.5, h * 0.46)
        ..lineTo(w * 0.69, h * 0.88)
        ..lineTo(w * 0.88, h * 0.42),
      stroke,
    );
    final heads = Paint()..color = RailColors.action;
    for (final x in [0.12, 0.5, 0.88]) {
      canvas.drawCircle(Offset(w * x, h * 0.12), w * 0.095, heads);
    }
  }

  @override
  bool shouldRepaint(_WPainter oldDelegate) => false;
}

/// Parcours horizontal de la maquette : pastilles cochées reliées par un trait.
class ParcoursSteps extends StatelessWidget {
  const ParcoursSteps({super.key, required this.steps, required this.current});

  final List<String> steps;
  final int current;

  @override
  Widget build(BuildContext context) {
    Widget line(bool visible, bool done) => Expanded(
          child: Container(
            height: 2.5,
            color: !visible
                ? Colors.transparent
                : done
                    ? RailColors.action
                    : RailColors.border,
          ),
        );

    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        for (var i = 0; i < steps.length; i++)
          Expanded(
            child: Column(
              children: [
                Row(
                  children: [
                    line(i > 0, i <= current),
                    Container(
                      width: 22,
                      height: 22,
                      decoration: BoxDecoration(
                        color: i <= current
                            ? RailColors.action
                            : RailColors.dot,
                        shape: BoxShape.circle,
                      ),
                      child: const Icon(Icons.check,
                          size: 14, color: Colors.white),
                    ),
                    line(i < steps.length - 1, i < current),
                  ],
                ),
                const SizedBox(height: 6),
                Text(
                  steps[i],
                  textAlign: TextAlign.center,
                  style: RailText.body(11),
                ),
              ],
            ),
          ),
      ],
    );
  }
}

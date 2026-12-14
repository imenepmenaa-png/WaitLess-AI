import 'package:google_fonts/google_fonts.dart';
import 'package:material_ui/material_ui.dart';

/// Couleurs de l'identité « Le Rail » (voir docs/design/DESIGN.md).
class RailColors {
  static const background = Color(0xFFF7F8F5);
  static const surface = Color(0xFFFFFFFF);
  static const emerald = Color(0xFF009B70); // anneau, éléments sans texte
  static const action = Color(0xFF00835F); // surfaces avec texte blanc
  static const softGreen = Color(0xFFDDF5EA);
  static const ink = Color(0xFF202522);
  static const greenText = Color(0xFF00845F);
  static const greenDark = Color(0xFF00684B);
  static const onSoftGreen = Color(0xFF1D3A2E);
  static const secondary = Color(0xFF5E6762);
  static const pebble = Color(0xFFA5ADA8);
  static const dot = Color(0xFFCBD1CD);
  static const divider = Color(0xFFEDF0EC);
  static const border = Color(0xFFE3E7E2);
  static const error = Color(0xFFB3261E);
}

/// Sora pour les titres et les chiffres, Figtree pour le reste.
class RailText {
  static TextStyle title(double size, {Color color = RailColors.ink}) =>
      GoogleFonts.sora(
        fontSize: size,
        fontWeight: FontWeight.w800,
        letterSpacing: -0.03 * size,
        height: 1.15,
        color: color,
      );

  static TextStyle body(
    double size, {
    Color color = RailColors.ink,
    FontWeight weight = FontWeight.w400,
  }) =>
      GoogleFonts.figtree(
        fontSize: size,
        fontWeight: weight,
        height: 1.4,
        color: color,
      );

  static TextStyle get secondary => body(13, color: RailColors.secondary);
}

/// Ombre très légère teintée de vert (carte principale, navigation).
const railShadow = [
  BoxShadow(color: Color(0x14005038), blurRadius: 34, offset: Offset(0, 14)),
];

ThemeData railTheme() {
  final buttonText = GoogleFonts.figtree(
    fontSize: 15,
    fontWeight: FontWeight.w700,
  );
  OutlineInputBorder field(Color color, [double width = 1]) =>
      OutlineInputBorder(
        borderRadius: BorderRadius.circular(14),
        borderSide: BorderSide(color: color, width: width),
      );

  return ThemeData(
    useMaterial3: true,
    fontFamily: GoogleFonts.figtree().fontFamily,
    scaffoldBackgroundColor: RailColors.background,
    colorScheme: ColorScheme.fromSeed(seedColor: RailColors.emerald).copyWith(
      primary: RailColors.action,
      onPrimary: Colors.white,
      secondaryContainer: RailColors.softGreen,
      surface: RailColors.surface,
      onSurface: RailColors.ink,
      error: RailColors.error,
    ),
    dividerTheme: const DividerThemeData(color: RailColors.divider),
    appBarTheme: AppBarTheme(
      backgroundColor: RailColors.background,
      foregroundColor: RailColors.ink,
      elevation: 0,
      scrolledUnderElevation: 0,
      centerTitle: false,
      titleTextStyle: RailText.title(19),
    ),
    elevatedButtonTheme: ElevatedButtonThemeData(
      style: ElevatedButton.styleFrom(
        backgroundColor: RailColors.action,
        foregroundColor: Colors.white,
        disabledBackgroundColor: RailColors.border,
        disabledForegroundColor: RailColors.secondary,
        elevation: 0,
        minimumSize: const Size(64, 54),
        shape: const StadiumBorder(),
        textStyle: buttonText,
      ),
    ),
    outlinedButtonTheme: OutlinedButtonThemeData(
      style: OutlinedButton.styleFrom(
        backgroundColor: RailColors.surface,
        foregroundColor: RailColors.ink,
        side: const BorderSide(color: Color(0xFFD6DBD5)),
        minimumSize: const Size(64, 50),
        shape: const StadiumBorder(),
        textStyle: buttonText,
      ),
    ),
    textButtonTheme: TextButtonThemeData(
      style: TextButton.styleFrom(
        foregroundColor: RailColors.greenDark,
        minimumSize: const Size(44, 44),
        textStyle: buttonText,
      ),
    ),
    inputDecorationTheme: InputDecorationThemeData(
      filled: true,
      fillColor: RailColors.surface,
      contentPadding:
          const EdgeInsets.symmetric(horizontal: 16, vertical: 16),
      hintStyle: RailText.body(14, color: RailColors.secondary),
      prefixIconColor: RailColors.greenDark,
      border: field(RailColors.border),
      enabledBorder: field(RailColors.border),
      focusedBorder: field(RailColors.emerald, 1.5),
    ),
    snackBarTheme: SnackBarThemeData(
      backgroundColor: RailColors.ink,
      behavior: SnackBarBehavior.floating,
      contentTextStyle: RailText.body(14, color: Colors.white),
    ),
    dialogTheme: DialogThemeData(
      backgroundColor: RailColors.surface,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(24)),
      titleTextStyle: RailText.title(19),
    ),
  );
}

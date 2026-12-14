import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../services/api_client.dart';
import 'rail_widgets.dart';

/// Charge des données du backend et affiche : le chargement, l'erreur avec
/// « Réessayer », ou le contenu. Avec [every], recharge régulièrement (polling).
class LoadView<T> extends StatefulWidget {
  const LoadView({
    super.key,
    required this.load,
    required this.builder,
    this.every,
  });

  final Future<T> Function() load;
  final Widget Function(
      BuildContext context, T data, Future<void> Function() reload) builder;
  final Duration? every;

  @override
  State<LoadView<T>> createState() => _LoadViewState<T>();
}

class _LoadViewState<T> extends State<LoadView<T>> {
  T? _data;
  bool _loaded = false;
  String? _error;
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _reload();
    final every = widget.every;
    if (every != null) {
      _timer = Timer.periodic(every, (_) {
        // Pas d'appel tant qu'un autre écran cache celui-ci
        if (ModalRoute.of(context)?.isCurrent ?? true) _reload();
      });
    }
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  Future<void> _reload() async {
    try {
      final data = await widget.load();
      if (!mounted) return;
      setState(() {
        _data = data;
        _loaded = true;
        _error = null;
      });
    } on ApiException catch (e) {
      if (mounted) setState(() => _error = e.message);
    }
  }

  @override
  Widget build(BuildContext context) {
    final error = _error == null
        ? null
        : Padding(
            padding: const EdgeInsets.all(8),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                RailNote(_error!, icon: Icons.cloud_off_outlined),
                TextButton(onPressed: _reload, child: const Text('Réessayer')),
              ],
            ),
          );
    if (!_loaded) {
      return Center(
        child: error ??
            const Padding(
              padding: EdgeInsets.all(24),
              child: CircularProgressIndicator(),
            ),
      );
    }
    // En cas d'échec d'un rechargement, les dernières données restent visibles
    return Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        ?error,
        Flexible(child: widget.builder(context, _data as T, _reload)),
      ],
    );
  }
}

/// Exécute une action vers le backend ; affiche l'erreur en bas d'écran.
/// Renvoie true si l'action a réussi.
Future<bool> runAction(
    BuildContext context, Future<dynamic> Function() action) async {
  final messenger = ScaffoldMessenger.of(context);
  try {
    await action();
    return true;
  } on ApiException catch (e) {
    messenger.showSnackBar(SnackBar(content: Text(e.message)));
    return false;
  }
}

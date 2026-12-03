import 'package:flutter/foundation.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../models/event_model.dart';
import '../models/registration_model.dart';

class LocalStorageService extends ChangeNotifier {
  LocalStorageService._();
  static final LocalStorageService instance = LocalStorageService._();

  static const String _favouritesKey = 'comp1786_favourite_events_v1';
  static const String _registrationsKey = 'comp1786_registrations_v1';

  final Set<String> _favouriteKeys = <String>{};
  final Map<String, RegistrationModel> _registrations =
  <String, RegistrationModel>{};

  bool _initialized = false;

  Set<String> get favouriteKeys => Set<String>.unmodifiable(_favouriteKeys);

  List<RegistrationModel> get registrations =>
      _registrations.values.toList().reversed.toList();

  Future<void> init() async {
    if (_initialized) return;
    final prefs = await SharedPreferences.getInstance();

    final favList = prefs.getStringList(_favouritesKey) ?? const <String>[];
    _favouriteKeys
      ..clear()
      ..addAll(favList);

    final regList = prefs.getStringList(_registrationsKey) ?? const <String>[];
    _registrations.clear();
    for (final raw in regList) {
      try {
        final model = RegistrationModel.fromJson(raw);
        if (model.eventKey.isNotEmpty) {
          _registrations[model.eventKey] = model;
        }
      } catch (_) {}
    }

    _initialized = true;
    notifyListeners();
  }

  bool isFavourite(EventModel event) {
    return _favouriteKeys.contains(event.docId) ||
        _favouriteKeys.contains(event.id);
  }

  Future<void> toggleFavourite(EventModel event) async {
    await init();
    final key = event.docId;

    if (_favouriteKeys.contains(key) || _favouriteKeys.contains(event.id)) {
      _favouriteKeys.remove(key);
      _favouriteKeys.remove(event.id);
    } else {
      _favouriteKeys.add(key);
    }

    notifyListeners();
    final prefs = await SharedPreferences.getInstance();
    await prefs.setStringList(_favouritesKey, _favouriteKeys.toList());
  }

  bool isRegistered(EventModel event) {
    return _registrations.containsKey(event.docId) ||
        _registrations.containsKey(event.id);
  }

  Future<void> registerForEvent(EventModel event) async {
    await init();
    final key = event.docId;
    _registrations[key] = RegistrationModel(
      eventKey: key,
      eventId: event.id,
      eventName: event.name,
      eventDate: event.date,
      eventLocation: event.location,
      eventOrganiser: event.organiser,
      registeredAt: DateTime.now().toIso8601String(),
    );

    notifyListeners();
    await _persistRegistrations();
  }

  Future<void> cancelRegistration(String eventKey) async {
    await init();
    _registrations.remove(eventKey);
    notifyListeners();
    await _persistRegistrations();
  }

  Future<void> _persistRegistrations() async {
    final prefs = await SharedPreferences.getInstance();
    final encoded = _registrations.values.map((e) => e.toJson()).toList();
    await prefs.setStringList(_registrationsKey, encoded);
  }
}
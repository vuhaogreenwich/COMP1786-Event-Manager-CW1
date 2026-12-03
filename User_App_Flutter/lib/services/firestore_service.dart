import 'package:cloud_firestore/cloud_firestore.dart';

import '../models/event_model.dart';

class FirestoreService {
  FirestoreService._();
  static final FirestoreService instance = FirestoreService._();

  static const String eventsCollection = 'events';
  final FirebaseFirestore _firestore = FirebaseFirestore.instance;

  Stream<List<EventModel>> watchEvents() {
    return _firestore.collection(eventsCollection).snapshots().map((snapshot) {
      final events = snapshot.docs
          .map((doc) => EventModel.fromFirestore(doc.id, doc.data()))
          .toList();

      events.sort((a, b) => a.name.toLowerCase().compareTo(b.name.toLowerCase()));
      return events;
    });
  }

  List<EventModel> filterEvents(
      List<EventModel> events, {
        String query = '',
        String selectedType = 'All',
      }) {
    final normalizedQuery = query.trim().toLowerCase();
    final normalizedType = selectedType.trim().toLowerCase();

    return events.where((event) {
      final matchesType = normalizedType == 'all' ||
          event.type.trim().toLowerCase() == normalizedType;

      if (!matchesType) return false;
      if (normalizedQuery.isEmpty) return true;

      return event.name.toLowerCase().contains(normalizedQuery) ||
          event.date.toLowerCase().contains(normalizedQuery) ||
          event.location.toLowerCase().contains(normalizedQuery) ||
          event.organiser.toLowerCase().contains(normalizedQuery);
    }).toList();
  }
}
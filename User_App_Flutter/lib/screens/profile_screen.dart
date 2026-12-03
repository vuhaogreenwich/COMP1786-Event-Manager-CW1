import 'package:flutter/material.dart';

import '../services/firestore_service.dart';
import '../services/local_storage_service.dart';

class ProfileScreen extends StatelessWidget {
  const ProfileScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final storage = LocalStorageService.instance;

    return ListenableBuilder(
      listenable: storage,
      builder: (context, _) {
        return SafeArea(
          child: ListView(
            padding: const EdgeInsets.all(16),
            children: [
              Text(
                'Profile',
                style: Theme.of(context).textTheme.headlineMedium?.copyWith(
                  fontWeight: FontWeight.bold,
                ),
              ),
              const SizedBox(height: 16),
              const Card(
                child: ListTile(
                  leading: Icon(Icons.cloud_done),
                  title: Text('Cloud Firestore Collection'),
                  subtitle: Text(FirestoreService.eventsCollection),
                ),
              ),
              Card(
                child: ListTile(
                  leading: const Icon(Icons.bookmark),
                  title: const Text('Favourite Events'),
                  subtitle: Text('${storage.favouriteKeys.length} saved event(s)'),
                ),
              ),
              Card(
                child: ListTile(
                  leading: const Icon(Icons.confirmation_number),
                  title: const Text('Registered Tickets'),
                  subtitle: Text('${storage.registrations.length} ticket(s)'),
                ),
              ),
            ],
          ),
        );
      },
    );
  }
}
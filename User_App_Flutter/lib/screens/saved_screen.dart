import 'package:flutter/material.dart';

import '../models/event_model.dart';
import '../services/firestore_service.dart';
import '../services/local_storage_service.dart';

class SavedScreen extends StatelessWidget {
  final VoidCallback onExploreEvents;

  const SavedScreen({
    super.key,
    required this.onExploreEvents,
  });

  @override
  Widget build(BuildContext context) {
    final firestoreService = FirestoreService.instance;
    final localStorage = LocalStorageService.instance;

    return ListenableBuilder(
      listenable: localStorage,
      builder: (context, _) {
        return SafeArea(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Padding(
                padding: const EdgeInsets.fromLTRB(16, 16, 16, 8),
                child: Text(
                  'Favourite Events',
                  style: Theme.of(context).textTheme.headlineMedium?.copyWith(
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ),
              Expanded(
                child: StreamBuilder<List<EventModel>>(
                  stream: firestoreService.watchEvents(),
                  builder: (context, snapshot) {
                    if (snapshot.connectionState == ConnectionState.waiting &&
                        !snapshot.hasData) {
                      return const Center(child: CircularProgressIndicator());
                    }

                    final allEvents = snapshot.data ?? const <EventModel>[];
                    final favourites =
                    allEvents.where(localStorage.isFavourite).toList();

                    if (favourites.isEmpty) {
                      return Center(
                        child: Column(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            const Text('No favourite events saved yet.'),
                            const SizedBox(height: 12),
                            FilledButton(
                              onPressed: onExploreEvents,
                              child: const Text('Explore Events'),
                            ),
                          ],
                        ),
                      );
                    }

                    return ListView.builder(
                      padding: const EdgeInsets.all(16),
                      itemCount: favourites.length,
                      itemBuilder: (context, index) {
                        final event = favourites[index];
                        return Card(
                          margin: const EdgeInsets.only(bottom: 12),
                          child: ListTile(
                            title: Text(
                              event.name,
                              style:
                              const TextStyle(fontWeight: FontWeight.bold),
                            ),
                            subtitle: Text(
                              'Date: ${event.date}\nLocation: ${event.location}',
                            ),
                            isThreeLine: true,
                            trailing: IconButton(
                              icon: const Icon(Icons.bookmark_remove),
                              tooltip: 'Remove from favourites',
                              onPressed: () =>
                                  localStorage.toggleFavourite(event),
                            ),
                          ),
                        );
                      },
                    );
                  },
                ),
              ),
            ],
          ),
        );
      },
    );
  }
}
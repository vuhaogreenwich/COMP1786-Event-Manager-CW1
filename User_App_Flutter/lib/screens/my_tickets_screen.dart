import 'package:flutter/material.dart';

import '../services/local_storage_service.dart';

class MyTicketsScreen extends StatelessWidget {
  final VoidCallback onExploreEvents;

  const MyTicketsScreen({
    super.key,
    required this.onExploreEvents,
  });

  @override
  Widget build(BuildContext context) {
    final localStorage = LocalStorageService.instance;

    return ListenableBuilder(
      listenable: localStorage,
      builder: (context, _) {
        final tickets = localStorage.registrations;

        return SafeArea(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Padding(
                padding: const EdgeInsets.fromLTRB(16, 16, 16, 8),
                child: Text(
                  'My Tickets',
                  style: Theme.of(context).textTheme.headlineMedium?.copyWith(
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ),
              Expanded(
                child: tickets.isEmpty
                    ? Center(
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      const Text(
                        'You have not registered for any events yet.',
                      ),
                      const SizedBox(height: 12),
                      FilledButton(
                        onPressed: onExploreEvents,
                        child: const Text('Browse Events'),
                      ),
                    ],
                  ),
                )
                    : ListView.builder(
                  padding: const EdgeInsets.all(16),
                  itemCount: tickets.length,
                  itemBuilder: (context, index) {
                    final ticket = tickets[index];
                    return Card(
                      margin: const EdgeInsets.only(bottom: 12),
                      child: ListTile(
                        leading: const Icon(Icons.confirmation_number),
                        title: Text(
                          ticket.eventName,
                          style: const TextStyle(
                            fontWeight: FontWeight.bold,
                          ),
                        ),
                        subtitle: Text(
                          'Date: ${ticket.eventDate}\nLocation: ${ticket.eventLocation}',
                        ),
                        isThreeLine: true,
                        trailing: TextButton(
                          onPressed: () => localStorage
                              .cancelRegistration(ticket.eventKey),
                          child: const Text('Cancel'),
                        ),
                      ),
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
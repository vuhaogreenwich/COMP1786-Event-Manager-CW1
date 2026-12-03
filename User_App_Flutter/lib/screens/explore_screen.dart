import 'package:flutter/material.dart';

import '../models/event_model.dart';
import '../services/firestore_service.dart';
import '../services/local_storage_service.dart';

class ExploreScreen extends StatefulWidget {
  const ExploreScreen({super.key});

  @override
  State<ExploreScreen> createState() => _ExploreScreenState();
}

class _ExploreScreenState extends State<ExploreScreen> {
  final TextEditingController _searchController = TextEditingController();
  final FirestoreService _firestoreService = FirestoreService.instance;
  final LocalStorageService _localStorage = LocalStorageService.instance;

  String _searchQuery = '';
  String _selectedType = 'All';

  static const List<String> _categories = [
    'All',
    'Conference',
    'Workshop',
    'Seminar',
    'Social',
    'Technology',
    'Business',
    'Music',
    'Other',
  ];

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  void _showEventDetail(BuildContext context, EventModel event) {
    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      builder: (_) {
        return ListenableBuilder(
          listenable: _localStorage,
          builder: (context, __) {
            final isFav = _localStorage.isFavourite(event);
            final isReg = _localStorage.isRegistered(event);

            return DraggableScrollableSheet(
              expand: false,
              initialChildSize: 0.75,
              maxChildSize: 0.92,
              minChildSize: 0.45,
              builder: (context, scrollController) {
                return ListView(
                  controller: scrollController,
                  padding: const EdgeInsets.all(16),
                  children: [
                    Row(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Expanded(
                          child: Text(
                            event.name,
                            style: Theme.of(context).textTheme.headlineSmall,
                          ),
                        ),
                        IconButton(
                          icon: Icon(
                            isFav ? Icons.bookmark : Icons.bookmark_border,
                          ),
                          tooltip: isFav
                              ? 'Remove from favourites'
                              : 'Add to favourites',
                          onPressed: () => _localStorage.toggleFavourite(event),
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        if (event.type.isNotEmpty) Chip(label: Text(event.type)),
                        if (event.status.isNotEmpty)
                          Chip(label: Text(event.status)),
                      ],
                    ),
                    const SizedBox(height: 12),
                    _DetailLine(
                      icon: Icons.calendar_today,
                      label: 'Date',
                      value: event.date,
                    ),
                    _DetailLine(
                      icon: Icons.location_on,
                      label: 'Location',
                      value: event.location,
                    ),
                    _DetailLine(
                      icon: Icons.person,
                      label: 'Organiser',
                      value: event.organiser,
                    ),
                    _DetailLine(
                      icon: Icons.email,
                      label: 'Email',
                      value: event.email,
                    ),
                    _DetailLine(
                      icon: Icons.phone,
                      label: 'Phone',
                      value: event.phone,
                    ),
                    if (event.description.isNotEmpty) ...[
                      const SizedBox(height: 12),
                      Text(
                        'Description',
                        style: Theme.of(context).textTheme.titleMedium,
                      ),
                      const SizedBox(height: 4),
                      Text(event.description),
                    ],
                    const SizedBox(height: 16),
                    Text(
                      'Sessions (${event.sessions.length})',
                      style: Theme.of(context).textTheme.titleMedium,
                    ),
                    const SizedBox(height: 8),
                    if (event.sessions.isEmpty)
                      const Text('No sessions available for this event.')
                    else
                      ...event.sessions.map(
                            (s) => Card(
                          margin: const EdgeInsets.only(bottom: 8),
                          child: ListTile(
                            title: Text(
                              s.name.isEmpty ? 'Session' : s.name,
                              style:
                              const TextStyle(fontWeight: FontWeight.w600),
                            ),
                            subtitle: Text(
                              [
                                if (s.time.isNotEmpty) 'Time: ${s.time}',
                                if (s.room.isNotEmpty) 'Room: ${s.room}',
                                if (s.speaker.isNotEmpty)
                                  'Speaker: ${s.speaker}',
                                if (s.description.isNotEmpty) s.description,
                              ].join(' • '),
                            ),
                            trailing: Text(s.type),
                          ),
                        ),
                      ),
                    const SizedBox(height: 16),
                    FilledButton.icon(
                      onPressed: isReg
                          ? null
                          : () async {
                        await _localStorage.registerForEvent(event);
                        if (context.mounted) {
                          ScaffoldMessenger.of(context).showSnackBar(
                            SnackBar(
                              content: Text('Registered for ${event.name}'),
                            ),
                          );
                        }
                      },
                      icon: Icon(
                        isReg
                            ? Icons.check_circle
                            : Icons.confirmation_number_outlined,
                      ),
                      label: Text(isReg ? 'Already Registered' : 'Register'),
                    ),
                  ],
                );
              },
            );
          },
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _localStorage,
      builder: (context, _) {
        return SafeArea(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Padding(
                padding: const EdgeInsets.fromLTRB(16, 16, 16, 8),
                child: Text(
                  'Explore Events',
                  style: Theme.of(context).textTheme.headlineMedium?.copyWith(
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ),
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 16),
                child: TextField(
                  controller: _searchController,
                  decoration: InputDecoration(
                    hintText: 'Search by event name or date (DD/MM/YYYY)...',
                    prefixIcon: const Icon(Icons.search),
                    suffixIcon: _searchQuery.isEmpty
                        ? null
                        : IconButton(
                      icon: const Icon(Icons.clear),
                      onPressed: () {
                        _searchController.clear();
                        setState(() => _searchQuery = '');
                      },
                    ),
                    border: const OutlineInputBorder(),
                  ),
                  onChanged: (value) => setState(() => _searchQuery = value),
                ),
              ),
              const SizedBox(height: 10),
              SizedBox(
                height: 40,
                child: ListView.separated(
                  padding: const EdgeInsets.symmetric(horizontal: 16),
                  scrollDirection: Axis.horizontal,
                  itemCount: _categories.length,
                  separatorBuilder: (_, __) => const SizedBox(width: 8),
                  itemBuilder: (context, index) {
                    final category = _categories[index];
                    final isSelected = _selectedType == category;
                    return ChoiceChip(
                      label: Text(category),
                      selected: isSelected,
                      onSelected: (_) =>
                          setState(() => _selectedType = category),
                    );
                  },
                ),
              ),
              const SizedBox(height: 8),
              Expanded(
                child: StreamBuilder<List<EventModel>>(
                  stream: _firestoreService.watchEvents(),
                  builder: (context, snapshot) {
                    if (snapshot.connectionState == ConnectionState.waiting &&
                        !snapshot.hasData) {
                      return const Center(child: CircularProgressIndicator());
                    }

                    if (snapshot.hasError) {
                      return Center(
                        child: Padding(
                          padding: const EdgeInsets.all(16),
                          child:
                          Text('Error loading events: ${snapshot.error}'),
                        ),
                      );
                    }

                    final allEvents = snapshot.data ?? const <EventModel>[];
                    final filteredEvents = _firestoreService.filterEvents(
                      allEvents,
                      query: _searchQuery,
                      selectedType: _selectedType,
                    );

                    if (filteredEvents.isEmpty) {
                      return const Center(
                        child: Text('No events match your search or filter.'),
                      );
                    }

                    return ListView.builder(
                      padding: const EdgeInsets.fromLTRB(16, 4, 16, 16),
                      itemCount: filteredEvents.length,
                      itemBuilder: (context, index) {
                        final event = filteredEvents[index];
                        final isFav = _localStorage.isFavourite(event);
                        final isReg = _localStorage.isRegistered(event);

                        return Card(
                          margin: const EdgeInsets.only(bottom: 12),
                          child: InkWell(
                            onTap: () => _showEventDetail(context, event),
                            child: Padding(
                              padding: const EdgeInsets.all(14),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Row(
                                    children: [
                                      if (event.type.isNotEmpty)
                                        Chip(
                                          label: Text(event.type),
                                          visualDensity: VisualDensity.compact,
                                        ),
                                      if (event.status.isNotEmpty) ...[
                                        const SizedBox(width: 8),
                                        Chip(
                                          label: Text(event.status),
                                          visualDensity: VisualDensity.compact,
                                        ),
                                      ],
                                      const Spacer(),
                                      IconButton(
                                        icon: Icon(
                                          isFav
                                              ? Icons.bookmark
                                              : Icons.bookmark_border,
                                        ),
                                        onPressed: () =>
                                            _localStorage.toggleFavourite(event),
                                      ),
                                    ],
                                  ),
                                  const SizedBox(height: 4),
                                  Text(
                                    event.name,
                                    style: Theme.of(context)
                                        .textTheme
                                        .titleMedium
                                        ?.copyWith(fontWeight: FontWeight.bold),
                                  ),
                                  if (event.description.isNotEmpty) ...[
                                    const SizedBox(height: 4),
                                    Text(
                                      event.description,
                                      maxLines: 2,
                                      overflow: TextOverflow.ellipsis,
                                    ),
                                  ],
                                  const SizedBox(height: 8),
                                  if (event.date.isNotEmpty)
                                    Text('Date: ${event.date}'),
                                  if (event.location.isNotEmpty)
                                    Text('Location: ${event.location}'),
                                  if (event.organiser.isNotEmpty)
                                    Text('Organiser: ${event.organiser}'),
                                  const SizedBox(height: 10),
                                  Row(
                                    mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                    children: [
                                      Text(
                                        'Sessions: ${event.sessions.length}',
                                        style: Theme.of(context)
                                            .textTheme
                                            .bodySmall,
                                      ),
                                      FilledButton(
                                        onPressed: isReg
                                            ? null
                                            : () async {
                                          await _localStorage
                                              .registerForEvent(event);
                                          if (context.mounted) {
                                            ScaffoldMessenger.of(context)
                                                .showSnackBar(
                                              SnackBar(
                                                content: Text(
                                                  'Registered for ${event.name}',
                                                ),
                                              ),
                                            );
                                          }
                                        },
                                        child: Text(
                                          isReg ? 'Registered' : 'Register',
                                        ),
                                      ),
                                    ],
                                  ),
                                ],
                              ),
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

class _DetailLine extends StatelessWidget {
  final IconData icon;
  final String label;
  final String value;

  const _DetailLine({
    required this.icon,
    required this.label,
    required this.value,
  });

  @override
  Widget build(BuildContext context) {
    if (value.trim().isEmpty) return const SizedBox.shrink();
    return Padding(
      padding: const EdgeInsets.only(bottom: 6),
      child: Row(
        children: [
          Icon(icon, size: 18),
          const SizedBox(width: 8),
          Text('$label: ', style: const TextStyle(fontWeight: FontWeight.w600)),
          Expanded(child: Text(value)),
        ],
      ),
    );
  }
}
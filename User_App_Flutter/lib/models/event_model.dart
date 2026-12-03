class SessionModel {
  final String id;
  final String name;
  final String time;
  final String speaker;
  final String room;
  final String type;
  final String description;

  const SessionModel({
    required this.id,
    required this.name,
    required this.time,
    required this.speaker,
    required this.room,
    required this.type,
    required this.description,
  });

  factory SessionModel.fromMap(Map<String, dynamic> map, {int index = 0}) {
    final rawId = map['id'];
    return SessionModel(
      id: rawId != null ? rawId.toString() : 'session_$index',
      name: (map['name'] ?? '').toString().trim(),
      time: (map['time'] ?? '').toString().trim(),
      speaker: (map['speaker'] ?? '').toString().trim(),
      room: (map['room'] ?? '').toString().trim(),
      type: (map['type'] ?? 'General').toString().trim(),
      description: (map['description'] ?? '').toString().trim(),
    );
  }
}

class EventModel {
  final String docId;
  final String id;
  final String name;
  final String date;
  final String location;
  final String organiser;
  final String type;
  final String status;
  final String description;
  final String email;
  final String phone;
  final List<SessionModel> sessions;

  const EventModel({
    required this.docId,
    required this.id,
    required this.name,
    required this.date,
    required this.location,
    required this.organiser,
    required this.type,
    required this.status,
    required this.description,
    required this.email,
    required this.phone,
    required this.sessions,
  });

  factory EventModel.fromFirestore(String docId, Map<String, dynamic> data) {
    final rawSessions = data['sessions'];
    final parsedSessions = <SessionModel>[];

    if (rawSessions is List) {
      for (int i = 0; i < rawSessions.length; i++) {
        final item = rawSessions[i];
        if (item is Map<String, dynamic>) {
          parsedSessions.add(SessionModel.fromMap(item, index: i));
        } else if (item is Map) {
          parsedSessions.add(
            SessionModel.fromMap(Map<String, dynamic>.from(item), index: i),
          );
        }
      }
    }

    final rawId = data['id'];
    return EventModel(
      docId: docId,
      id: rawId != null ? rawId.toString() : docId,
      name: (data['name'] ?? 'Untitled Event').toString().trim(),
      date: (data['date'] ?? '').toString().trim(),
      location: (data['location'] ?? '').toString().trim(),
      organiser: (data['organiser'] ?? '').toString().trim(),
      type: (data['type'] ?? 'General').toString().trim(),
      status: (data['status'] ?? 'Upcoming').toString().trim(),
      description: (data['description'] ?? '').toString().trim(),
      email: (data['email'] ?? '').toString().trim(),
      phone: (data['phone'] ?? '').toString().trim(),
      sessions: parsedSessions,
    );
  }
}
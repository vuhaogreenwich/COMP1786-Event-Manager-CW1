import 'dart:convert';

class RegistrationModel {
  final String eventKey;
  final String eventId;
  final String eventName;
  final String eventDate;
  final String eventLocation;
  final String eventOrganiser;
  final String registeredAt;

  const RegistrationModel({
    required this.eventKey,
    required this.eventId,
    required this.eventName,
    required this.eventDate,
    required this.eventLocation,
    required this.eventOrganiser,
    required this.registeredAt,
  });

  Map<String, dynamic> toMap() {
    return {
      'eventKey': eventKey,
      'eventId': eventId,
      'eventName': eventName,
      'eventDate': eventDate,
      'eventLocation': eventLocation,
      'eventOrganiser': eventOrganiser,
      'registeredAt': registeredAt,
    };
  }

  factory RegistrationModel.fromMap(Map<String, dynamic> map) {
    return RegistrationModel(
      eventKey: (map['eventKey'] ?? map['eventId'] ?? '').toString(),
      eventId: (map['eventId'] ?? '').toString(),
      eventName: (map['eventName'] ?? 'Untitled Event').toString(),
      eventDate: (map['eventDate'] ?? '').toString(),
      eventLocation: (map['eventLocation'] ?? '').toString(),
      eventOrganiser: (map['eventOrganiser'] ?? '').toString(),
      registeredAt: (map['registeredAt'] ?? '').toString(),
    );
  }

  String toJson() => jsonEncode(toMap());

  factory RegistrationModel.fromJson(String source) =>
      RegistrationModel.fromMap(jsonDecode(source) as Map<String, dynamic>);
}
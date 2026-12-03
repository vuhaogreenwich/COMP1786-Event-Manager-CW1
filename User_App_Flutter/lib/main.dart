import 'package:firebase_core/firebase_core.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';

import 'screens/home_shell.dart';
import 'services/local_storage_service.dart';
import 'theme/app_theme.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  if (kIsWeb) {
    await Firebase.initializeApp(
      options: const FirebaseOptions(
        apiKey: 'AIzaSyBphBcYu8cwRj891S3mjv0NYsFS7_3eG_I',
        appId: '1:166414687354:web:dbce6ce08b2bddf0f16fc3',
        messagingSenderId: '166414687354',
        projectId: 'eventmanagercomp1786-6acd3',
        authDomain: 'eventmanagercomp1786-6acd3.firebaseapp.com',
        storageBucket: 'eventmanagercomp1786-6acd3.firebasestorage.app',
        measurementId: 'G-ZW7J6L8E5Y',
      ),
    );
  } else {
    await Firebase.initializeApp();
  }

  await LocalStorageService.instance.init();
  runApp(const EventManagerApp());
}

class EventManagerApp extends StatelessWidget {
  const EventManagerApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Event Manager',
      debugShowCheckedModeBanner: false,
      theme: AppTheme.lightTheme,
      home: const HomeShell(),
    );
  }
}
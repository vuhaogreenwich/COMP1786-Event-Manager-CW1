COMP1786 - Mobile Application Design and Development (CW1)
Student: Tran Vu Hao
Student ID: GCS210740

1. Folder Contents
- Admin_App_Android: Native Android app (Java, SQLite, Firebase Firestore)
- User_App_Flutter: Cross-platform User app (Flutter/Dart, Firebase Firestore, SharedPreferences)

2. How to Run the Admin App (Android)
- Open Android Studio and select "Open" -> choose the "Admin_App_Android" folder.
- Wait for Gradle sync to complete (uses Java 11+ and Android SDK API 24+).
- Make sure "google-services.json" is inside the "app/" folder (already included).
- Select an Android Emulator or connected phone and click Run.
- Note: Events and sessions are saved locally in SQLite. Tap "Upload / Sync to Cloud" on the main screen (requires internet) to sync data with Firebase Firestore.

3. How to Run the User App (Flutter)
- Open the "User_App_Flutter" folder in terminal or VS Code / Android Studio.
- Run "flutter pub get" to install dependencies.
- Run "flutter run" and pick a target device (Android emulator, iOS simulator, or Chrome).
- Note: This app reads live events from the same Firebase Firestore database ("events" collection) and saves favourites and booked tickets locally on the device.

4. Extra Features (Admin App)
- Export Schedule: Saves a .txt schedule file for an event to the device's Downloads folder.
- Session QR Code: Generates a QR code displaying session details (built with ZXing).
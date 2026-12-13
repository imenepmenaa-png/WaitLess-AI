// Adresse du backend. Pour en changer sans modifier le code :
// flutter run --dart-define=API_BASE_URL=http://192.168.1.10:8081
const String apiBaseUrl = String.fromEnvironment(
  'API_BASE_URL',
  defaultValue: 'http://localhost:8081',
);

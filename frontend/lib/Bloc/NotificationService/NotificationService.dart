import 'package:flutter_local_notifications/flutter_local_notifications.dart';
import 'package:timezone/data/latest_all.dart' as tz;
import 'package:timezone/timezone.dart' as tz;

class NotificationService {
  static final NotificationService _instance = NotificationService._internal();

  factory NotificationService() => _instance;

  static final int morningId = 0x321;
  static final int afternoonId = 0x322;
  static final int dinnerId = 0x323;
  static final String channelName = 'com.appluad.fitbite';
  static final String channelDescription = 'Notification from Fitbite';

  NotificationService._internal();

  final FlutterLocalNotificationsPlugin _notificationsPlugin =
      FlutterLocalNotificationsPlugin();

  Future<void> init() async {
    tz.initializeTimeZones();

    const AndroidInitializationSettings initializationSettingsAndroid =
        AndroidInitializationSettings('@mipmap/ic_launcher');
    final DarwinInitializationSettings initializationSettingsIOS =
        DarwinInitializationSettings(
      requestSoundPermission: false,
      requestBadgePermission: false,
      requestAlertPermission: false,
    );
    final InitializationSettings initializationSettings =
        InitializationSettings(
      android: initializationSettingsAndroid,
      iOS: initializationSettingsIOS,
    );

    await _notificationsPlugin.initialize(initializationSettings);
  }

  String getCurrentTimeZone() {
    return tz.local.name;
  }

  Future<void> cancelAllNotifications() async {
    await _notificationsPlugin.cancelAll();
  }
  
  Future<void> scheduleNotifications(
      {int morningHour = 8, int afternoonHour = 13, int dinnerHour = 21}) async {
    final tz.Location location = tz.getLocation(getCurrentTimeZone());

    await _scheduleDailyNotification(morningId, morningHour, 0, location,
        "Morning Reminder", "Start your day strong!");
    await _scheduleDailyNotification(afternoonId, afternoonHour, 0, location,
        "Afternoon Check-in", "Time for an afternoon boost!");
    await _scheduleDailyNotification(dinnerId, dinnerHour, 0, location,
        "Dinner Time", "Don't forget to log your dinner!");
  }

  Future<void> _scheduleDailyNotification(int notificationId, int hour,
      int minute, tz.Location location, String title, String message) async {

    DateTime selectedTime = DateTime.now();
    selectedTime = DateTime(selectedTime.year, selectedTime.month, selectedTime.day, hour, minute);

    print(selectedTime.isBefore(DateTime.now()));
    if (selectedTime.isBefore(DateTime.now())) {
      selectedTime = selectedTime.add(const Duration(days: 1));
    }
    final tz.TZDateTime scheduledTime = tz.TZDateTime.from(selectedTime, tz.local);
    print(scheduledTime);
    print(selectedTime);

    // tz.TZDateTime now = tz.TZDateTime.now(tz.getLocation(getCurrentTimeZone()));
    // tz.TZDateTime scheduledTime =
    //     tz.TZDateTime(location, now.year, now.month, now.day, hour, minute);

    try {
      await _notificationsPlugin.zonedSchedule(
        notificationId,
        title, message, scheduledTime, _notificationDetails(),
        matchDateTimeComponents: DateTimeComponents.time,
        androidScheduleMode: AndroidScheduleMode.exactAllowWhileIdle,
      );
      print('Notification scheduled: $title at $scheduledTime');
    } catch (e) {
      print('Error scheduling notification: $e');
    }
  }

  NotificationDetails _notificationDetails() {
    return NotificationDetails(
      android: AndroidNotificationDetails(
        morningId.toString(),
        channelName,
        channelDescription: channelDescription,
        importance: Importance.max,
        priority: Priority.high,
        showWhen: false,
        enableLights: true,
        enableVibration: true,
      ),
      iOS: DarwinNotificationDetails(presentAlert: true, presentSound: true),
    );
  }
}

import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:fitbite/Bloc/NotificationService/NotificationService.dart';

class NotificationsView extends StatefulWidget {
  const NotificationsView({super.key});

  @override
  _NotificationsViewState createState() => _NotificationsViewState();
}

class _NotificationsViewState extends State<NotificationsView> {
  bool _notificationsEnabled = true;
  int? _breakfastReminderTime;
  int? _lunchReminderTime;
  int? _dinnerReminderTime;

  @override
  void initState() {
    super.initState();
    _loadPreferences();
  }

  Future<void> _loadPreferences() async {
    final prefs = await SharedPreferences.getInstance();
    setState(() {
      _notificationsEnabled = prefs.getBool('notificationsEnabled') ?? true;
      // Use ?? to provide default values if the preferences are null
      _breakfastReminderTime = prefs.getInt('breakfastReminderTime') ?? 8;
      _lunchReminderTime = prefs.getInt('lunchReminderTime') ?? 13;
      _dinnerReminderTime = prefs.getInt('dinnerReminderTime') ?? 21;
    });

    // Schedule notifications after loading preferences
    if (_notificationsEnabled) {
      _scheduleInitialNotifications();
    }
  }

  Future<void> _savePreferences() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool('notificationsEnabled', _notificationsEnabled);
    if (_breakfastReminderTime != null) {
      await prefs.setInt('breakfastReminderTime', _breakfastReminderTime!);
    } else {
      await prefs.remove('breakfastReminderTime');
    }
    if (_lunchReminderTime != null) {
      await prefs.setInt('lunchReminderTime', _lunchReminderTime!);
    } else {
      await prefs.remove('lunchReminderTime');
    }
    if (_dinnerReminderTime != null) {
      await prefs.setInt('dinnerReminderTime', _dinnerReminderTime!);
    } else {
      await prefs.remove('dinnerReminderTime');
    }
  }

  Future<void> _scheduleInitialNotifications() async {
    await NotificationService().scheduleNotifications(
      morningHour: _breakfastReminderTime ?? 8,
      afternoonHour: _lunchReminderTime ?? 13,
      dinnerHour: _dinnerReminderTime ?? 21,
    );
  }

  // In notifications_view.dart
  void _toggleNotifications(bool value) {
    setState(() {
      _notificationsEnabled = value;
      if (!value) {
        //Keep the default value if notifications are turned off
        _breakfastReminderTime = 8;
        _lunchReminderTime = 13;
        _dinnerReminderTime = 21;
        // Cancel all scheduled notifications
        NotificationService().cancelAllNotifications();
      } else {
        // Schedule default notifications if enabled
        _scheduleInitialNotifications();
      }
      _savePreferences();
    });
  }

  void _updateBreakfastReminderTime(int? time) {
    setState(() {
      _breakfastReminderTime = time ?? 8;
    });
    _savePreferences();

    NotificationService().scheduleNotifications(
      morningHour: _breakfastReminderTime!,
      afternoonHour: _lunchReminderTime ?? 13,
      dinnerHour: _dinnerReminderTime ?? 21,
    );
  }

  void _updateLunchReminderTime(int? time) {
    setState(() {
      _lunchReminderTime = time ?? 13;
    });
    _savePreferences();

    NotificationService().scheduleNotifications(
      morningHour: _breakfastReminderTime ?? 8,
      afternoonHour: _lunchReminderTime!,
      dinnerHour: _dinnerReminderTime ?? 21,
    );
  }

  void _updateDinnerReminderTime(int? time) {
    setState(() {
      _dinnerReminderTime = time ?? 21;
    });
    _savePreferences();

    NotificationService().scheduleNotifications(
      morningHour: _breakfastReminderTime ?? 8,
      afternoonHour: _lunchReminderTime ?? 13,
      dinnerHour: _dinnerReminderTime!,
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.black,
      appBar: AppBar(
        title: const Text("Notifications"),
        backgroundColor: Colors.black,
      ),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: SingleChildScrollView(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              _buildSwitchTile(
                title: "Enable Notifications",
                value: _notificationsEnabled,
                onChanged: _toggleNotifications,
              ),
              const SizedBox(height: 10),
              if (_notificationsEnabled) ...[
                _buildMealTile(
                  meal: "Breakfast Meal Reminder",
                  selectedTime: _breakfastReminderTime,
                  updateTime: _updateBreakfastReminderTime,
                  timeOptions: const [
                    DropdownMenuItem(
                        value: 8,
                        child: Text("8:00 AM",
                            style: TextStyle(color: Colors.white))),
                    DropdownMenuItem(
                        value: 9,
                        child: Text("9:00 AM",
                            style: TextStyle(color: Colors.white))),
                    DropdownMenuItem(
                        value: 10,
                        child: Text("10:00 AM",
                            style: TextStyle(color: Colors.white))),
                    DropdownMenuItem(
                        value: 11,
                        child: Text("11:00 AM",
                            style: TextStyle(color: Colors.white))),
                  ],
                ),
                const SizedBox(height: 10),
                _buildMealTile(
                  meal: "Lunch Meal Reminder",
                  selectedTime: _lunchReminderTime,
                  updateTime: _updateLunchReminderTime,
                  timeOptions: const [
                    DropdownMenuItem(
                        value: 12,
                        child: Text("12:00 PM",
                            style: TextStyle(color: Colors.white))),
                    DropdownMenuItem(
                        value: 13,
                        child: Text("1:00 PM",
                            style: TextStyle(color: Colors.white))),
                    DropdownMenuItem(
                        value: 14,
                        child: Text("2:00 PM",
                            style: TextStyle(color: Colors.white))),
                    DropdownMenuItem(
                        value: 15,
                        child: Text("3:00 PM",
                            style: TextStyle(color: Colors.white))),
                  ],
                ),
                const SizedBox(height: 10),
                _buildMealTile(
                  meal: "Dinner Meal Reminder",
                  selectedTime: _dinnerReminderTime,
                  updateTime: _updateDinnerReminderTime,
                  timeOptions: const [
                    DropdownMenuItem(
                        value: 19,
                        child: Text("7:00 PM",
                            style: TextStyle(color: Colors.white))),
                    DropdownMenuItem(
                        value: 20,
                        child: Text("8:00 PM",
                            style: TextStyle(color: Colors.white))),
                    DropdownMenuItem(
                        value: 21,
                        child: Text("9:00 PM",
                            style: TextStyle(color: Colors.white))),
                    DropdownMenuItem(
                        value: 22,
                        child: Text("10:00 PM",
                            style: TextStyle(color: Colors.white))),
                  ],
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildSwitchTile({
    required String title,
    required bool value,
    required Function(bool)? onChanged,
  }) {
    return ListTile(
      tileColor: Colors.white12,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(10)),
      title: Text(
        title,
        style: const TextStyle(color: Colors.white, fontSize: 16),
      ),
      trailing: Switch(
        value: value,
        onChanged: onChanged,
        activeColor: Colors.blueAccent,
      ),
    );
  }

  Widget _buildMealTile({
    required String meal,
    required int? selectedTime,
    required Function(int?) updateTime,
    required List<DropdownMenuItem<int>> timeOptions,
  }) {
    return ListTile(
      tileColor: Colors.white12,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(10)),
      title: Text(
        meal,
        style: const TextStyle(color: Colors.white, fontSize: 16),
      ),
      trailing: DropdownButton<int>(
        value: selectedTime,
        dropdownColor: Colors.grey[900],
        items: timeOptions,
        onChanged: updateTime,
      ),
    );
  }
}
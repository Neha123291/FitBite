import 'package:fitbite/Bloc/NotificationService/NotificationService.dart';
import 'package:fitbite/Views/DiningHall/dining_hall.dart';
import 'package:fitbite/Views/Health/health_view.dart';
import 'package:fitbite/Views/MealEntry/meal_entry.dart';
import 'package:fitbite/Views/Profile/profile_view.dart';
import 'package:flutter/material.dart';
import 'package:permission_handler/permission_handler.dart';

class RootPage extends StatefulWidget {
  @override
  _RootPageState createState() => _RootPageState();
}

class _RootPageState extends State<RootPage> {
  int _selectedIndex = 0;

  final List<Widget> _screens = [
    DiningHalls(),
    const MealEntryView(),
    const HealthView(),
    const ProfileView(),
  ];


  @override
  void initState() {
    // TODO: implement initState
    super.initState();
    Permission.notification.request().then((val){
      print(val.isGranted);
      if(val.isGranted){
        NotificationService().init();
        NotificationService().scheduleNotifications();
      }
    });
  }

  /*
  Handles item tap events in the BottomNavigationBar.
  @param int index - The index of the tapped item.
  @return void
  */
  void _onItemTapped(int index) {
    setState(() {
      _selectedIndex = index;
    });
  }

  /*
    Builds the main widget for the CustomNavBar screen.
    @param BuildContext context - The build context.
    @return Widget - The root widget of the CustomNavBar screen.
    */
  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: _screens[_selectedIndex],
      bottomNavigationBar: Container(
        decoration: BoxDecoration(
          color: Colors.grey[900]!.withOpacity(0.7), // Dark transparent background
          borderRadius: const BorderRadius.only(
            // topLeft: Radius.circular(15),
            // topRight: Radius.circular(15),
          ),
          boxShadow: [
            BoxShadow(
              color: Colors.black.withOpacity(0.3),
              // blurRadius: 6,
              // spreadRadius: 2,
            ),
          ],
        ),
        child: BottomNavigationBar(
          backgroundColor: Colors.transparent, // Transparent background
          selectedItemColor: Colors.white, // White for selected item
          unselectedItemColor: Colors.grey[500], // Grey for unselected items
          showSelectedLabels: true,
          showUnselectedLabels: true,
          type: BottomNavigationBarType.fixed,
          currentIndex: _selectedIndex,
          onTap: _onItemTapped,
          items: [
            BottomNavigationBarItem(
              icon: Icon(Icons.location_on, color: _selectedIndex == 0 ? Colors.white : Colors.grey[500]),
              label: "Location",
            ),
            BottomNavigationBarItem(
              icon: Icon(Icons.restaurant, color: _selectedIndex == 1 ? Colors.white : Colors.grey[500]),
              label: "Meal Entry",
            ),
            BottomNavigationBarItem(
              icon: Icon(Icons.health_and_safety, color: _selectedIndex == 2 ? Colors.white : Colors.grey[500]),
              label: "Health",
            ),
            BottomNavigationBarItem(
              icon: Icon(Icons.person, color: _selectedIndex == 3 ? Colors.white : Colors.grey[500]),
              label: "Profile",
            ),
          ],
        ),
      ),
    );
  }
}

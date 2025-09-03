import 'package:flutter/material.dart';
import '../../Bloc/Utils/SessionManger.dart';
import '../MealPreferences/meal_preferences_view.dart';
import '../Notification/notification_view.dart';
import '../PersonalInformation/personal_information.dart';
import '../Settings/setting_view.dart';
import 'package:fitbite/Services/UserProfile/UserProfileService.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:fitbite/Bloc/Models/UserProfileResponse.dart';

class ProfileView extends StatefulWidget {
  const ProfileView({super.key});

  @override
  _ProfileViewState createState() => _ProfileViewState();
}

class _ProfileViewState extends State<ProfileView> {
  final List<bool> _expandedList = [false, false, false, false];
  String _userName = "Loading...";
  final UserProfileService _userProfileService = UserProfileService();
  late Future<UserProfileResponse?> _userProfileFuture;
  final SessionManager _sessionManager = SessionManager();
  bool _isLoading = true;

  final List<Map<String, dynamic>> _sections = [
    {
      "title": "Personal Information",
      "icon": Icons.person,
      "content": "Your personal details",
      "page": const PersonalInformationView()
    },
    {
      "title": "Meal Preferences",
      "icon": Icons.restaurant_menu,
      "content": "Your favorite meals",
      "page": const MealPreferencesView()
    },
    {
      "title": "Notifications",
      "icon": Icons.notifications,
      "content": "Recent alerts",
      "page": const NotificationsView()
    },
    {
      "title": "Settings",
      "icon": Icons.settings,
      "content": "Customize your experience",
      "page": const SettingsView()
    },
  ];

  void _toggleExpand(int index) {
    setState(() {
      _expandedList[index] = !_expandedList[index];
    });
  }

  @override
  void initState() {
    super.initState();
    _userProfileFuture = Future.value(null);
    _checkTokenAndLoadData();
  }

  Future<void> _checkTokenAndLoadData() async {
    if (!mounted) return;
    setState(() {
      _isLoading = true;
    });

    // Use the combined method!
    bool isValid = await _sessionManager.validateTokenAndRedirect(context);
    if (isValid) {
      if (!mounted) return;
      setState(() {
        // _isTokenValid = true; // NO LONGER NEEDED
        _userProfileFuture = _loadUserProfile(); // Load the data
      });
      await _fetchUserName();
    }  // No 'else' is needed - validateTokenAndRedirect handles it.

    if(mounted){
      setState(() {
        _isLoading = false;
      });
    }
  }


  Future<UserProfileResponse?> _loadUserProfile() async {
    try {
      SharedPreferences prefs = await SharedPreferences.getInstance();
      int? userId = prefs.getInt('userId');
      if (userId != null) {
        return await _userProfileService.getUserProfile(userId);
      } else {
        if (mounted) {
          _sessionManager.clear();
          _sessionManager.redirectToLogin(context);
        }
        return null;
      }
    } catch (e) {
      print("Error loading user profile: $e");
      return null;
    }
  }


  Future<void> _fetchUserName() async {
    try {
      SharedPreferences prefs = await SharedPreferences.getInstance();
      int? userId = prefs.getInt('userId');

      if (userId != null) {
        final userProfile = await _userProfileService.getUserProfile(userId);
        if (userProfile != null && mounted) {
          setState(() {
            _userName = userProfile.fullName;
          });
        } else if (mounted) {
          setState(() {
            _userName = "User Not Found";
          });
        }
      } else {
        if (mounted) {
          _sessionManager.clear();
          _sessionManager.redirectToLogin(context);
        }
      }
    } catch (e) {
      print("Error fetching user name: $e");
      if (mounted) {
        setState(() {
          _userName = "Error";
        });
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_isLoading) {
      return const Scaffold(
        body: Center(child: CircularProgressIndicator()),
      );
    }

    return Scaffold(
      appBar: AppBar(
        title: const Text("Profile"),
      ),
      body: SafeArea(
        child: Column(
          children: [
            Container(
              padding: const EdgeInsets.all(20),
              width: double.infinity,
              height: MediaQuery.of(context).size.height * 0.25,
              decoration: BoxDecoration(
                borderRadius: const BorderRadius.only(
                  bottomLeft: Radius.circular(20),
                  bottomRight: Radius.circular(20),
                ),
              ),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  FutureBuilder<UserProfileResponse?>(
                    future: _userProfileFuture,
                    builder: (context, snapshot) {
                      if (snapshot.connectionState == ConnectionState.waiting) {
                        return const CircularProgressIndicator(); // Loading.
                      } else if (snapshot.hasError) {
                        return const CircleAvatar(
                          radius: 40,
                          backgroundColor: Colors.grey,
                          backgroundImage: AssetImage('assets/icon/Avatar2.png'),
                        );
                      } else if (snapshot.data == null ||
                          snapshot.data!.profileImage == null ||
                          snapshot.data!.profileImage!.isEmpty) {
                        // No profile image.
                        return const CircleAvatar(
                            radius: 40,
                            backgroundColor: Colors.grey,
                            backgroundImage: AssetImage('assets/icon/Avatar2.png'));
                      } else {
                        final userProfile = snapshot.data!;
                        final String assetPath = 'assets/icon/${userProfile.profileImage}.png';

                        return ClipOval(
                          child: Image.asset(
                            assetPath,
                            width: 80,
                            height: 80,
                            fit: BoxFit.cover,
                            errorBuilder: (context, error, stackTrace) {
                              return const CircleAvatar(
                                  radius: 40,
                                  backgroundColor: Colors.grey,
                                  backgroundImage: AssetImage('assets/icon/Avatar2.png'));
                            },
                          ),
                        );
                      }
                    },
                  ),
                  const SizedBox(height: 10),
                  Text(
                    _userName,
                    style: const TextStyle(fontSize: 18, color: Colors.white),
                    textAlign: TextAlign.center,
                  ),
                ],
              ),
            ),
            const SizedBox(height: 10),
            Expanded(
              child: SingleChildScrollView(
                child: Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 10),
                  child: ExpansionPanelList(
                    expansionCallback: (int index, bool isExpanded) {
                      _toggleExpand(index);
                    },
                    dividerColor: Colors.white,
                    elevation: 1,
                    children: _sections.asMap().entries.map((entry) {
                      int index = entry.key;
                      Map<String, dynamic> section = entry.value;

                      return ExpansionPanel(
                        headerBuilder: (context, isExpanded) {
                          return ListTile(
                            leading: Icon(section['icon'], color: Colors.white),
                            title: Text(
                              section['title'],
                              style: const TextStyle(fontSize: 16, color: Colors.white),
                            ),
                          );
                        },
                        body: Container(
                          padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 10),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                section['content'],
                                style: const TextStyle(fontSize: 14, color: Colors.white70),
                              ),
                              const SizedBox(height: 5),
                              Align(
                                alignment: Alignment.centerRight,
                                child: TextButton(
                                  onPressed: () async {
                                    await Navigator.push(
                                      context,
                                      MaterialPageRoute(builder: (context) => section['page']),
                                    );
                                    // Correctly refetch after returning:
                                    _checkTokenAndLoadData();
                                  },
                                  child: const Text(
                                    "Show More",
                                    style: TextStyle(color: Colors.blueAccent),
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),
                        isExpanded: _expandedList[index],
                        backgroundColor: Colors.grey[900],
                      );
                    }).toList(),
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
import 'package:flutter/material.dart';
import 'package:fluttertoast/fluttertoast.dart';
import '../Utils/custom_button.dart'; // Correct relative path
import 'package:fitbite/Services/UserProfile/UserProfileService.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:fitbite/Bloc/Models/UserProfileResponse.dart';
import 'package:fitbite/Bloc/Models/UserProfileRequest.dart';
import 'package:intl/intl.dart';
import 'package:fitbite/Bloc/Utils/SessionManger.dart';

class PersonalInformationView extends StatefulWidget {
  const PersonalInformationView({super.key});

  @override
  _PersonalInformationViewState createState() => _PersonalInformationViewState();
}

class _PersonalInformationViewState extends State<PersonalInformationView> {
  final TextEditingController _nameController = TextEditingController();
  final TextEditingController _dobController = TextEditingController();
  final TextEditingController _heightController = TextEditingController();
  final TextEditingController _weightController = TextEditingController();
  final TextEditingController _emailController = TextEditingController();
  final TextEditingController _bannerIdController = TextEditingController();
  String _selectedGender = "";
  String? _selectedAvatar;
  String? _userName;

  final UserProfileService _userProfileService = UserProfileService();
  late Future<UserProfileResponse?> _userProfileFuture;
  bool _isLoading = true;

  final SessionManager _sessionManager = SessionManager();

  final DateFormat _apiDateFormat = DateFormat('yyyy-MM-ddTHH:mm:ss');
  final DateFormat _displayDateFormat = DateFormat('MM-dd-yyyy');

  @override
  void initState() {
    super.initState();
    _userProfileFuture = Future.value(null);
    _checkTokenAndLoadData();
  }

  Future<void> _checkTokenAndLoadData() async {
    if (!mounted) return;
    setState(() {
      _isLoading = true; // Show loading indicator
    });

    bool isValid = await _sessionManager.validateTokenAndRedirect(context);
    if (isValid) {
      if (!mounted) return;
      setState(() {
        _userProfileFuture = _loadUserProfile(); // Load data
      });
      await _fetchUserName();
    }

    if (mounted) {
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
      print("Error loading user profile: $e");
      if (mounted) {
        setState(() {
          _userName = "Error";
        });
      }
    }
  }

  void _selectDate(TextEditingController controller) async {
    DateTime initialDateTime;
    try {
      initialDateTime = _displayDateFormat.parse(controller.text);
    } catch (e) {
      initialDateTime = DateTime(2000, 1, 1);
    }

    DateTime? pickedDate = await showDatePicker(
      context: context,
      initialDate: initialDateTime,
      firstDate: DateTime(1950),
      lastDate: DateTime.now(),
      builder: (context, child) {
        return Theme(
          data: ThemeData.dark(),
          child: child!,
        );
      },
    );

    if (pickedDate != null) {
      final formattedDate = _displayDateFormat.format(pickedDate);
      controller.text = formattedDate;
    }
  }

  void _showUpdateNotification(bool success, String message) {
    Fluttertoast.showToast(
      msg: message,
      toastLength: Toast.LENGTH_SHORT,
      gravity: ToastGravity.BOTTOM,
      backgroundColor: Colors.black,
      textColor: Colors.white,
    );
  }
  Future<void> _updateProfile() async {
    if (_isLoading) return;

    setState(() {
      _isLoading = true;
    });

    try {
      SharedPreferences prefs = await SharedPreferences.getInstance();
      int? userId = prefs.getInt('userId');

      if (userId == null) {
        if (mounted) {
          _showUpdateNotification(false, "User ID not found.");
          setState(() {
            _isLoading = false;
          });
        }
        return;
      }

      double? parsedHeight = double.tryParse(_heightController.text);
      double? parsedWeight = double.tryParse(_weightController.text);

      String apiFormattedDate = "";
      if (_dobController.text.isNotEmpty) {
        try {
          DateTime parsedDate = _displayDateFormat.parse(_dobController.text);
          final pickedDateTime =
          DateTime(parsedDate.year, parsedDate.month, parsedDate.day, 0, 0, 0);
          apiFormattedDate = _apiDateFormat.format(pickedDateTime);
        } catch (e) {
          print("Date parsing error: $e");
        }
      }

      UserProfileRequest request = UserProfileRequest(
        userId: userId,
        fullName: _nameController.text,
        dateOfBirth: apiFormattedDate,
        gender: _selectedGender,
        heightCm: parsedHeight,
        weightLbs: parsedWeight,
        email: _emailController.text,
        bannerId: _bannerIdController.text,
        profileImage: _selectedAvatar,
      );

      UserProfileResponse updatedProfile =
      await _userProfileService.updateUserProfile(userId, request);

      if (mounted) {
        setState(() {
          _nameController.text = updatedProfile.fullName;
          if (updatedProfile.dateOfBirth != null) {
            try {
              final parsedDate = _apiDateFormat.parse(updatedProfile.dateOfBirth!);
              _dobController.text = _displayDateFormat.format(parsedDate);
            } catch (e) {
              _dobController.text = "";
            }
          } else {
            _dobController.text = "";
          }
          _heightController.text = updatedProfile.heightCm?.toString() ?? "";
          _weightController.text = updatedProfile.weightLbs?.toString() ?? "";
          _selectedGender = updatedProfile.gender ??
              _selectedGender; // Keep if not in response.
          _emailController.text = updatedProfile.email;
          _bannerIdController.text =
              updatedProfile.bannerId ?? ""; // Update bannerId
          _isLoading = false;
        });
      }
      _showUpdateNotification(true, "Profile Updated Successfully!");

    } catch (e) {
      _showUpdateNotification(false, "Update Failed: ${e.toString()}");
      if(mounted){
        setState(() {
          _isLoading = false;
        });
      }
    }
  }

  void _showAvatarSelectionDialog(BuildContext context) {
    showDialog(
      context: context,
      builder: (BuildContext context) {
        return AlertDialog(
          title:
          const Text('Choose an Avatar', style: TextStyle(color: Colors.white)),
          backgroundColor: Colors.grey[900],
          content: SizedBox(
            width: double.maxFinite,
            child: GridView.count(
              crossAxisCount: 3,
              mainAxisSpacing: 8,
              crossAxisSpacing: 8,
              shrinkWrap: true,
              children: List.generate(9, (index) {
                final avatarName = 'Avatar${index + 1}.png';
                final assetPath = 'assets/icon/$avatarName';
                return InkWell(
                  onTap: () {
                    setState(() {
                      _selectedAvatar =
                          avatarName.split('.').first; // Store filename
                    });
                    Navigator.of(context).pop(); // Close
                  },
                  child: Image.asset(assetPath, fit: BoxFit.cover),
                );
              }),
            ),
          ),
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    if (_isLoading) {
      return const Scaffold(
        body: Center(child: CircularProgressIndicator()),
      );
    }

    // REMOVED: if (!_isTokenValid) { ... } <--- NO LONGER NEEDED

    return Scaffold(
      backgroundColor: Colors.black,
      appBar: AppBar(
        title: const Text("Personal Information"),
        backgroundColor: Colors.black,
      ),
      body: FutureBuilder<UserProfileResponse?>(
        future: _userProfileFuture,
        builder: (context, snapshot) {
          if (snapshot.connectionState == ConnectionState.waiting) {
            return const Center(child: CircularProgressIndicator());
          } else if (snapshot.hasError) {
            return Center(child: Text("Error: ${snapshot.error}"));
          } else if (snapshot.data == null) {
            return const Center(child: Text("User profile not found."));
          } else {
            final userProfile = snapshot.data!;

            // Populate controllers on initial load
            if (_nameController.text.isEmpty) {
              _nameController.text = userProfile.fullName;
            }
            if (_dobController.text.isEmpty) {
              _dobController.text = userProfile.dateOfBirth != null
                  ? _displayDateFormat.format(
                  _apiDateFormat.parse(userProfile.dateOfBirth!))
                  : "";
            }
            if (_heightController.text.isEmpty) {
              _heightController.text = userProfile.heightCm?.toString() ?? "";
            }
            if (_weightController.text.isEmpty) {
              _weightController.text = userProfile.weightLbs?.toString() ?? "";
            }
            if (_selectedGender.isEmpty) {
              _selectedGender = userProfile.gender ?? "Male";
            }
            if (_emailController.text.isEmpty) {
              _emailController.text = userProfile.email;
            }
            if (_bannerIdController.text.isEmpty) {
              _bannerIdController.text = userProfile.bannerId ?? "";
            }
            if (_selectedAvatar == null && userProfile.profileImage != null) {
              _selectedAvatar = userProfile.profileImage;
            }

            return SingleChildScrollView(
              padding: const EdgeInsets.all(16.0),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  _buildProfileHeader(),
                  const SizedBox(height: 20),
                  _buildInfoSection(),
                  const SizedBox(height: 20),
                  _isLoading
                      ? const Center(child: CircularProgressIndicator())
                      : _buildUpdateButton(),
                ],
              ),
            );
          }
        },
      ),
    );
  }

  Widget _buildProfileHeader() {
    return Center(
      child: Stack(
        alignment: Alignment.bottomRight,
        children: [
          CircleAvatar(
            radius: 50,
            backgroundColor: Colors.grey[850],
            backgroundImage: _selectedAvatar != null
                ? AssetImage('assets/icon/$_selectedAvatar.png')
                : const AssetImage('assets/icon/Avatar2.png'),
            onBackgroundImageError: (exception, stackTrace) {
              print('Error loading image: $exception');
            },
          ),
          GestureDetector(
            onTap: () {
              _showAvatarSelectionDialog(context);
            },
            child: Container(
              decoration: const BoxDecoration(
                color: Colors.white,
                shape: BoxShape.circle,
              ),
              padding: const EdgeInsets.all(6),
              child: const Icon(Icons.edit, size: 20, color: Colors.black),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildInfoSection() {
    return Column(
      children: [
        _buildEditableField("Full Name", _nameController),
        _buildEditableField("Banner ID", _bannerIdController),
        _buildDisabledField("Email", _emailController.text),
        _buildDatePickerField("Date of Birth", _dobController),
        _buildDropdownField(
            "Gender", ["Male", "Female", "Others"], _selectedGender),
        _buildEditableField("Height (In Centimeters)", _heightController),
        _buildEditableField("Weight (In Pounds)", _weightController),
      ],
    );
  }

  Widget _buildEditableField(String label, TextEditingController controller) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 8.0),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            label,
            style: const TextStyle(fontSize: 16, color: Colors.white),
          ),
          const SizedBox(height: 4),
          TextField(
            controller: controller,
            cursorColor: Colors.blueAccent,
            style: const TextStyle(fontSize: 16, color: Colors.white),
            decoration: InputDecoration(
              filled: true,
              fillColor: Colors.grey[850],
              border: const OutlineInputBorder(),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildDisabledField(String label, String value) {
    String displayValue = value;
    if (label == "Date of Birth" && value.isNotEmpty) {
      try {
        final parsedDate = _apiDateFormat.parse(value);
        displayValue = _displayDateFormat.format(parsedDate);
      } catch (e) {
        displayValue = "Invalid Date";
      }
    }
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 8.0),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            label,
            style: const TextStyle(fontSize: 16, color: Colors.white),
          ),
          const SizedBox(height: 4),
          Container(
            width: double.infinity,
            padding: const EdgeInsets.all(12),
            decoration: BoxDecoration(
              color: Colors.white24,
              borderRadius: BorderRadius.circular(5),
            ),
            child: Text(displayValue,
                style: const TextStyle(fontSize: 16, color: Colors.white)),
          ),
        ],
      ),
    );
  }

  Widget _buildDatePickerField(String label, TextEditingController controller) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 8.0),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            label,
            style: const TextStyle(fontSize: 16, color: Colors.white),
          ),
          const SizedBox(height: 4),
          TextField(
            controller: controller,
            readOnly: true,
            style: const TextStyle(fontSize: 16, color: Colors.white),
            decoration: InputDecoration(
              filled: true,
              fillColor: Colors.grey[850],
              hintText: label == "Date of Birth"
                  ? _displayDateFormat.format(DateTime(2000, 1, 1))
                  : "",
              hintStyle: const TextStyle(color: Colors.white70),
              suffixIcon: IconButton(
                icon: const Icon(Icons.calendar_today, color: Colors.white),
                onPressed: () => _selectDate(controller),
              ),
              border: const OutlineInputBorder(),
            ),
          ),
        ],
      ),
    );
  }
  Widget _buildDropdownField(
      String label, List<String> items, String selectedValue) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 8.0),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            label,
            style: const TextStyle(fontSize: 16, color: Colors.white),
          ),
          const SizedBox(height: 4),
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 12),
            decoration: BoxDecoration(
              color: Colors.grey[850],
              borderRadius: BorderRadius.circular(5),
            ),
            child: DropdownButton<String>(
              value: selectedValue,
              dropdownColor: Colors.grey[850],
              isExpanded: true,
              underline: const SizedBox(), // Remove underline
              style: const TextStyle(fontSize: 16, color: Colors.white),
              onChanged: (newValue) {
                setState(() {
                  _selectedGender = newValue!;
                });
              },
              items: items
                  .map((value) =>
                  DropdownMenuItem(value: value, child: Text(value)))
                  .toList(),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildUpdateButton() {
    return Center(
      child: CustomButton(
        onPressed: _updateProfile,
        text: "Update",
      ),
    );
  }
  @override
  void dispose() {
    _nameController.dispose();
    _dobController.dispose();
    _heightController.dispose();
    _weightController.dispose();
    _emailController.dispose();
    _bannerIdController.dispose();
    super.dispose();
  }
}
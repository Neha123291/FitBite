import 'package:fitbite/Bloc/Models/CalorieIntakeRequest.dart';
import 'package:fitbite/Bloc/Utils/GoalTracker.dart';
import 'package:fitbite/Services/HealthService/CalorieIntakeService.dart';
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:shared_preferences/shared_preferences.dart';

class CalorieIntakeSection extends StatefulWidget {
  CalorieIntakeSection({Key? key}) : super(key: key);

  @override
  State<CalorieIntakeSection> createState() => _CalorieIntakeSectionState();
}

class _CalorieIntakeSectionState extends State<CalorieIntakeSection> {
  DateTime _selectedDate = DateTime.now();
  DateTime _centeredDate = DateTime.now();
  late PageController _pageController;
  int _calorieGoal = 0;
  double _totalCalories = 0.0;
  bool _isLoading = true;
  final CalorieIntakeService _calorieIntakeService = CalorieIntakeService();

  final DateTime _fixedStartDate = DateTime(2020, 1, 1);
  DateTime get _startDate => _fixedStartDate;

  int get _dateRangeDays => DateTime.now().difference(_startDate).inDays;
  int get _pageViewItemCount => _dateRangeDays + 1;

  int get _initialPageIndex => 0;
  String _formatDate(DateTime date) => DateFormat('MMM d').format(date);

  String _formatDateForTitle(DateTime date) =>
      DateFormat.yMMMEd(Intl.getCurrentLocale()).format(date);

  Future<double> _fetchCalorieDataForDate(DateTime date) async {
    if (!mounted) return 0.0;
    SharedPreferences prefs = await SharedPreferences.getInstance();
    int? userId = prefs.getInt('userId');
    if (userId == null) {
      print("No User Id found");
      if (mounted) {
        setState(() {
          _totalCalories = 0.0;
        });
      }
      return 0.0;
    }
    String formattedDate = DateFormat('yyyy-MM-dd').format(date);
    CalorieIntakeRequest request = CalorieIntakeRequest(
        userId: userId, startDate: formattedDate, endDate: formattedDate);
    try {
      final response = await _calorieIntakeService.getCalorieIntake(request);
      if (mounted) {
        setState(() {
          _totalCalories = response.totalCalories;
        });
      }
      return response.totalCalories;
    } catch (e) {
      if (mounted) {
        print("Error fetching data for $formattedDate: $e");
        if (!e.toString().contains("is not a subtype of type")) {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
                content:
                Text("Failed to load calorie data for $formattedDate")),
          );
        }
        setState(() {
          _totalCalories = 0.0;
        });
      }
      return 0.0;
    }
  }

  Future<void> _fetchInitialCalorieData() async {
    if (!mounted) return;
    setState(() {
      _isLoading = true;
    });
    try {
      await _fetchCalorieDataForDate(_selectedDate);
      if (mounted) {
        setState(() {
          _isLoading = false;
        });
      }
    } catch (e) {
      if (mounted) {
        setState(() {
          _isLoading = false;
        });
      }
      print("Error fetching initial data: $e");
    }
  }

  Future<void> _loadCalorieGoal() async {
    _calorieGoal = GoalTracker().calorieGoal;
  }

  void _showCalorieGoalDialog() {
    final TextEditingController _goalController =
    TextEditingController(text: _calorieGoal.toString());
    showDialog(
      context: context,
      builder: (BuildContext context) {
        return AlertDialog(
          backgroundColor: Colors.grey[850],
          shape:
          RoundedRectangleBorder(borderRadius: BorderRadius.circular(15.0)),
          title: const Text('Set Daily Calorie Goal',
              style: TextStyle(color: Colors.white)),
          content: TextField(
            controller: _goalController,
            keyboardType: TextInputType.number,
            style: const TextStyle(color: Colors.white),
            decoration: InputDecoration(
              hintText: "Enter calories (e.g., 2000)",
              hintStyle: TextStyle(color: Colors.grey[500]),
              enabledBorder: UnderlineInputBorder(
                  borderSide: BorderSide(color: Colors.grey[600]!)),
              focusedBorder: const UnderlineInputBorder(
                  borderSide: BorderSide(color: Colors.deepOrangeAccent)),
              prefixIcon:
              Icon(Icons.local_fire_department, color: Colors.grey[500]),
            ),
            autofocus: true,
          ),
          actions: <Widget>[
            TextButton(
              style: TextButton.styleFrom(foregroundColor: Colors.grey[400]),
              child: const Text('Cancel'),
              onPressed: () => Navigator.of(context).pop(),
            ),
            TextButton(
              style: TextButton.styleFrom(
                foregroundColor: Colors.white,
                backgroundColor: Colors.deepOrangeAccent,
                shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(8.0)),
              ),
              child: const Text('Save'),
              onPressed: () {
                int? newGoal = int.tryParse(_goalController.text);
                if (newGoal != null && newGoal > 0) {
                  GoalTracker().updateCalorieGoal(newGoal);
                  setState(() {
                    _calorieGoal = newGoal;
                  });
                  Navigator.of(context).pop();
                } else {
                  ScaffoldMessenger.of(context).showSnackBar(const SnackBar(
                      content: Text(
                          "Please enter a valid positive number for the calorie goal.")));
                }
              },

            ),
          ],
        );
      },
    );
  }

  Future<void> _selectDate(BuildContext context) async {
    final DateTime? picked = await showDatePicker(
      context: context,
      initialDate: _selectedDate,
      firstDate: _startDate,
      // Use Jan 1, 2020
      lastDate: DateTime.now(),
      builder: (BuildContext context, Widget? child) {
        return Theme(
          data: ThemeData.dark().copyWith(
            colorScheme: const ColorScheme.dark(
              primary: Colors.deepOrangeAccent,
              onPrimary: Colors.white,
              surface: Color(0xFF303030),
              onSurface: Colors.white,
            ),
            dialogBackgroundColor: const Color(0xFF212121),
            textButtonTheme: TextButtonThemeData(
                style: TextButton.styleFrom(
                    foregroundColor: Colors.deepOrangeAccent)),
          ),
          child: child!,
        );
      },
    );
    if (picked != null && mounted && picked != _selectedDate) {
      final targetIndex = DateTime.now().difference(picked).inDays;
      if (targetIndex >= 0 && targetIndex < _pageViewItemCount) {
        if (_pageController.hasClients) {
          setState(() {
            _selectedDate = picked;
          });
          await _fetchCalorieDataForDate(picked);
          _pageController.animateToPage(targetIndex,
              duration: const Duration(milliseconds: 400),
              curve: Curves.easeInOut);
        }
      } else {
        print(
            "Selected date is outside the expected PageView range (0-${_dateRangeDays}). Index: $targetIndex");
        setState(() {
          _selectedDate = picked;
        });
        await _fetchCalorieDataForDate(picked);
      }
    }
  }

  void _handleDateTap(DateTime tappedDate) {
    final targetIndex = DateTime.now().difference(tappedDate).inDays;
    if (!mounted || tappedDate == _selectedDate) return;
    // Use the dynamic _pageViewItemCount for the check
    if (targetIndex >= 0 &&
        targetIndex < _pageViewItemCount &&
        _pageController.hasClients) {
      setState(() {
        _selectedDate = tappedDate;
      });
      _fetchCalorieDataForDate(tappedDate);
      if ((_pageController.page?.round() ?? _initialPageIndex) != targetIndex) {
        _pageController.animateToPage(targetIndex,
            duration: const Duration(milliseconds: 300),
            curve: Curves.easeInOut);
      }
    } else {
      print(
          "Tapped date index ($targetIndex) is outside PageView range (0-${_dateRangeDays}). Cannot animate.");
    }
  }

  @override
  void initState() {
    super.initState();
    _pageController =
        PageController(initialPage: _initialPageIndex, viewportFraction: 0.15);
    _loadCalorieGoal();
    _fetchInitialCalorieData();
  }

  @override
  void dispose() {
    _pageController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.grey[900],
      appBar: AppBar(
        leading: TextButton.icon(
          icon: const Icon(Icons.arrow_back_ios, color: Colors.green, size: 18),
          label: const Text(
            "Health",
            style: TextStyle(
                color: Colors.green, fontSize: 18, fontWeight: FontWeight.bold),
            overflow: TextOverflow.ellipsis,
          ),
          onPressed: () => Navigator.of(context).pop(),
          style: TextButton.styleFrom(
              foregroundColor: Colors.green.withOpacity(0.1),
              padding: const EdgeInsets.only(left: 8.0)),
        ),
        leadingWidth: 110,
        title: Text(
          _formatDateForTitle(_selectedDate),
          style: const TextStyle(
              color: Colors.white, fontSize: 22, fontWeight: FontWeight.bold),
        ),
        centerTitle: true,
        backgroundColor: Colors.grey[900],
        elevation: 0,
        actions: [
          IconButton(
            icon: const Icon(Icons.calendar_month, color: Colors.white70),
            onPressed: () => _selectDate(context),
            tooltip: 'Select Date',
          ),
        ],
      ),
      body: SingleChildScrollView(
        padding: EdgeInsets.zero,
        child: Column(
          children: [
            _isLoading
                ? const Padding(
              padding: EdgeInsets.symmetric(vertical: 80.0),
              child: Center(
                  child: CircularProgressIndicator(
                      color: Colors.deepOrangeAccent)
              ),
            )
                : Column(
              children: [
                SizedBox(
                  height: 80,
                  child: PageView.builder(
                    controller: _pageController,
                    itemCount: _pageViewItemCount,
                    // Use the dynamic item count
                    reverse: true,
                    onPageChanged: (index) {
                      final newlyCentered =
                      DateTime.now().subtract(Duration(days: index));
                      if (mounted) {
                        setState(() {
                          _centeredDate = newlyCentered;
                        });
                      }
                    },
                    itemBuilder: (context, index) {
                      final date =
                      DateTime.now().subtract(Duration(days: index));
                      final isExplicitlySelected =
                      DateUtils.isSameDay(_selectedDate, date);
                      return GestureDetector(
                        onTap: () => _handleDateTap(date),
                        child: Container(
                          color: Colors.transparent,
                          child: Column(
                            mainAxisAlignment: MainAxisAlignment.center,
                            children: [
                              Text(
                                  DateFormat('E')
                                      .format(date)
                                      .toUpperCase(),
                                  style: const TextStyle(
                                      color: Colors.deepOrangeAccent,
                                      fontWeight: FontWeight.bold,
                                      fontSize: 13)),
                              const SizedBox(height: 5),
                              Container(
                                padding: const EdgeInsets.all(12),
                                decoration: BoxDecoration(
                                    color: isExplicitlySelected
                                        ? Colors.deepOrangeAccent
                                        : Colors.transparent,
                                    shape: BoxShape.circle),
                                child: Text(DateFormat('d').format(date),
                                    style: TextStyle(
                                        color: isExplicitlySelected
                                            ? Colors.white
                                            : Colors.grey[400],
                                        fontSize: 14,
                                        fontWeight: isExplicitlySelected
                                            ? FontWeight.bold
                                            : FontWeight.normal)),
                              ),
                            ],
                          ),
                        ),
                      );
                    },
                  ),
                ),
                Container(
                  margin: const EdgeInsets.symmetric(vertical: 25),
                  width: 180,
                  height: 180,
                  child: Stack(
                    alignment: Alignment.center,
                    children: [
                      SizedBox(
                          width: 180,
                          height: 180,
                          child: CircularProgressIndicator(
                              value: _calorieGoal > 0
                                  ? (_totalCalories / _calorieGoal)
                                  .clamp(0.0, 1.0)
                                  : 0,
                              strokeWidth: 18,
                              backgroundColor: Colors.grey[800],
                              valueColor:
                              const AlwaysStoppedAnimation<Color>(
                                  Colors.deepOrangeAccent),
                              strokeCap: StrokeCap.round)),
                      Column(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            Text("${_totalCalories.round()}",
                                style: const TextStyle(
                                    color: Colors.white,
                                    fontSize: 28,
                                    fontWeight: FontWeight.bold)),
                            const SizedBox(height: 4),
                            Text("of $_calorieGoal Kcal",
                                style: TextStyle(
                                    color: Colors.grey[400],
                                    fontSize: 14))
                          ]),
                    ],
                  ),
                ),
                Padding(
                  padding: const EdgeInsets.symmetric(vertical: 10.0),
                  child: Center(
                      child: TextButton.icon(
                          icon: Icon(Icons.edit,
                              size: 18, color: Colors.blueAccent),
                          label: const Text('Change Daily Goal'),
                          style: TextButton.styleFrom(
                              foregroundColor: Colors.blueAccent,
                              textStyle: const TextStyle(
                                  fontSize: 16,
                                  fontWeight: FontWeight.w500)),
                          onPressed: _showCalorieGoalDialog)),
                ),
                Container(
                  margin: const EdgeInsets.symmetric(
                      vertical: 15, horizontal: 20),
                  height: 30,
                  decoration: BoxDecoration(
                      color: Colors.grey[800],
                      borderRadius: BorderRadius.circular(5)),
                  child: Row(
                    children: [
                      Expanded(
                        flex: _calorieGoal > 0
                            ? (_totalCalories / _calorieGoal * 100)
                            .round()
                            .clamp(0, 100)
                            : 0,
                        child: Container(
                          decoration: BoxDecoration(
                            color: Colors.deepOrangeAccent,
                            borderRadius: BorderRadius.circular(5),
                          ),
                        ),
                      ),
                      Expanded(
                        flex: _calorieGoal > 0
                            ? (100 -
                            (_totalCalories / _calorieGoal * 100)
                                .round())
                            .clamp(0, 100)
                            : 100,
                        child: Container(),
                      ),
                    ],
                  ),
                ),
                Padding(
                    padding: const EdgeInsets.fromLTRB(8.0, 0, 8.0, 12.0),
                    child: Text(
                        "00:00     07:00             13:00                19:00",
                        style: TextStyle(
                            color: Colors.grey[600], fontSize: 12))),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

import 'package:fitbite/Bloc/Models/MealEntryRequest.dart';
import 'package:fitbite/Bloc/Models/MealEntryResponse.dart';
import 'package:fitbite/Bloc/Utils/GoalTracker.dart';
import 'package:flutter/material.dart';
import 'package:fluttertoast/fluttertoast.dart';
import 'package:intl/intl.dart';
import 'package:shared_preferences/shared_preferences.dart'; // Keep: For user ID

import '../../Services/MealEntryService/MealEntryService.dart';
import '../Utils/custom_button.dart';

class MealEntryView extends StatefulWidget {
  const MealEntryView({super.key});

  @override
  _MealEntryViewState createState() => _MealEntryViewState();
}

class _MealEntryViewState extends State<MealEntryView> {
  final List<String> _mealTypes = ["Breakfast", "Lunch", "Dinner", "Brunch"];
  List<MealCalorieResponse> _foodOptions = []; // ALL available foods.
  final List<String> _dateOptions = ["Today", "Yesterday", "Custom"];
  String _selectedMealType = "Breakfast";
  List<String> _selectedFoods = []; // Names of selected foods.
  String _selectedDate = "Today";
  DateTime? _customSelectedDate; // Store the actual DateTime
  bool _isDateDropdownOpen = false;
  bool _isFoodListVisible = false;
  final TextEditingController _totalCaloriesController =
      TextEditingController();
  final TextEditingController _foodSearchController = TextEditingController();
  List<MealCalorieResponse> _filteredFoodOptions = [];
  bool _isLoading = true;
  final MealEntryService _mealEntryService = MealEntryService();

  final DateFormat _apiDateFormat = DateFormat('yyyy-MM-dd');
  final DateFormat _displayDateFormat = DateFormat('MM-dd-yyyy');
  late final ScrollController _foodListScrollController;
  late final ScrollController _dateListScrollController;

  @override
  void initState() {
    super.initState();
    _foodListScrollController = ScrollController();
    _dateListScrollController = ScrollController();

    _loadData();
  }

  Future<void> _loadData() async {
    if (!mounted) return;
    setState(() {
      _isLoading = true;
    });

    if (!mounted) return;
    await _fetchFoodOptions();
    await _fetchSelectedFoods();
    _updateTotalCaloriesController();

    if (mounted) {
      setState(() {});
    }

    if (mounted) {
      setState(() {
        _isLoading = false;
      });
    }
  }

  Future<void> _fetchFoodOptions() async {
    try {
      final List<MealCalorieResponse> response =
          await _mealEntryService.getMealCalories();
      if (mounted) {
        setState(() {
          _foodOptions = response;
        });
      }
    } catch (e) {
      if (mounted) {
        print('Error fetching food options: $e');
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('Failed to load food options: $e')),
        );
      }
    }
  }

  Future<void> _fetchSelectedFoods() async {
    try {
      SharedPreferences prefs = await SharedPreferences.getInstance();
      int? userId = prefs.getInt('userId');

      if (userId == null) {
        if (mounted) {
          print("User ID is null.  Cannot fetch selected foods.");
          return;
        }
        return;
      }

      String apiFormattedDate = _formatApiDate(_selectedDate);

      MealEntryRequest request = MealEntryRequest(
        userId: userId,
        date: apiFormattedDate,
        mealType: _selectedMealType,
      );

      final MealEntryResponse response =
          await _mealEntryService.getSelectedMealItems(request);

      if (mounted && response.success) {
        setState(() {
          _selectedFoods = List.from(response.itemNames);
          _updateTotalCaloriesController();
        });
      } else if (mounted) {
        setState(() {
          _selectedFoods = [];
          _updateTotalCaloriesController();
        });
      }
    } catch (e) {
      if (mounted) {
        print('Error fetching selected food items: $e');
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
              content:
                  Text('An error occurred while fetching selected foods.')),
        );
      }
    }
  }

  String _formatApiDate(String selectedDate) {
    if (selectedDate == "Today") {
      return _apiDateFormat.format(DateTime.now());
    } else if (selectedDate == "Yesterday") {
      return _apiDateFormat
          .format(DateTime.now().subtract(const Duration(days: 1)));
    } else {
      // "Custom"
      //  _customSelectedDate must be checked for null before
      return _customSelectedDate != null
          ? _apiDateFormat.format(_customSelectedDate!)
          : _apiDateFormat.format(DateTime.now());
    }
  }

  void _updateTotalCaloriesController() {
    _totalCaloriesController.text = _calculateTotalCalories().toString();
  }

  @override
  void dispose() {
    _totalCaloriesController.dispose();
    _foodSearchController.dispose();
    _foodListScrollController.dispose();
    _dateListScrollController.dispose();
    super.dispose();
  }

  Future<void> _updateMealEntry() async {
    if (!mounted) return;

    setState(() {
      _isLoading = true; // Show loading indicator
    });

    try {
      SharedPreferences prefs = await SharedPreferences.getInstance();
      int? userId = prefs.getInt('userId'); // KEEP: For User ID

      if (userId == null) {
        if (mounted) {
          print("User ID is null. Cannot update meal entry.");
          return;
        }
        return;
      }
      String apiFormattedDate = _formatApiDate(_selectedDate);

      // Create the MealEntryRequest.
      MealEntryRequest request = MealEntryRequest(
        userId: userId,
        // KEEP: User ID is needed
        date: apiFormattedDate,
        mealType: _selectedMealType,
        totalCalorie: double.tryParse(_totalCaloriesController.text) ?? 0.0,
        // Convert to double
        itemNames: _selectedFoods,
      );

      // Call the update method in the service.
      final response = await _mealEntryService.update(request);
      GoalTracker()
          .updateCalorieBurnt(((double.tryParse(_totalCaloriesController.text) ?? 0.0).ceil()) * 1000);

      if (mounted) {
        if (response.success) {
          // Show success message.
          _showUpdateNotification();
          //  Reload data after successful update
          await _fetchSelectedFoods();
        } else {
          // Show error message.
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
                content:
                    Text('Failed to update meal entry: ${response.message}')),
          );
        }
      }
    } catch (e) {
      if (mounted) {
        print('Error updating meal entry: $e');
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('An error occurred: $e')),
        );
      }
    } finally {
      if (mounted) {
        setState(() {
          _isLoading = false; // Hide loading indicator
        });
      }
    }
  }

  void _showUpdateNotification() {
    Fluttertoast.showToast(
      msg: "Meal Entry Updated Successfully!",
      toastLength: Toast.LENGTH_SHORT,
      gravity: ToastGravity.BOTTOM,
      backgroundColor: Colors.black,
      textColor: Colors.white,
    );
  }

  double _calculateTotalCalories() {
    int totalCalories = 0;
    for (String foodName in _selectedFoods) {
      final foodItem = _foodOptions.firstWhere(
        (item) => item.meal == foodName,
        orElse: () => MealCalorieResponse(meal: '', calories: '0'),
      );
      totalCalories += int.tryParse(foodItem.calories) ?? 0;
    }
    return totalCalories / 1000;
  }

  Future<void> _selectDate(BuildContext context) async {
    final DateTime? picked = await showDatePicker(
      context: context,
      initialDate: _customSelectedDate ?? DateTime.now(),
      firstDate: DateTime(2000),
      lastDate: DateTime(2101),
      builder: (BuildContext context, Widget? child) {
        return Theme(
          data: ThemeData.dark().copyWith(
            colorScheme: const ColorScheme.dark(
              primary: Colors.white,
              onPrimary: Colors.black,
              onSurface: Colors.white,
            ),
            textButtonTheme: TextButtonThemeData(
              style: TextButton.styleFrom(
                foregroundColor: Colors.white,
              ),
            ),
          ),
          child: child!,
        );
      },
    );
    if (picked != null && mounted) {
      setState(() {
        _customSelectedDate = picked;
        _selectedDate = "Custom";
        _isDateDropdownOpen = false;
      });
      _fetchSelectedFoods();
    }
  }

  void _closeDropdown() {
    if (!mounted) return;
    setState(() {
      _isFoodListVisible = false;
      _foodSearchController.clear();
    });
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
        title: const Text("Meal Entry"),
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            _buildMealTypeDropdown(),
            const SizedBox(height: 20),
            _buildFoodSelectionArea(),
            const SizedBox(height: 10),
            _buildSelectedFoodChips(),
            const SizedBox(height: 20),
            _buildTotalCaloriesInput(),
            const SizedBox(height: 20),
            _buildDateSelection(),
            const SizedBox(height: 20),
            Center(
              child: CustomButton(
                text: "Add",
                onPressed: _updateMealEntry,
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildMealTypeDropdown() {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12),
      decoration: BoxDecoration(
        color: Colors.grey[900],
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: Colors.white24),
      ),
      child: DropdownButtonHideUnderline(
        child: DropdownButton<String>(
          value: _selectedMealType,
          dropdownColor: Colors.black87,
          icon: const Icon(Icons.arrow_drop_down, color: Colors.white),
          style: const TextStyle(color: Colors.white),
          isExpanded: true,
          onChanged: (String? newValue) {
            if (mounted) {
              setState(() {
                _selectedMealType = newValue!;
                _selectedFoods = [];
              });
            }
            _fetchSelectedFoods();
          },
          items: _mealTypes.map<DropdownMenuItem<String>>((String meal) {
            return DropdownMenuItem<String>(
              value: meal,
              child: Text(meal),
            );
          }).toList(),
        ),
      ),
    );
  }

  Widget _buildFoodSelectionArea() {
    return GestureDetector(
      onTap: () {
        if (mounted) {
          setState(() {
            _isFoodListVisible = !_isFoodListVisible;
          });
        }
      },
      child: Column(
        children: [
          TextField(
            controller: _foodSearchController,
            cursorColor: Colors.blueAccent,
            style: const TextStyle(color: Colors.white),
            decoration: InputDecoration(
              labelText: 'Search for food',
              labelStyle: const TextStyle(color: Colors.white70),
              suffixIcon: _isFoodListVisible
                  ? IconButton(
                      icon: const Icon(Icons.clear, color: Colors.white),
                      onPressed: _closeDropdown,
                    )
                  : const Icon(Icons.search, color: Colors.white),
              enabledBorder: OutlineInputBorder(
                borderSide: const BorderSide(color: Colors.white24),
                borderRadius: BorderRadius.circular(8),
              ),
              focusedBorder: OutlineInputBorder(
                borderSide: const BorderSide(color: Colors.white),
                borderRadius: BorderRadius.circular(8),
              ),
            ),
            onTap: () {
              if (mounted) {
                setState(() {
                  _isFoodListVisible = true;
                });
              }
            },
            onChanged: (value) {
              if (mounted) {
                setState(() {
                  if (value.isNotEmpty) {
                    _filteredFoodOptions = _foodOptions
                        .where((item) => item.meal
                            .toLowerCase()
                            .contains(value.toLowerCase()))
                        .toList();
                  } else {
                    _filteredFoodOptions = List.from(_foodOptions);
                  }
                });
              }
            },
          ),
          const SizedBox(height: 10),
          if (_isFoodListVisible) _buildFoodList(),
        ],
      ),
    );
  }

  Widget _buildFoodList() {
    return Container(
      decoration: BoxDecoration(
        color: Colors.grey[900],
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: Colors.white24),
      ),
      constraints: const BoxConstraints(
        maxHeight: 200,
      ),
      child: PrimaryScrollController(
        controller: _foodListScrollController,
        child: Scrollbar(
          thumbVisibility: true,
          child: ListView.builder(
            controller: _foodListScrollController,
            itemCount: _foodSearchController.text.isEmpty
                ? _foodOptions.length
                : _filteredFoodOptions.length,
            shrinkWrap: true,
            itemBuilder: (context, index) {
              final foodItem = _foodSearchController.text.isEmpty
                  ? _foodOptions[index]
                  : _filteredFoodOptions[index];
              final foodName = foodItem.meal;
              final isSelected = _selectedFoods.contains(foodName);

              return ListTile(
                title: Text(
                  foodName,
                  style: const TextStyle(color: Colors.white),
                ),
                trailing: Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      "${foodItem.calories} cal",
                      style: const TextStyle(color: Colors.white70),
                    ),
                    const SizedBox(width: 10),
                    if (isSelected)
                      const Icon(Icons.check, color: Colors.white),
                  ],
                ),
                onTap: () {
                  if (mounted) {
                    setState(() {
                      if (isSelected) {
                        _selectedFoods.remove(foodName);
                      } else {
                        _selectedFoods.add(foodName);
                      }
                      _updateTotalCaloriesController();
                    });
                  }
                },
              );
            },
          ),
        ),
      ),
    );
  }

  Widget _buildSelectedFoodChips() {
    return Wrap(
      spacing: 8.0,
      children: _selectedFoods.map((food) {
        return Chip(
          label: Text(
            food,
            style: const TextStyle(color: Colors.black),
          ),
          backgroundColor: Colors.white,
          deleteIcon: const Icon(Icons.close, color: Colors.black, size: 18),
          onDeleted: () {
            if (mounted) {
              setState(() {
                _selectedFoods.remove(food);
                _updateTotalCaloriesController();
              });
            }
          },
        );
      }).toList(),
    );
  }

  Widget _buildTotalCaloriesInput() {
    return TextFormField(
      controller: _totalCaloriesController,
      cursorColor: Colors.blueAccent,
      style: const TextStyle(color: Colors.white),
      keyboardType: TextInputType.number,
      decoration: InputDecoration(
        labelText: 'Total Calories (KCal)',
        labelStyle: const TextStyle(color: Colors.white70),
        enabledBorder: OutlineInputBorder(
            borderSide: const BorderSide(color: Colors.white24),
            borderRadius: BorderRadius.circular(8)),
        focusedBorder: OutlineInputBorder(
            borderSide: const BorderSide(color: Colors.white),
            borderRadius: BorderRadius.circular(8)),
      ),
    );
  }

  Widget _buildDateSelection() {
    return Column(
      children: [
        GestureDetector(
          onTap: () =>
              setState(() => _isDateDropdownOpen = !_isDateDropdownOpen),
          child: Container(
            padding: const EdgeInsets.all(12),
            decoration: BoxDecoration(
              color: Colors.grey[900],
              borderRadius: BorderRadius.circular(8),
              border: Border.all(color: Colors.white24),
            ),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  _selectedDate == "Custom"
                      ? (_customSelectedDate != null
                          ? _displayDateFormat.format(_customSelectedDate!)
                          : "Select Date")
                      : _selectedDate,
                  style: const TextStyle(color: Colors.white70),
                ),
                if (_selectedDate == "Custom")
                  IconButton(
                    icon: const Icon(Icons.calendar_today, color: Colors.white),
                    onPressed: () => _selectDate(context),
                  ),
                Icon(
                  _isDateDropdownOpen
                      ? Icons.arrow_drop_up
                      : Icons.arrow_drop_down,
                  color: Colors.white,
                ),
              ],
            ),
          ),
        ),
        if (_isDateDropdownOpen) _buildDateDropdown(),
      ],
    );
  }

  Widget _buildDateDropdown() {
    return Container(
      padding: const EdgeInsets.all(10),
      decoration: BoxDecoration(
        color: Colors.black87,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: Colors.white24),
      ),
      height: 160,
      child: PrimaryScrollController(
        controller: _dateListScrollController,
        child: Scrollbar(
          thumbVisibility: true,
          child: ListView(
            controller: _dateListScrollController,
            children: _dateOptions.map((date) {
              return RadioListTile<String>(
                title: Text(date, style: const TextStyle(color: Colors.white)),
                value: date,
                groupValue: _selectedDate,
                activeColor: Colors.white,
                onChanged: (newValue) {
                  if (mounted) {
                    setState(() {
                      _selectedDate = newValue!;
                      _isDateDropdownOpen = false;
                      if (_selectedDate == "Custom") {
                        _selectDate(context);
                      } else {
                        _fetchSelectedFoods();
                      }
                    });
                  }
                },
              );
            }).toList(),
          ),
        ),
      ),
    );
  }
}

import 'package:flutter/material.dart';
import 'package:fluttertoast/fluttertoast.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../Utils/custom_button.dart';
import '../../Services/MealEntryService/MealEntryService.dart';
import 'package:fitbite/Bloc/Models/MealEntryResponse.dart';

class MealPreferencesView extends StatefulWidget {
  const MealPreferencesView({super.key});

  @override
  _MealPreferencesViewState createState() => _MealPreferencesViewState();
}

class _MealPreferencesViewState extends State<MealPreferencesView> {
  final List<String> _selectedFavFoods = [];
  List<String> _foodOptions = [];
  bool _isFoodListVisible = false;

  static const String _prefFavFoodsKey = 'fav_foods';
  final TextEditingController _foodSearchController = TextEditingController();
  List<String> _filteredFoodOptions = [];

  final MealEntryService _mealEntryService = MealEntryService();
  late final ScrollController _foodListScrollController;

  @override
  void initState() {
    super.initState();
    _foodListScrollController = ScrollController();

    _loadSavedFavFoods();
    _fetchAllMealsAndFoods();
  }

  @override
  void dispose() {
    _foodSearchController.dispose();
    _foodListScrollController.dispose();

    super.dispose();
  }

  Future<void> _fetchAllMealsAndFoods() async {
    try {
      final List<MealCalorieResponse> response =
      await _mealEntryService.getMealCalories();
      if (mounted) {
        setState(() {
          _foodOptions =
              response.map((mealCalorie) => mealCalorie.meal).toList();
          _filteredFoodOptions = List.from(_foodOptions);
        });
      }
    } catch (e) {
      if (mounted) {
        print('Error fetching meals and foods: $e');
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('Failed to load meals and foods: $e')),
        );
      }
    }
  }

  Future<void> _saveFavFoods() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setStringList(_prefFavFoodsKey, _selectedFavFoods);
  }

  Future<void> _loadSavedFavFoods() async {
    final prefs = await SharedPreferences.getInstance();
    final savedFoods = prefs.getStringList(_prefFavFoodsKey);
    if (savedFoods != null) {
      if (mounted) {
        setState(() {
          _selectedFavFoods.addAll(savedFoods);
        });
      }
    }
  }

  void _showUpdateNotification() {
    Fluttertoast.showToast(
      msg: "Meal Preferences Updated Successfully!",
      toastLength: Toast.LENGTH_SHORT,
      gravity: ToastGravity.BOTTOM,
      backgroundColor: Colors.black,
      textColor: Colors.white,
    );
  }

  void _closeDropdown() {
    if (!mounted) return;
    setState(() {
      _isFoodListVisible = false;
      _foodSearchController.clear();
      _filteredFoodOptions =
          List.from(_foodOptions); // Reset filtered list
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text("Meal Preferences"),
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Section Title: Favorite Foods
            const Padding(
              padding: EdgeInsets.symmetric(vertical: 10.0),
              child: Text(
                "Select Favorite Foods",
                style: TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.bold,
                    color: Colors.white),
              ),
            ),
            const SizedBox(height: 5),
            const Text(
              "You can select a maximum of 3 favorite foods.",
              style: TextStyle(fontSize: 14, color: Colors.white70),
            ),
            const SizedBox(height: 8), // Added space after the text

            // Searchable Dropdown
            GestureDetector(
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
                                .where((item) =>
                                item.toLowerCase().contains(value.toLowerCase()))
                                .toList();
                          } else {
                            _filteredFoodOptions = List.from(_foodOptions);
                          }
                        });
                      }
                    },
                  ),
                  if (_isFoodListVisible) const SizedBox(height: 10),
                  if (_isFoodListVisible) _buildFoodList(),
                ],
              ),
            ),

            const SizedBox(height: 20), // Added space after dropdown

            if (_selectedFavFoods.isNotEmpty) ...[
              const Padding(
                padding: EdgeInsets.symmetric(vertical: 8.0),
                child: Text(
                  "Selected Favorite Foods:",
                  style: TextStyle(
                      fontSize: 16,
                      fontWeight: FontWeight.bold,
                      color: Colors.white),
                ),
              ),
              // Back to Wrap with Chips
              Wrap(
                spacing: 8.0,
                runSpacing: 8.0, // Add spacing between lines of chips
                children: _selectedFavFoods.asMap().entries.map((entry) {
                  final index = entry.key;
                  final food = entry.value;
                  return Chip(
                    label: Row(
                      mainAxisSize: MainAxisSize.min, // Important!
                      children: [
                        Text(
                          '${index + 1}. ', // Number
                          style: const TextStyle(color: Colors.black),
                        ),
                        Flexible( // Wrap with Flexible
                          child: Text(
                            food,
                            style: const TextStyle(color: Colors.black),
                            overflow: TextOverflow.ellipsis, // Handle overflow
                          ),
                        ),
                      ],
                    ),
                    backgroundColor: Colors.white,
                    onDeleted: () {
                      if (mounted) {
                        setState(() {
                          _selectedFavFoods.remove(food);
                          _saveFavFoods();
                        });
                      }
                    },
                    deleteIcon:
                    const Icon(Icons.close, color: Colors.black, size: 18),
                  );
                }).toList(),
              ),
            ],


            const SizedBox(height: 20),

            // Update Button
            Center(
              child: CustomButton(
                  text: "Update",
                  onPressed: () {
                    _showUpdateNotification();
                    _saveFavFoods();
                  }),
            ),
          ],
        ),
      ),
    );
  }
  Widget _buildFoodList() {
    return Container(
      decoration: BoxDecoration(
        color:
        _selectedFavFoods.length >= 3 ? Colors.grey[700] : Colors.grey[900],
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: Colors.white24),
      ),
      constraints: const BoxConstraints(
        maxHeight: 200,
      ),
      child: AbsorbPointer(
        absorbing: _selectedFavFoods.length >= 3,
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
                final food = _foodSearchController.text.isEmpty
                    ? _foodOptions[index]
                    : _filteredFoodOptions[index];
                final isSelected = _selectedFavFoods.contains(food);

                return CheckboxListTile(
                  title: Text(
                    food,
                    style: TextStyle(
                        color: _selectedFavFoods.length >= 3
                            ? Colors.grey[400]
                            : Colors.white),
                  ),
                  value: isSelected,
                  activeColor: Colors.white,
                  checkColor: Colors.black,
                  onChanged: (selected) {
                    if (mounted && (selected != null)) {
                      setState(() {
                        if (selected) {
                          if (_selectedFavFoods.length < 3) {
                            _selectedFavFoods.add(food);
                          } else {
                            Fluttertoast.showToast(
                              msg: "You can only select up to 3 foods.",
                              toastLength: Toast.LENGTH_SHORT,
                              gravity: ToastGravity.BOTTOM,
                            );
                          }
                        } else {
                          _selectedFavFoods.remove(food); // Always allow removal
                        }
                        _saveFavFoods();
                      });
                    }
                  },
                  enabled: _selectedFavFoods.length < 3 || isSelected, //correct

                );
              },
            ),
          ),
        ),
      ),
    );
  }
}
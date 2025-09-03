import 'package:fitbite/Bloc/Models/DiningHallResponse.dart';
import 'package:fitbite/Bloc/Models/MealPeriodResponse.dart';
import 'package:fitbite/Bloc/Utils/ImageService.dart';
import 'package:fitbite/Services/MealPeriodService/MealPeriodService.dart';
import 'package:fitbite/Views/Utils/MenuItems.dart';
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:shared_preferences/shared_preferences.dart'; // Import shared_preferences


class DiningHallDetailScreen extends StatefulWidget {
  final DiningHallResponse diningHallResponse;

  const DiningHallDetailScreen({Key? key, required this.diningHallResponse})
      : super(key: key);

  @override
  State<DiningHallDetailScreen> createState() => _DiningHallDetailScreenState();
}

class _DiningHallDetailScreenState extends State<DiningHallDetailScreen> {
  int? periodId;
  bool _vegetarian = false;
  bool _nonVegetarian = false;
  bool _vegan = false;
  bool _glutenFree = false; // Boolean for the Switch

  bool _showFilters = false;
  bool _showSearch = false;
  final TextEditingController _searchController = TextEditingController();
  String _searchText = "";
  String _todayDate = "";
  List<MealPeriodResponse> _mealPeriods = [];
  String _menuMode = "Today"; // "Today" or "All List"
  List<String> _selectedFavFoods = []; // To store favorite foods
  static const String _prefFavFoodsKey = 'fav_foods'; //Shared preference key
  @override
  void initState() {
    super.initState();
    _todayDate = DateFormat('yyyy-MM-dd').format(DateTime.now());
    _searchController.addListener(_onSearchTextChanged);
    _loadMealPeriods();
    _loadSavedFavFoods(); // Load favorites
  }
  Future<void> _loadSavedFavFoods() async {
    final prefs = await SharedPreferences.getInstance();
    final savedFoods = prefs.getStringList(_prefFavFoodsKey);
    if (savedFoods != null && mounted) { //Check mounted
      setState(() {
        _selectedFavFoods = savedFoods;
      });
    }
  }

  Future<void> _loadMealPeriods() async {
    try {
      List<MealPeriodResponse> periods = await MealPeriodService().list();
      setState(() {
        _mealPeriods = periods;
        if (_mealPeriods.isNotEmpty) {
          periodId = _getCurrentPeriodId();
        }
      });
    } catch (e) {
      print("Error loading meal periods: $e");
    }
  }
  int _getCurrentPeriodId() {
    final now = DateTime.now();
    final currentTime = TimeOfDay.fromDateTime(now);

    for (final period in _mealPeriods) {
      final startTime = _parseTimeOfDay(period.mealStartTime);
      final endTime = _parseTimeOfDay(period.mealEndTime);

      if (_isTimeWithinPeriod(currentTime, startTime, endTime)) {
        return period.periodId;
      }
    }
    return _mealPeriods.first.periodId;  //return default id.
  }

// return time of the day.
  TimeOfDay _parseTimeOfDay(String time) {
    final format = DateFormat("yyyy-MM-ddTHH:mm:ss"); // Use the correct format
    final parsedTime = format.parse(time);
    return TimeOfDay.fromDateTime(parsedTime);

  }

// Check if time lies between two time.
  bool _isTimeWithinPeriod(TimeOfDay currentTime, TimeOfDay startTime,
      TimeOfDay endTime) {
    final currentMinutes = currentTime.hour * 60 + currentTime.minute;
    final startMinutes = startTime.hour * 60 + startTime.minute;
    final endMinutes = endTime.hour * 60 + endTime.minute;

    // Handle cases where the period spans across midnight
    if (startMinutes > endMinutes) {
      return currentMinutes >= startMinutes || currentMinutes < endMinutes;
    }

    return currentMinutes >= startMinutes && currentMinutes < endMinutes;

  }

  @override
  void dispose() {
    _searchController.removeListener(_onSearchTextChanged);
    _searchController.dispose();
    super.dispose();
  }

  void _onSearchTextChanged() {
    setState(() {
      _searchText = _searchController.text;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(widget.diningHallResponse.locationName),
        backgroundColor: Colors.black,
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 8.0),
            child: DropdownButton<String>(
              value: _menuMode,
              dropdownColor: Colors.black,
              icon: const Icon(Icons.arrow_drop_down, color: Colors.white),
              style: const TextStyle(color: Colors.white),
              onChanged: (String? newValue) {
                setState(() {
                  _menuMode = newValue!;
                  // Reset filters and search.
                  _searchText = "";
                  _searchController.clear();
                  _vegetarian = false;
                  _nonVegetarian = false;
                  _vegan = false;
                  _glutenFree = false; // Reset gluten-free
                  _showFilters = false;
                  _showSearch = false;
                });
              },
              items: <String>['Today', 'All List']
                  .map<DropdownMenuItem<String>>((String value) {
                return DropdownMenuItem<String>(
                  value: value,
                  child: Text(value, style: const TextStyle(color: Colors.white)),
                );
              }).toList(),
            ),
          ),
        ],
      ),
      backgroundColor: Colors.black,
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Dining Hall Image
            ClipRRect(
              borderRadius: BorderRadius.circular(10),
              child: Image.network(
                diningHallEndpoint(
                    locationURL: widget.diningHallResponse.locationImageUrl),
                errorBuilder: (context, _, stackTrace) {
                  return Image.asset("assets/icon/howe_dining_hall_final.png");
                },
                height: 250,
                width: double.infinity,
                fit: BoxFit.cover,
              ),
            ),
            const SizedBox(height: 20),

            Container(
              padding: const EdgeInsets.all(20),
              width: double.infinity,
              decoration: BoxDecoration(
                color: Colors.grey[850],
                borderRadius: BorderRadius.circular(10),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Address: ${widget.diningHallResponse.fullAddress}',
                    style: const TextStyle(fontSize: 16, color: Colors.white),
                  ),
                  const SizedBox(height: 10),
                  Text(
                    'Hours of Operation: ${widget.diningHallResponse.operationHours}',
                    style: const TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.bold,
                        color: Colors.white),
                  ),
                  const SizedBox(height: 20),
                ],
              ),
            ),
            const SizedBox(height: 10),
            const Divider(),

            // Meal Periods (Breakfast, Lunch, Dinner)
            Padding(
              padding: const EdgeInsets.only(left: 16.0),
              child: SizedBox(
                width: MediaQuery.of(context).size.width * 0.9,
                height: 50,
                child: ListView.builder(
                  scrollDirection: Axis.horizontal,
                  itemCount: _mealPeriods.length,
                  itemBuilder: (context, index) {
                    final item = _mealPeriods[index];
                    return Center(
                      child: InkWell(
                        onTap: () {
                          setState(() {
                            periodId = item.periodId;
                            _searchText = "";
                            _searchController.clear();
                            _vegetarian = false; //Clear on Period change
                            _nonVegetarian = false;
                            _vegan = false;
                            _glutenFree = false;
                          });
                        },
                        borderRadius: BorderRadius.circular(8),
                        splashColor: Colors.white.withOpacity(0.2),
                        highlightColor: Colors.white.withOpacity(0.1),
                        child: Padding(
                          padding: const EdgeInsets.all(8.0),
                          child: Container(
                            constraints: const BoxConstraints(
                                minWidth: 75, maxWidth: double.infinity),
                            alignment: Alignment.center,
                            padding:
                            const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                            child: Text(
                              item.mealPeriodName,
                              style: TextStyle(
                                color: periodId == item.periodId
                                    ? Colors.white // Selected: White and Bold
                                    : Colors.grey, // Not selected: Grey
                                fontWeight: periodId == item.periodId
                                    ? FontWeight.bold
                                    : FontWeight.normal,
                              ),
                            ),
                          ),
                        ),
                      ),
                    );
                  },
                ),
              ),
            ),

            const Divider(),
            // Search and Filter Controls
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                // Search Icon Button
                IconButton(
                  icon: Icon(
                    _showSearch ? Icons.close : Icons.search,
                    color: Colors.white,
                  ),
                  onPressed: () {
                    setState(() {
                      _showSearch = !_showSearch;
                      if (!_showSearch) {
                        _searchController.clear();
                        _searchText = ""; // Clear search text
                      }
                    });
                  },
                ),

                // Filter Icon Button
                IconButton(
                  icon: const Icon(
                    Icons.filter_list,
                    color: Colors.white,
                  ),
                  onPressed: () {
                    setState(() {
                      _showFilters = !_showFilters;
                    });
                  },
                ),
              ],
            ),

            // Search Bar (Conditionally Visible)
            if (_showSearch) ...[
              TextField(
                controller: _searchController,
                style: const TextStyle(color: Colors.white),
                decoration: InputDecoration(
                  hintText: 'Search for food...',
                  hintStyle: TextStyle(color: Colors.grey[400]),
                  prefixIcon: const Icon(Icons.search, color: Colors.grey),
                  filled: true,
                  fillColor: Colors.grey[800],
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(10),
                    borderSide: BorderSide.none,
                  ),
                ),
              ),
              const SizedBox(height: 10),
            ],

            // Filter Section
            if (_showFilters) ...[
              Container(
                padding: const EdgeInsets.all(16.0),
                width: double.infinity,
                decoration: BoxDecoration(
                  color: Colors.grey[850],
                  borderRadius: BorderRadius.circular(10.0),
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Text(
                      'Filter Options',
                      style: TextStyle(
                        fontSize: 18,
                        fontWeight: FontWeight.bold,
                        color: Colors.white,
                      ),
                    ),
                    const SizedBox(height: 10),
                    Row(
                      children: [
                        _buildCheckboxOption("Veg", _vegetarian, (value) {
                          setState(() {
                            _vegetarian = value;
                          });
                        }),
                        _buildCheckboxOption("Non-Veg", _nonVegetarian, (value) {
                          setState(() {
                            _nonVegetarian = value;
                          });
                        }),
                        _buildCheckboxOption("Vegan", _vegan, (value) {
                          setState(() {
                            _vegan = value;
                          });
                        }),
                      ],
                    ),
                    Row(
                      children: [
                        // Use _buildSwitchOption for Gluten Free
                        Expanded(
                          child: _buildSwitchOption(
                              "Gluten Free", _glutenFree, (value) {
                            setState(() {
                              _glutenFree = value;
                            });
                          }),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 10),
            ],

            if (periodId != null)
              MenuItems(
                locationId: widget.diningHallResponse.locationId,
                periodId: periodId!,
                searchText: _searchText,
                vegetarian: _vegetarian,
                nonVegetarian: _nonVegetarian,
                vegan: _vegan,
                glutenFree: _glutenFree,  // Pass boolean
                date: _menuMode == "Today" ? _todayDate : "",
                favoriteFoods: _selectedFavFoods, // Pass favorite foods

              ),
          ],
        ),
      ),
    );
  }

  Widget _buildCheckboxOption(
      String label, bool value, Function(bool) onChanged) {
    return Expanded(
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Checkbox(
            value: value,
            onChanged: (bool? newValue) {
              onChanged(newValue ?? false);
            },
            checkColor: Colors.white,
            fillColor: MaterialStateProperty.resolveWith<Color>(
                    (Set<MaterialState> states) {
                  if (states.contains(MaterialState.selected)) {
                    return Colors.green;
                  }
                  return Colors.grey;
                }),
          ),
          Expanded(
            child: Text(label, style: const TextStyle(color: Colors.white)),
          )
        ],
      ),
    );
  }
// New _buildSwitchOption function with Transform.scale
  Widget _buildSwitchOption(String label, bool value, Function(bool) onChanged) {
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Text(label, style: const TextStyle(color: Colors.white)), // Label
        const SizedBox(width: 8), // Space between label and switch
        Transform.scale(
          scale: 0.7, // Adjust this value to change the size (0.7 = 70% of original size)
          child: Switch(
            value: value,
            onChanged: (bool newValue) {
              onChanged(newValue);
            },
            activeColor: Colors.green, // Customize as needed
            inactiveThumbColor: Colors.grey, // Customize as needed
            inactiveTrackColor: Colors.grey.shade400, // Customize as needed
          ),
        ),
      ],
    );
  }
}
import 'package:fitbite/Bloc/Models/MenuItemResponse.dart';
import 'package:fitbite/Services/MenuItemsService/MenuItemService.dart';
import 'package:fitbite/Views/MenuItemDetail/MenuItemDetail.dart';
import 'package:flutter/material.dart';
import 'package:skeletonizer/skeletonizer.dart';
import 'package:shared_preferences/shared_preferences.dart'; // Import

class MenuItems extends StatefulWidget {
  final int locationId;
  final int periodId;
  final String searchText;
  final bool vegetarian;
  final bool nonVegetarian;
  final bool vegan;
  final bool glutenFree;
  final String date;
  final List<String> favoriteFoods;

  const MenuItems({
    Key? key,
    required this.locationId,
    required this.periodId,
    required this.searchText,
    required this.vegetarian,
    required this.nonVegetarian,
    required this.vegan,
    required this.glutenFree,
    required this.date,
    required this.favoriteFoods,
  }) : super(key: key);

  @override
  State<MenuItems> createState() => _MenuItemsState();
}

class _MenuItemsState extends State<MenuItems> {
  bool _isLoading = true;
  List<MenuItemResponse> _menuItems = [];
  String? _currentDate;
  int? _currentLocationId;
  List<String> _favoriteFoods = []; // Local storage for favorites
  static const String _prefFavFoodsKey = 'fav_foods';

  @override
  void initState() {
    super.initState();
    _loadFavoriteFoods(); // Load favorites!
    _loadData();
  }

  Future<void> _loadFavoriteFoods() async {
    final prefs = await SharedPreferences.getInstance();
    final savedFoods = prefs.getStringList(_prefFavFoodsKey);
    if (savedFoods != null && mounted) { // Check if mounted before setState
      setState(() {
        _favoriteFoods = savedFoods;
      });
    }
  }

  @override
  void didUpdateWidget(covariant MenuItems oldWidget) {
    super.didUpdateWidget(oldWidget);

    if (oldWidget.locationId != widget.locationId ||
        oldWidget.date != widget.date || oldWidget.favoriteFoods != widget.favoriteFoods) {
      _loadFavoriteFoods();
      _loadData();
    }
  }

  Future<void> _loadData() async {
    if(!mounted) return;
    setState(() {
      _isLoading = true;
    });

    try {
      List<MenuItemResponse> fetchedItems = await MenuItemService()
          .getByLocationId(widget.locationId, widget.date);
      if(mounted){
        setState(() {
          _menuItems = fetchedItems;
          _currentDate = widget.date;
          _currentLocationId = widget.locationId;
        });
      }
    } catch (e) {
      print("Error loading menu items: $e");
      if(mounted){
        setState(() {
          _menuItems = [];
        });
      }
    } finally {
      if(mounted){
        setState(() {
          _isLoading = false;
        });
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_isLoading) {
      return SizedBox(
        height: 500,
        width: double.infinity,
        child: Skeletonizer(
          child: Column(
            children: List.generate(
              4,
                  (index) => const Card(
                child: Padding(
                  padding: EdgeInsets.all(16.0),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      SizedBox(
                          width: 150,
                          height: 16,
                          child: DecoratedBox(
                              decoration: BoxDecoration(color: Colors.grey))),
                      SizedBox(height: 8),
                      SizedBox(
                          width: 250,
                          height: 12,
                          child: DecoratedBox(
                              decoration: BoxDecoration(color: Colors.grey))),
                    ],
                  ),
                ),
              ),
            ),
          ),
        ),
      );
    }

    Map<int, List<MenuItemResponse>> groupedItems = {};
    for (var item in _menuItems) {
      groupedItems.putIfAbsent(item.mealPeriodId, () => []).add(item);
    }

    List<MenuItemResponse> filteredMenuItems =
        groupedItems[widget.periodId] ?? [];

    filteredMenuItems = filteredMenuItems.where((item) {
      bool matchesSearch = item.itemName
          .toLowerCase()
          .contains(widget.searchText.toLowerCase());

      bool matchesDietary = (widget.vegetarian && item.vegetarian) ||
          (widget.nonVegetarian && !item.vegetarian) ||
          (widget.vegan && item.vegan) ||
          (!widget.vegetarian && !widget.nonVegetarian && !widget.vegan);

      bool matchesGlutenFree = !widget.glutenFree || item.glutenFree;

      return matchesSearch && matchesDietary && matchesGlutenFree;
    }).toList();

    // Sort: Favorites first
    filteredMenuItems.sort((a, b) {
      bool aIsFavorite = _favoriteFoods.contains(a.itemName);
      bool bIsFavorite = _favoriteFoods.contains(b.itemName);
      if (aIsFavorite && !bIsFavorite) {
        return -1; // a comes before b
      } else if (!aIsFavorite && bIsFavorite) {
        return 1; // b comes before a
      } else {
        return 0; // Maintain original order
      }
    });

    if (filteredMenuItems.isEmpty) {
      return const Center(
        child: Text("No menu items found."),
      );
    }

    return IntrinsicHeight(
      child: Column(
        children: filteredMenuItems
            .map((menuItem) => _buildMenuItemCar(menuItem))
            .toList(),
      ),
    );
  }

  Widget _buildMenuItemCar(MenuItemResponse menuItem) {
    bool isFavorite = _favoriteFoods.contains(menuItem.itemName); // Use local list

    return Card(
      // No color change
      child: InkWell(
        onTap: () {
          Navigator.of(context).push(MaterialPageRoute(
              builder: (context) => MenuItemDetail(menuItem: menuItem)));
        },
        child: ListTile(
          title: Row(
            children: [
              Expanded(
                child: Text(
                  menuItem.itemName,
                  overflow: TextOverflow.ellipsis,
                ),
              ),
              if (isFavorite) ...[
                const SizedBox(width: 8),
                const Icon(Icons.favorite,
                    color: Colors.red), // Use a red heart
              ],
            ],
          ),
          subtitle: Row(
            children: [
              Expanded(
                child: Text(
                  menuItem.itemDescription,
                  overflow: TextOverflow.ellipsis,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
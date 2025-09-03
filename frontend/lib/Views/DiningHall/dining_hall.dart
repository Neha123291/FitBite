import 'package:fitbite/Bloc/Logger/Loggers.dart';
import 'package:fitbite/Bloc/Models/DiningHallResponse.dart';
import 'package:fitbite/Bloc/Utils/ImageService.dart';
import 'package:fitbite/Services/DiningHallService/DiningHallService.dart';
import 'package:flutter/material.dart';
import 'package:skeletonizer/skeletonizer.dart';

import 'dining_hall_detail_screen.dart';

class DiningHalls extends StatefulWidget {
  const DiningHalls({super.key});

  @override
  State<DiningHalls> createState() => _DiningHallsState();
}

class _DiningHallsState extends State<DiningHalls> {
  final TextEditingController _searchController = TextEditingController();
  List<DiningHallResponse> _allDiningHalls = [];
  List<DiningHallResponse> _filteredDiningHalls = [];
  bool _isSearching = false;

  @override
  void initState() {
    super.initState();
  }

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  void _filterDiningHalls(String query) {
    setState(() {
      _filteredDiningHalls = _allDiningHalls
          .where((hall) =>
          hall.locationName.toLowerCase().contains(query.toLowerCase()))
          .toList();
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        // Conditionally render title or search bar
        title: _isSearching
            ? TextField(
          controller: _searchController,
          style: const TextStyle(color: Colors.white),
          onChanged: _filterDiningHalls,
          autofocus: true, // Automatically focus on the search field
          decoration: InputDecoration(
            hintText: 'Search Dining Halls...',
            hintStyle: TextStyle(color: Colors.grey[400]),
            border: InputBorder.none, // Remove the underline
            suffixIcon: IconButton(
              icon: const Icon(Icons.clear, color: Colors.white),
              onPressed: () {
                setState(() {
                  _isSearching = false; // Exit search mode
                  _searchController.clear();
                  _filterDiningHalls(''); // Clear filter
                });
              },
            ),
          ),
        )
            : const Text("Dining Halls"),
        backgroundColor: Colors.black,
        actions: [
          // Show search icon only when not searching
          if (!_isSearching)
            IconButton(
              icon: const Icon(Icons.search),
              onPressed: () {
                setState(() {
                  _isSearching = true; // Enter search mode
                });
              },
            ),
        ],
      ),
      backgroundColor: Colors.black,
      body: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 10),
        child: Column(
          children: [
            // Dining Hall List (No search bar here anymore)
            Expanded(
              child: FutureBuilder<List<DiningHallResponse>>(
                future: DiningHallService().list(),
                builder: (context, snapshot) {
                  if (snapshot.connectionState == ConnectionState.waiting &&
                      _allDiningHalls.isEmpty) {
                    return Skeletonizer(
                      enabled: true,
                      child: ListView.builder(
                        itemCount: 3,
                        itemBuilder: (context, index) => _skeletonCard(),
                      ),
                    );
                  } else if (snapshot.hasError) {
                    return Center(
                        child: Text(
                          'Error: ${snapshot.error}',
                          style: const TextStyle(color: Colors.white),
                        ));
                  } else if (!snapshot.hasData || snapshot.data!.isEmpty) {
                    return const Center(
                      child: Column(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          Icon(Icons.sentiment_dissatisfied_outlined,
                              size: 108, color: Colors.grey),
                          Text(
                            "Sorry for the delay! \n Our database is on a coffee break and hasn’t been updated yet.\nPlease try again later",
                            textAlign: TextAlign.center,
                            style: TextStyle(
                              fontSize: 16,
                              leadingDistribution:
                              TextLeadingDistribution.proportional,
                            ),
                          )
                        ],
                      ),
                    );
                  }

                  if (_allDiningHalls.isEmpty) {
                    _allDiningHalls = snapshot.data!;
                    _filteredDiningHalls = _allDiningHalls;
                  }

                  return ListView.builder(
                    physics: const BouncingScrollPhysics(),
                    itemCount: _filteredDiningHalls.length,
                    itemBuilder: (context, index) =>
                        residenceCard(hall: _filteredDiningHalls[index]),
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget residenceCard({required DiningHallResponse hall}) {
    return GestureDetector(
      onTap: () => Navigator.push(
        context,
        MaterialPageRoute(
          builder: (context) =>
              DiningHallDetailScreen(diningHallResponse: hall),
        ),
      ),
      child: Container(
        width: double.infinity,
        margin: const EdgeInsets.symmetric(vertical: 10),
        decoration: BoxDecoration(
          color: Colors.grey[900],
          borderRadius: BorderRadius.circular(10),
          boxShadow: [
            BoxShadow(color: Colors.black.withOpacity(0.3), blurRadius: 5)
          ],
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            ClipRRect(
              borderRadius:
              const BorderRadius.vertical(top: Radius.circular(10)),
              child: Image.network(
                  diningHallEndpoint(locationURL: hall.locationImageUrl),
                  errorBuilder: (context, _, stackTrace) {
                    logError(
                        error: "Could not load image for ${hall.locationName}",
                        stackTrace: stackTrace!);
                    return Image.asset("assets/icon/howe_dining_hall_final.png");
                  }, height: 250, width: double.infinity, fit: BoxFit.cover),
            ),
            Padding(
              padding: const EdgeInsets.all(10.0),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    hall.locationName,
                    style: const TextStyle(
                        fontWeight: FontWeight.bold,
                        fontSize: 18,
                        color: Colors.white),
                  ),
                  const SizedBox(height: 5),
                  Text(
                    hall.fullAddress,
                    style: const TextStyle(fontSize: 14, color: Colors.white70),
                  ),
                  const SizedBox(height: 5),
                  Text(
                    hall.operationHours,
                    style: const TextStyle(
                        fontSize: 14,
                        fontWeight: FontWeight.w500,
                        color: Colors.white),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _skeletonCard() {
    return Container(
      width: double.infinity,
      margin: const EdgeInsets.symmetric(vertical: 10),
      decoration: BoxDecoration(
        color: Colors.grey[900],
        borderRadius: BorderRadius.circular(10),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            height: 250,
            width: double.infinity,
            color: Colors.grey[800], // Placeholder color
          ),
          Padding(
            padding: const EdgeInsets.all(10.0),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Container(
                  height: 18,
                  width: 200,
                  color: Colors.grey[800],
                ),
                const SizedBox(height: 5),
                Container(
                  height: 14,
                  width: 150,
                  color: Colors.grey[800],
                ),
                const SizedBox(height: 5),
                Container(
                  height: 14,
                  width: 100,
                  color: Colors.grey[800],
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
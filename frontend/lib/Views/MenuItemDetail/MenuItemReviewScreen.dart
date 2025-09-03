import 'package:flutter/material.dart';
import 'package:fitbite/Bloc/Models/MenuItemResponse.dart';
import 'package:fitbite/Services/Feedback/FeedbackService.dart';
import 'package:fitbite/Bloc/Models/FeedbackResponse.dart';
import 'package:fitbite/Bloc/Models/FeedbackRequest.dart';
import 'package:shared_preferences/shared_preferences.dart';

class MenuItemReviewScreen extends StatefulWidget {
  final MenuItemResponse menuItem;

  MenuItemReviewScreen({Key? key, required this.menuItem}) : super(key: key);

  @override
  State<MenuItemReviewScreen> createState() => _MenuItemReviewScreenState();
}

class _MenuItemReviewScreenState extends State<MenuItemReviewScreen> {
  final TextEditingController _reviewController = TextEditingController();
  late Future<List<FeedbackResponse>> _feedbackFuture;
  final FeedbackService _feedbackService = FeedbackService();

  int _selectedRating = 5;

  @override
  void initState() {
    super.initState();
    _loadFeedback();
  }

  void _loadFeedback() {
    setState(() {
      _feedbackFuture =
          _feedbackService.getFeedbackForMenuItem(widget.menuItem.itemId);
    });
  }

  Future<void> _submitReview() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      final userId = prefs.getInt("userId") ?? 0;

      final rating = _selectedRating;

      final timestamp = DateTime.now().toIso8601String();

      final feedbackText = _reviewController.text.trim();

      final request = FeedbackRequest(
        menuItemId: widget.menuItem.itemId,
        userId: userId,
        rating: rating,
        feedbackText: feedbackText,
        timestamp: timestamp,
      );

      await _feedbackService.createFeedback(request);

      _reviewController.clear();

      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Review Submitted Successfully')),
      ).closed.then((_){
        Navigator.of(context).pop();
      });


    } catch (e) {

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Failed to submit review: $e')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text("Review ${widget.menuItem.itemName}"),
        backgroundColor: Colors.black,
      ),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: SingleChildScrollView(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                "Write a review for ${widget.menuItem.itemName}:",
                style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
              ),
              const SizedBox(height: 10),

              TextField(
                controller: _reviewController,
                maxLines: 5,
                decoration: const InputDecoration(
                  hintText: "Enter your review...",
                  border: OutlineInputBorder(),
                ),
              ),
              const SizedBox(height: 20),

              Row(
                mainAxisAlignment: MainAxisAlignment.center,
                children: List.generate(5, (index) {
                  return IconButton(
                    icon: Icon(
                      Icons.star,
                      color: index < _selectedRating ? Colors.amber : Colors.grey,
                    ),
                    onPressed: () {
                      setState(() {
                        _selectedRating = index + 1;
                      });
                    },
                  );
                }),
              ),
              const SizedBox(height: 20),

              Center(
                child: ElevatedButton(
                  onPressed: _submitReview,
                  style: ElevatedButton.styleFrom(
                    shape: const StadiumBorder(),
                    backgroundColor: Colors.white,
                    foregroundColor: Colors.black,
                    padding: const EdgeInsets.symmetric(
                      horizontal: 32,
                      vertical: 12,
                    ),
                    textStyle: const TextStyle(fontSize: 16),
                  ),
                  child: const Text("Submit"),
                ),
              ),
              const SizedBox(height: 20),

              const Divider(thickness: 1.5),
              const SizedBox(height: 10),

              const Text(
                "User Reviews",
                style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
              ),
              const SizedBox(height: 10),

              FutureBuilder<List<FeedbackResponse>>(
                future: _feedbackFuture,
                builder: (context, snapshot) {
                  if (snapshot.connectionState == ConnectionState.waiting) {
                    return const Center(child: CircularProgressIndicator());
                  } else if (snapshot.hasError) {
                    return Center(
                      child: Text("Error loading reviews: ${snapshot.error}"),
                    );
                  } else if (!snapshot.hasData || snapshot.data!.isEmpty) {
                    return const Center(child: Text("No reviews yet."));
                  } else {
                    List<Review> reviews = snapshot.data!
                        .map((feedback) => Review(
                      userName: feedback.user.fullName,
                      rating: feedback.rating,
                      text: feedback.feedbackText,
                    ))
                        .toList();
                    return ReviewListWidget(reviews: reviews);
                  }
                },
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class Review {
  final String userName;
  final int rating;
  final String text;

  Review({
    required this.userName,
    required this.rating,
    required this.text,
  });
}

class ReviewListWidget extends StatelessWidget {
  final List<Review> reviews;

  const ReviewListWidget({Key? key, required this.reviews}) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return ListView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      itemCount: reviews.length,
      itemBuilder: (context, index) {
        final review = reviews[index];
        return ReviewCard(review: review);
      },
    );
  }
}

class ReviewCard extends StatelessWidget {
  final Review review;

  const ReviewCard({Key? key, required this.review}) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: const EdgeInsets.symmetric(vertical: 6),
      child: Padding(
        padding: const EdgeInsets.all(12.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(review.userName, style: const TextStyle(fontWeight: FontWeight.bold)),
            const SizedBox(height: 4),
            Row(
              children: List.generate(5, (index) {
                return Icon(
                  Icons.star,
                  size: 16,
                  color: index < review.rating ? Colors.amber : Colors.grey,
                );
              }),
            ),
            const SizedBox(height: 8),
            Text(review.text),
          ],
        ),
      ),
    );
  }
}

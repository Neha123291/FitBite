import 'package:fitbite/Bloc/Models/MenuItemResponse.dart';
import 'package:fitbite/Bloc/Models/NutritionalInformationResponse.dart';
import 'package:fitbite/Bloc/Utils/Extensions.dart';
import 'package:fitbite/Services/NutritionalInformationService/NutritionalInformationService.dart';
import 'package:flutter/material.dart';
import 'package:skeletonizer/skeletonizer.dart';
import 'package:fitbite/Views/MenuItemDetail/MenuItemReviewScreen.dart';
import '../Utils/expandable_text.dart';

class MenuItemDetail extends StatefulWidget {
  final MenuItemResponse menuItem;

  const MenuItemDetail({Key? key, required this.menuItem}) : super(key: key);

  @override
  State<MenuItemDetail> createState() => _MenuItemDetailState();
}

class _MenuItemDetailState extends State<MenuItemDetail> {
  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        iconTheme: const IconThemeData(color: Colors.white),
        backgroundColor: Colors.black,
        title: Text(
          widget.menuItem.itemName,
          style: const TextStyle(color: Colors.white),
        ),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 20.0),
            child: ReviewButton(
              onPressed: () {
                Navigator.push(
                  context,
                  MaterialPageRoute(
                    builder: (context) => MenuItemReviewScreen(
                      menuItem: widget.menuItem,
                    ),
                  ),
                );
              },
            ),
          ),
        ],
      ),
      backgroundColor: Colors.black,
      body: SafeArea(
        child: Center(
          child: FutureBuilder(
            future: NutritionalInformationService().getByItemId(widget.menuItem.itemId),
            builder: (context, snapshot) {
              if (!snapshot.hasData) {
                return Skeletonizer(
                  child: ListView(
                    children: List.generate(
                      4,
                          (index) => ListTile(
                        title: const Text(
                          "This is a title,This is a title,This is a title,"
                              "This is a title,This is a title,This is a title,"
                              "This is a title,This is a title,This is a title,",
                        ),
                        subtitle: const Text("This is subtitle"),
                      ),
                    ),
                  ),
                );
              }

              NutritionalInformationResponse? nutritionalInformationResponse =
                  snapshot.data;
              Map<String, String> prettyJson =
              nutritionalInformationResponse!.toPrettyJson();

              prettyJson.remove("Ingredients");

              return ListView(
                children: [
                  Padding(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 20,
                      vertical: 10,
                    ),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.center,
                      children: [
                        const Text(
                          "Ingredients",
                          style: TextStyle(
                            fontSize: 18,
                            fontWeight: FontWeight.bold,
                            color: Colors.white,
                          ),
                          textAlign: TextAlign.center,
                        ),
                        const SizedBox(height: 10),
                        Center(
                          child: ExpandableText(
                            text: nutritionalInformationResponse.ingredients,
                            textColor: Colors.white,
                            expandColor: Colors.blue,
                          ),
                        ),
                      ],
                    ),
                  ),
                  const Divider(
                    color: Colors.grey,
                    thickness: 1,
                    indent: 20,
                    endIndent: 20,
                  ),
                  ...prettyJson.entries.map((item) {
                    return ListTile(
                      title: Text(
                        item.key.toTitleCase(),
                        style: const TextStyle(
                          fontWeight: FontWeight.bold,
                          color: Colors.white,
                        ),
                      ),
                      trailing: Text(
                        item.value.toString(),
                        style: const TextStyle(
                          fontSize: 14,
                          color: Colors.white,
                        ),
                      ),
                    );
                  }).toList(),
                  const SizedBox(height: 20),
                  const SizedBox(height: 20),
                ],
              );
            },
          ),
        ),
      ),
    );
  }
}

class ReviewButton extends StatelessWidget {
  final VoidCallback onPressed;

  const ReviewButton({Key? key, required this.onPressed}) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return ElevatedButton(
      onPressed: onPressed,
      style: ButtonStyle(
        backgroundColor: WidgetStateProperty.all(Colors.white),
        foregroundColor: WidgetStateProperty.all(Colors.black),
        elevation: WidgetStateProperty.all(0),
        shape: WidgetStateProperty.all(
          RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(20),
          ),
        ),
      ),
      child: const Text("Review"),
    );
  }
}

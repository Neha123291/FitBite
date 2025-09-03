import 'package:flutter/material.dart';

class ExpandableText extends StatefulWidget {
  final String text;
  final int maxLength;
  final Color textColor;
  final Color expandColor;

  const ExpandableText({
    Key? key,
    required this.text,
    this.maxLength = 100,
    this.textColor = Colors.white,  // Default text color
    this.expandColor = Colors.blue, // "Show More" color
  }) : super(key: key);

  @override
  _ExpandableTextState createState() => _ExpandableTextState();
}

class _ExpandableTextState extends State<ExpandableText> {
  bool _isExpanded = false;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          _isExpanded
              ? widget.text
              : (widget.text.length > widget.maxLength
              ? "${widget.text.substring(0, widget.maxLength)}..."
              : widget.text),
          style: TextStyle(fontSize: 16, color: widget.textColor),
        ),
        if (widget.text.length > widget.maxLength)
          GestureDetector(
            onTap: () {
              setState(() {
                _isExpanded = !_isExpanded;
              });
            },
            child: Text(
              _isExpanded ? "Show Less" : "Show More",
              style: TextStyle(
                  fontSize: 14,
                  color: widget.expandColor,
                  fontWeight: FontWeight.bold),
            ),
          ),
      ],
    );
  }
}

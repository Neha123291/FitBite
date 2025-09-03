import 'package:fitbite/Bloc/Utils/Constants.dart';
import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

class BioTrackerCard extends StatefulWidget {
  final Color color;
  final String title;
  final String subTitle;
  final VoidCallback onTap;

  final double progressValue;

  final IconData progressIndicatorIcon;

  const BioTrackerCard({
    super.key,
    required this.color,
    required this.title,
    required this.subTitle,
    required this.onTap,
    required this.progressValue,
    required this.progressIndicatorIcon,
  });

  @override
  State<BioTrackerCard> createState() => _BioTrackerCardState();
}

class _BioTrackerCardState extends State<BioTrackerCard>
    with SingleTickerProviderStateMixin {
  AnimationController? _controller;

  Animation<double>? _animation;

  @override
  void initState() {
    // TODO: implement initState
    super.initState();
    _controller = AnimationController(
        duration: const Duration(seconds: 1),
        vsync: this,
        upperBound: widget.progressValue,
        lowerBound: 0.0);
    _animation = CurvedAnimation(parent: _controller!, curve: Curves.easeInOut);
    _controller?.forward();

  }

  @override
  void dispose() {
    _controller?.dispose();
    super.dispose();

  }

  @override
  Widget build(BuildContext context) {
    return Card(
      color: AppColors().secondaryColor,
      child: Padding(
        padding: const EdgeInsets.all(8.0),
        child: GestureDetector(
          onTap: widget.onTap,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                widget.title,
                style: GoogleFonts.rubik(
                    fontSize: 18,
                    color: AppColors().primaryTextColor,
                    fontWeight: FontWeight.bold),
              ),
              Text(
                widget.subTitle,
                style: GoogleFonts.rubik(
                    fontSize: 10,
                    color:
                    AppColors().primaryTextColor.withOpacity(0.3),
                    fontWeight: FontWeight.bold),
              ),
              Expanded(
                child: Align(
                  alignment: Alignment(0.5,0.0),
                  child: AnimatedBuilder(
                      animation: _animation!,
                      builder: (context, animation) {
                        return progressIndicatorWithIcon();
                      }),
                ),
              )
            ],
          ),
        ),
      ),
    );
  }

  // Widget healthIcon({required IconData icon}) {
  //   double size = 40;
  //   return Container(
  //     width: size,
  //     height: size,
  //     decoration: BoxDecoration(
  //         color: widget.color.withOpacity(0.2), shape: BoxShape.circle),
  //     child: Center(
  //       child: Icon(
  //         widget.icon,
  //         color: widget.color,
  //         size: size * 0.7,
  //       ),
  //     ),
  //   );
  // }

  Widget progressIndicatorWithIcon() {
    return SizedBox(
      width: 80,
      height: 80,
      child: Stack(
        fit: StackFit.expand,
        children: [
          CircularProgressIndicator(
            value: _animation?.value,
            strokeWidth: 10.0,
            backgroundColor: widget.color.withOpacity(0.2),
            color: widget.color,
            strokeCap: StrokeCap.round,
          ),
          Align(
            alignment: Alignment.center,
            child: Icon(
              widget.progressIndicatorIcon,
              color: widget.color,
            ),
          )
        ],
      ),
    );
  }
}

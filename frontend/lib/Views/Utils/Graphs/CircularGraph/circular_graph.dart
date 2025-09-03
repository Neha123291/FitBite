import 'dart:math';

import 'package:flutter/material.dart';

class CircularGraph extends StatefulWidget {
  final double distance;
  const CircularGraph({super.key, required this.distance});

  @override
  State<CircularGraph> createState() => _CircularGraphState();
}

class _CircularGraphState extends State<CircularGraph>
    with SingleTickerProviderStateMixin {
  late AnimationController _controller;
  late Animation<double> _animation;
  String normalisationFactor = "100 M";

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: const Duration(seconds: 2), // Faster animation for better UX
    );
    _updateAnimation(); // Initialize animation
  }

  @override
  void didUpdateWidget(CircularGraph oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.distance != oldWidget.distance) {
      _updateAnimation(); // Update animation when distance changes
    }
  }

  void _updateAnimation() {
    double numCircles = normaliseDistance();
    _animation = Tween<double>(begin: 0, end: numCircles * 2 * pi).animate(
      CurvedAnimation(
        parent: _controller,
        curve: Curves.easeInOut,
      ),
    );
    _controller.reset();
    _controller.forward();
  }

  // Normalizes distance to set circle count
  double normaliseDistance() {
    double factor;
    if (widget.distance <= 100) {
      factor = 1;
    } else if (widget.distance <= 500) {
      factor = 2;
    } else if (widget.distance <= 1000) {
      factor = 3;
    } else {
      factor = 4;
    }
    normalisationFactor = "${(factor * 100).toStringAsFixed(0)} M";
    return widget.distance / (factor * 100);
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Padding(
          padding: const EdgeInsets.all(16.0),
          child: SizedBox(
            width: 200,
            height: 200,
            // Rebuilds graph during animation
            child: AnimatedBuilder(
              animation: _controller,
              builder: (_, __) {
                return CustomPaint(
                  size: const Size(200, 200),
                  painter: CircularProgressPainter(_animation.value),
                );
              },
            ),
          ),
        ),
        Text(
          "1 Circle = $normalisationFactor",
          style: const TextStyle(color: Colors.grey),
        ),
      ],
    );
  }
}

class CircularProgressPainter extends CustomPainter {
  final double animatedSweepAngle;

  CircularProgressPainter(this.animatedSweepAngle);

  @override
  void paint(Canvas canvas, Size size) {
    final center = size.center(Offset.zero);
    final radius = size.width / 2;

    // Background Circle
    final backgroundPaint = Paint()
      ..color = Colors.black
      ..style = PaintingStyle.stroke
      ..strokeWidth = 30; // Thick background ring

    // Progress Arc Paint
    final progressPaint = Paint()
      ..color = Colors.redAccent
      ..style = PaintingStyle.stroke
      ..strokeWidth = 30
      ..strokeCap = StrokeCap.round;

    // Draw background circle
    canvas.drawCircle(center, radius, backgroundPaint);

    // Draw progress arc
    canvas.drawArc(
      Rect.fromCircle(center: center, radius: radius),
      -pi / 2,
      animatedSweepAngle,
      false,
      progressPaint,
    );

    // End Cap Circle with Shadow
    if (animatedSweepAngle > 0) {
      final endX = center.dx + radius * cos(-pi / 2 + animatedSweepAngle);
      final endY = center.dy + radius * sin(-pi / 2 + animatedSweepAngle);

      // Calculate shadow offset (only on the right side)
      final shadowOffsetX = 16 * cos(-pi / 2 + animatedSweepAngle + pi / 2);
      final shadowOffsetY = 16 * sin(-pi / 2 + animatedSweepAngle + pi / 2);

      // Shadow for depth effect (only on the right)
      final shadowPaint = Paint()
        ..color = Colors.black.withOpacity(0.5)
        ..maskFilter = const MaskFilter.blur(BlurStyle.normal, 8);

      canvas.drawCircle(
          Offset(endX + shadowOffsetX, endY + shadowOffsetY), 16, shadowPaint);

      // End Cap Circle
      final endCapPaint = Paint()
        ..color = Colors.redAccent
        ..style = PaintingStyle.fill;

      canvas.drawCircle(Offset(endX, endY), 15, endCapPaint);
    }
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => true;
}

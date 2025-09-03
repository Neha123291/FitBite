import 'package:fitbite/Bloc/Exceptions/step_tracking_errors.dart';

class StepTrackingFormParams {
  String tag;
  Duration timer;

  int height = -1;
  int weight = -1;

  Duration _minTimeRequired = Duration(minutes: 2);

  final Duration _maxTime = Duration(minutes: 15);

  Duration get maxTime => _maxTime;

  StepTrackingFormParams({
    required this.tag,
    required this.timer,
  });

  Duration get minTimeRequired => _minTimeRequired;

  set minTimeRequired(Duration value) {
    _minTimeRequired = value;
  }

  void validateTags() {
    if (tag.isEmpty) {
      throw StepTrackingTagError();
    }
    if (timer == Duration.zero) {
      throw StepTrackingTimerError();
    }
    if (timer.inSeconds < minTimeRequired.inSeconds) {
      throw StepTrackingLessTimeError(minTimeRequired);
    }
    if (timer.inSeconds > maxTime.inSeconds) {
      throw StepTrackingTimeExceededError(maxTime);
    }
  }

  void validaHeightWeight() {
    if (height == -1 || weight == -1) {
      throw StepTrackingHeightWeightException();
    }
  }
}

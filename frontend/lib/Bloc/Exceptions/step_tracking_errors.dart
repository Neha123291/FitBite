class StepTrackingTimerError extends Error {
  final String message = "Timer cannot be set to zero or less. ";

  @override
  String toString() => message;
}


class StepTrackingHeightWeightException extends Error {
  final String message = "Height / Weight isn't specified.";

  @override
  String toString() => message;
}




class StepTrackingTagError extends Error {
  final String message = "Tag cannot be empty";

  @override
  String toString() => message;
}

class StepTrackingLessTimeError extends Error {
  final Duration minTime;
  StepTrackingLessTimeError(this.minTime);

  get message {
    return "Time cannot be less than ${minTime.inMinutes}";
  }

  @override
  String toString() => message;
}

class StepTrackingTimeExceededError extends Error {
  final Duration maxTime;
  StepTrackingTimeExceededError(this.maxTime);

  get message {
    return "Time cannot be greater than ${maxTime.inMinutes}";
  }

  @override
  String toString() => message;
}


import 'package:fitbite/Bloc/Environment/environment.dart';
import 'package:fitbite/Bloc/Utils/Constants.dart';
import 'package:flutter_logs/flutter_logs.dart';

String get logger {
  return Constants.TAG;
}

void logInfo({String? title, Object? message}) {
  var output = "Title : $title \n Log Message : ${message.toString()}";
  if (title == null) {
    output = message.toString();
  }

  if (!Environment.envVar.prod) {
    print(output);
  }
  FlutterLogs.logThis(tag: logger, logMessage: output);
}

void logError({
  required Object error,
  required StackTrace stackTrace,
  LogLevel? logLevel = LogLevel.ERROR,
  int? code
}) {
  FlutterLogs.logError("$logger - $logLevel ${':${code ?? ''}'}",
      error.toString(), stackTrace.toString());
}

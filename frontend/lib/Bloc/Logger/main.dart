import 'package:fitbite/Bloc/Logger/Loggers.dart';
import 'package:flutter_logs/flutter_logs.dart';
import 'package:package_info_plus/package_info_plus.dart';

enableLogs() async {
  await FlutterLogs.initLogs(
      logLevelsEnabled: [
        LogLevel.INFO,
        LogLevel.WARNING,
        LogLevel.ERROR,
        LogLevel.SEVERE
      ],
      timeStampFormat: TimeStampFormat.TIME_FORMAT_READABLE,
      directoryStructure: DirectoryStructure.FOR_DATE,
      logsRetentionPeriodInDays: 5,
      zipsRetentionPeriodInDays: 5,
      logTypesEnabled: ["device", "network", "errors"],
      logFileExtension: LogFileExtension.LOG,
      logsWriteDirectoryName: "OrbitLogs",
      logsExportDirectoryName: "Log",
      debugFileOperations: false,
      isDebuggable: false);
  PackageInfo.fromPlatform().then((package) {
    logInfo(
        message:
            "Using App Version ${package.appName} ${package.version}+${package.buildNumber}");
  });
}

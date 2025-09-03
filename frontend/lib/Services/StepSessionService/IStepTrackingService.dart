import 'package:fitbite/Bloc/Models/StepSessionRequest.dart';
import 'package:fitbite/Bloc/Models/StepSessionResponse.dart';
import 'package:fitbite/Bloc/Models/StepSessionSummary.dart';
import 'package:fitbite/Services/IService.dart';

import '../../Bloc/Models/DateRange.dart';

// Interface for step tracking operations
abstract class IStepTrackingService
    extends IService<StepSessionResponse, StepSessionRequest> {
  Future<List<StepSessionResponse>> getSessionsByDateRange(
      int userId, DateRangeDto dateRange);
  Future<StepSessionSummary> getSummaryByDate(int userId, String date);
}
import 'package:fitbite/Bloc/Models/MenuItemRequest.dart';
import 'package:fitbite/Bloc/Models/MenuItemResponse.dart';
import 'package:fitbite/Services/IService.dart';

abstract class IMenuItemService
    extends IService<MenuItemResponse, MenuItemRequest> {}

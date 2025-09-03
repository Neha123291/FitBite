import 'dart:convert';

import 'package:fitbite/Bloc/Models/MenuItemRequest.dart';
import 'package:fitbite/Bloc/Models/MenuItemResponse.dart';
import 'package:fitbite/Services/MenuItemsService/IMenuItemService.dart';

class MenuItemService extends IMenuItemService {
  @override
  Future<MenuItemResponse> create(MenuItemRequest object) {
    // TODO: implement create
    throw UnimplementedError();
  }

  @override
  Future<MenuItemResponse> delete(MenuItemRequest object) {
    // TODO: implement delete
    throw UnimplementedError();
  }

  @override
  Future<MenuItemResponse> deleteById(String id) {
    // TODO: implement deleteById
    throw UnimplementedError();
  }

  @override
  Future<MenuItemResponse> getById(String id) {
    String path = "api/item/$id";
    return api.get(Uri.parse("$endpoint$path")).then((res) {
      return MenuItemResponse.fromJson(json.decode(res.body));
    });
  }

  Future<List<MenuItemResponse>> getByLocationId(int locationId, String date) {
    String path = "api/item/getByLocationId/$locationId?date=$date"; // Include date in the URL
    return api.get(Uri.parse("$endpoint$path")).then((res) {
      if (res.statusCode == 200) {
        return (json.decode(res.body) as List)
            .map((value) => MenuItemResponse.fromJson(value))
            .toList();
      } else {
        throw Exception('Failed to load menu items: ${res.statusCode}');
      }
    });
  }

  Future<List<MenuItemResponse>> getByLocationAndPeriodId(
      MenuItemRequest menuItemRequest) {
    String path = "api/item/getByPeriod";
    return api.post(
      Uri.parse("$endpoint$path"),
      body: json.encode(menuItemRequest.toJson()),
      headers: {
        'Content-Type': 'application/json',
      },
    ).then((res) {
      return (json.decode(res.body) as List)
          .map((value) => MenuItemResponse.fromJson(value))
          .toList();
    });
  }

  @override
  Future<List<MenuItemResponse>> list() {
    String path = "api/item";
    return api.get(Uri.parse("$endpoint$path")).then((res) {
      return (json.decode(res.body) as List)
          .map((value) => MenuItemResponse.fromJson(value))
          .toList();
    });
  }

  @override
  Future<MenuItemResponse> update(MenuItemRequest object) {
    // TODO: implement update
    throw UnimplementedError();
  }
}

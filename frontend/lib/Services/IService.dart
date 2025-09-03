import 'dart:core';

import 'package:fitbite/Bloc/Environment/environment.dart';
import 'package:http/http.dart';

abstract class IService<T, E> {

  final Client api = Client();

  final String endpoint = Environment.envVar.endPoint;

  Future<T> create(E object);

  Future<List<T>> list();

  Future<T> getById(String id);

  Future<T> update(E object);

  Future<T> delete(E object);

  Future<T> deleteById(String id);

}

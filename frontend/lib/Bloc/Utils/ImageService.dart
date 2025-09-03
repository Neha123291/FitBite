


import 'package:fitbite/Bloc/Environment/environment.dart';

String diningHallEndpoint({required String locationURL}){
  if(locationURL.contains("assets/icon/howe_dining_hall_final.png")){
    return "https://upload.wikimedia.org/wikipedia/commons/thumb/7/77/Google_Images_2015_logo.svg/640px-Google_Images_2015_logo.svg.png";
  }
  return Environment.envVar.assetEndpoint + locationURL;
}

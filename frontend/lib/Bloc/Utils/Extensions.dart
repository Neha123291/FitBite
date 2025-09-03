import 'dart:math';

// Converts string to title case
extension StringExtension on String {
  toTitleCase() {
    return "${this[0].toUpperCase()}${substring(1).toLowerCase()}";
  }
}

// Maps list with index
extension ListExtension<E> on List<E> {
  Iterable<T> mapWithIndex<T>(T toElement(E e, int index)) {
    var counter = 0;
    return map((item) => toElement(item, counter++));
  }
}

// Formats DateTime to HH:MM
extension DateTimeException on DateTime{
  String toHHMM(){
    DateTime dateTime = DateTime.fromMillisecondsSinceEpoch(millisecondsSinceEpoch, isUtc: false);
    String hours = dateTime.hour.toString().padLeft(2, '0');
    String minutes = dateTime.minute.toString().padLeft(2, '0');
    return "$hours:$minutes";
  }
}

// Generates random double between min and max
extension RandomExtension on Random{
  double withMinMax({required double min, required double max}){
    return nextDouble() * (max - min) + min;
  }


}

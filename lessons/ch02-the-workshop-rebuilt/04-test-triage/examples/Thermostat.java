/** A heating target between 5 and 30 degrees. It starts at 20. */
final class Thermostat {
  private int target = 20;

  int target() {
    return target;
  }

  void setTarget(int degrees) {
    if (degrees < 5 || degrees > 30) {
      throw new IllegalArgumentException("target must be 5 to 30, was " + degrees);
    }
    target = degrees;
  }

  boolean heating(int roomDegrees) {
    return roomDegrees < target;
  }
}

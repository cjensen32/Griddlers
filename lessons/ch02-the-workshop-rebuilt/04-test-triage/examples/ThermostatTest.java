import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

// Same package as Thermostat, so nothing here needs "public".
class ThermostatTest {

  // Red if: setTarget forgets to store the new value.
  @Test
  void setTargetChangesTheTarget() {
    Thermostat thermostat = new Thermostat(); // arrange
    thermostat.setTarget(25); // act
    assertEquals(25, thermostat.target()); // assert: expected first, actual second
  }

  // Red if: the upper check drifts from "> 30" to "> 31".
  @Test
  void setTargetRejectsAboveThirty() {
    Thermostat thermostat = new Thermostat();
    assertThrows(IllegalArgumentException.class, () -> thermostat.setTarget(31));
  }

  // Red if: "<" becomes "<=" (the 20 row fails).
  // One behavior, several inputs: each row is a room temperature and the expected answer.
  @ParameterizedTest(name = "room {0} with target 20 -> heating {1}")
  @CsvSource({"19, true", "20, false", "21, false"})
  void heatsOnlyBelowTheTarget(int room, boolean expected) {
    Thermostat thermostat = new Thermostat();
    assertEquals(expected, thermostat.heating(room));
  }
}

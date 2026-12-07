package com.connorjensen.griddlers.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CellTest {

  @ParameterizedTest(name = "{0} glyph is {1}")
  @CsvSource({"EMPTY, .", "FILLED, #", "UNKNOWN, x"})
  void everyCellCarriesExpectedGlyph(Cell cell, String expected) {
    assertEquals(expected, cell.glyph());
  }
}

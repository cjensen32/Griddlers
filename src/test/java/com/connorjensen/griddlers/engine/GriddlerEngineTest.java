package com.connorjensen.griddlers.engine;

import static com.connorjensen.griddlers.engine.GriddlerEngine.Layout;
import static com.connorjensen.griddlers.engine.GriddlerEngine.alternatingCells;
import static com.connorjensen.griddlers.engine.GriddlerEngine.bottomAlign;
import static com.connorjensen.griddlers.engine.GriddlerEngine.clues;
import static com.connorjensen.griddlers.engine.GriddlerEngine.deriveClueList;
import static com.connorjensen.griddlers.engine.GriddlerEngine.drawBody;
import static com.connorjensen.griddlers.engine.GriddlerEngine.drawTopClues;
import static com.connorjensen.griddlers.engine.GriddlerEngine.measure;
import static com.connorjensen.griddlers.engine.GriddlerEngine.randomizeCells;
import static com.connorjensen.griddlers.engine.GriddlerEngine.render;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import com.connorjensen.griddlers.model.Cell;
import com.connorjensen.griddlers.model.Griddler;
import com.connorjensen.griddlers.model.Gutter;

class GriddlerEngineTest {

  private static Stream<Arguments> randomizeSeedCases() {
    return Stream.of(
        arguments(1L, List.of(List.of(Cell.FILLED, Cell.EMPTY), List.of(Cell.EMPTY, Cell.EMPTY))),
        arguments(
            999L, List.of(List.of(Cell.FILLED, Cell.FILLED), List.of(Cell.FILLED, Cell.EMPTY))));
  }

  private static Stream<Arguments> deriveCluesCases() {
    return Stream.of(
        arguments(List.of(), List.of()),
        arguments(List.of(Cell.EMPTY, Cell.FILLED, Cell.EMPTY), List.of(1)),
        arguments(List.of(Cell.FILLED, Cell.FILLED, Cell.EMPTY, Cell.FILLED), List.of(2, 1)),
        arguments(List.of(Cell.FILLED, Cell.EMPTY, Cell.FILLED, Cell.FILLED), List.of(1, 2)),
        arguments(List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY), List.of()),
        arguments(List.of(Cell.FILLED, Cell.FILLED, Cell.FILLED), List.of(3)),
        arguments(List.of(Cell.FILLED, Cell.UNKNOWN, Cell.FILLED), List.of(1, 1)),
        arguments(List.of(Cell.FILLED, Cell.EMPTY, Cell.FILLED), List.of(1, 1)));
  }

  private static Stream<Arguments> deriveMeasureWidth() {
    return Stream.of(
        arguments(
            "measure() keeps cellWidth minimum of 3 ",
            new Gutter(List.of(), List.of()),
            new Layout(0, 2, 3, 0)),
        arguments(
            "measure() widens cellWidth for multi-digit clues",
            new Gutter(List.of(), List.of(List.of(10))),
            new Layout(0, 2, 5, 1)),
        arguments(
            "measure() widens gutterWidth for multi-digit clues",
            new Gutter(List.of(List.of(10)), List.of()),
            new Layout(1, 3, 3, 0)),
        arguments(
            "measure() forces even cellWidth",
            new Gutter(List.of(), List.of(List.of(100))),
            new Layout(0, 2, 5, 1)),
        arguments(
            "xClueSize determined by longest rowClues list ",
            new Gutter(List.of(List.of(1), List.of(1, 1, 1, 1, 1, 1)), List.of()),
            new Layout(6, 2, 3, 0)),
        arguments(
            "yClueSize determined by longest columnClues list",
            new Gutter(List.of(), List.of(List.of(1), List.of(1, 1, 1, 1, 1, 1))),
            new Layout(0, 2, 3, 6)));
  }

  private static Stream<Arguments> paddingCases() {
    return Stream.of(
        arguments(
            "Returns exactly lane count entries", List.of("   ", "   ", " 1 "), List.of(1), 3, 3),
        arguments(
            "Returns all blank lanes for empty clues",
            List.of("   ", "   ", "   "),
            List.of(),
            3,
            3),
        arguments(
            "Fills every lane when clue count equals lane count",
            List.of(" 1 ", " 2 ", " 3 "),
            List.of(1, 2, 3),
            3,
            3),
        arguments(
            "Widens field for multi-digit clue",
            List.of("     ", " 10  ", "  5  "),
            List.of(10, 5),
            3,
            5));
  }

  private static Stream<Arguments> drawTopCluesCases() {
    return Stream.of(
        arguments(
            "Emits one line per lane",
            """
            |
            |
            |
            """,
            new Layout(0, 0, 0, 3),
            List.of()),
        arguments(
            "Aligns each column over its grid column",
            """
            | 1 | 2 |
            """,
            new Layout(0, 0, 3, 1),
            List.of(List.of(1), List.of(2))),
        arguments(
            "Renders column with no clues",
            """
            |   | 2 |
            """,
            new Layout(0, 0, 3, 1),
            List.of(List.of(), List.of(2))),
        arguments(
            "Aligns each column correctly with a left gutter indent",
            """
              |
            """,
            new Layout(2, 1, 1, 1),
            List.of()));
  }

  private static Stream<Arguments> drawBodyCases() {
    return Stream.of(
        arguments(
            "Emits border above every row and at bottom",
            """
            -+---+
             | # |
            -+---+
            """,
            new Layout(1, 1, 3, 0),
            List.of(List.of()),
            List.of(List.of(Cell.FILLED))),
        arguments(
            "Right aligns row clues in left gutter",
            """
            ----+---+
            1 1 | # |
            ----+---+
            """,
            new Layout(2, 2, 3, 0),
            List.of(List.of(1, 1)),
            List.of(List.of(Cell.FILLED))),
        arguments(
            "Renders correct with blank clues; renders non-square grid",
            """
            --+---+
            1 | # |
            --+---+
              | # |
            --+---+
            """,
            new Layout(1, 2, 3, 0),
            List.of(List.of(1), List.of()),
            List.of(List.of(Cell.FILLED), List.of(Cell.FILLED))));
  }

  @ParameterizedTest
  @CsvSource({"1", "3", "4"})
  void alternatingCellsStartFilledAndAlternate(int size) {
    List<List<Cell>> resultCells = alternatingCells(size, size);

    for (int i = 0; i < size; i++) {
      Cell rowVal = (i % 2 == 0) ? Cell.FILLED : Cell.EMPTY;
      assertEquals(rowVal, resultCells.getFirst().get(i));
      assertEquals(rowVal, resultCells.get(i).getFirst());
    }

    assertAll(
        () -> assertEquals(size, resultCells.size()),
        () -> assertEquals(Cell.FILLED, resultCells.getLast().getLast()),
        () -> assertEquals(size, resultCells.getFirst().size()));
  }

  @ParameterizedTest
  @MethodSource("randomizeSeedCases")
  void randomizeCellsIsDecidedByTheSeed(Long randSeedVal, List<List<Cell>> expectedCells) {
    Random random = new Random(randSeedVal);

    assertEquals(expectedCells, randomizeCells(2, random));
  }

  @ParameterizedTest
  @CsvSource({"1", "5"})
  void randomizeCellsReturnsSquareOfRequestedSize(int size) {
    Random random = new Random(1L);
    List<List<Cell>> randomCells = randomizeCells(size, random);
    assertEquals(randomCells.size(), size);
    for (List<Cell> row : randomCells) {
      assertEquals(size, row.size());
    }
  }

  @Test
  void zeroSizeCellsReturnEmptyLists() {
    List<List<Cell>> randomizeCellsOutput = randomizeCells(0, new Random(0));
    assertEquals(List.of(), randomizeCellsOutput);
  }

  @Test
  void cluesDerivesRowAndColumnClues() {
    List<List<Cell>> nonSquareCells =
        List.of(
            List.of(Cell.EMPTY, Cell.FILLED, Cell.UNKNOWN, Cell.FILLED),
            List.of(Cell.FILLED, Cell.UNKNOWN, Cell.FILLED, Cell.FILLED),
            List.of(Cell.FILLED, Cell.FILLED, Cell.FILLED, Cell.FILLED),
            List.of(Cell.EMPTY, Cell.FILLED, Cell.FILLED, Cell.FILLED),
            List.of(Cell.EMPTY, Cell.FILLED, Cell.FILLED, Cell.FILLED),
            List.of(Cell.FILLED, Cell.EMPTY, Cell.UNKNOWN, Cell.EMPTY));
    Griddler nonSquareGriddler = new Griddler(nonSquareCells);
    Gutter expectedGutters =
        new Gutter(
            List.of(List.of(1, 1), List.of(1, 2), List.of(4), List.of(3), List.of(3), List.of(1)),
            List.of(List.of(2, 1), List.of(1, 3), List.of(4), List.of(5)));

    assertEquals(expectedGutters, GriddlerEngine.clues(nonSquareGriddler));
  }

  @ParameterizedTest
  @MethodSource("deriveCluesCases")
  void deriveClueListCountsRunsOfFilledCells(List<Cell> cells, List<Integer> expected) {
    assertEquals(expected, deriveClueList(cells));
  }

  // Pt 2 - Rendering
  @ParameterizedTest(name = "{0}")
  @MethodSource("deriveMeasureWidth")
  void measureSizesTheLayoutFromTheClues(String name, Gutter gutter, Layout expected) {
    assertEquals(expected, measure(gutter));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("paddingCases")
  void bottomAlignPadsCluesToTheLastLane(
      String name, List<String> expected, List<Integer> clues, int laneCount, int clueWidth) {
    assertEquals(expected, bottomAlign(clues, laneCount, clueWidth));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("drawTopCluesCases")
  void drawTopCluesCentersCluesOverColumns(
      String name, String expected, Layout layout, List<List<Integer>> columnClues) {
    assertEquals(expected, drawTopClues(layout, columnClues));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("drawBodyCases")
  void drawBodyPadsRowsAndColumnsForClues(
      String name,
      String expected,
      Layout layout,
      List<List<Integer>> rowClues,
      List<List<Cell>> cells) {
    assertEquals(expected, drawBody(layout, rowClues, cells));
  }

  @Test
  void renderNonSquareGriddler() {
    String expected =
        """
        +---+---+---+
        | # | . | # |
        +---+---+---+
        | . | # | . |
        +---+---+---+
        """;
    List<List<Cell>> cells = alternatingCells(3, 2);
    Gutter gutter = new Gutter(blankGutter(3), blankGutter(2));

    assertEquals(expected, render(new Griddler(cells), gutter));
  }

  private static Stream<Arguments> drawExCases() {
    return Stream.of(
        arguments(
            "1 x 1: Filled Griddler matches Golden Output",
            """
              | 1 |
            --+---+
            1 | # |
            --+---+
            """,
            new Griddler(List.of(List.of(Cell.FILLED)))));
  }

  @Test
  void drawExtraCases() {
    String expected =
        """
          | 1 |
        --+---+
        1 | # |
        --+---+
        """;
    Griddler griddler = new Griddler(List.of(List.of(Cell.FILLED)));
    Gutter returnedGutters = clues(griddler);
    String returned = render(griddler, returnedGutters);

    assertEquals(expected, returned);
  }

  private static List<List<Integer>> blankGutter(int size) {
    List<List<Integer>> blankGutter = new ArrayList<>();
    for (int i = 0; i < size; i++) {
      blankGutter.add(List.of());
    }
    return blankGutter;
  }
}

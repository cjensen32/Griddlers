package com.connorjensen.griddlers.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GriddlerTest {
  // Distinct row values make swapped row and column indices detectable.
  private static final List<List<Cell>> SQUARE_CELLS =
      List.of(
          List.of(Cell.FILLED, Cell.FILLED, Cell.FILLED, Cell.FILLED),
          List.of(Cell.UNKNOWN, Cell.UNKNOWN, Cell.UNKNOWN, Cell.UNKNOWN),
          List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY),
          List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY));
  private static final List<List<Cell>> RECT_CELLS =
      List.of(
          List.of(Cell.FILLED, Cell.FILLED, Cell.FILLED, Cell.FILLED),
          List.of(Cell.UNKNOWN, Cell.UNKNOWN, Cell.UNKNOWN, Cell.UNKNOWN),
          List.of(Cell.FILLED, Cell.FILLED, Cell.FILLED, Cell.FILLED),
          List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY),
          List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY));

  private static final int GRID_WIDTH = 4;
  private Griddler grid;
  private Griddler rectGrid;

  @BeforeEach
  void setUp() {
    grid = new Griddler(SQUARE_CELLS);
    rectGrid = new Griddler(RECT_CELLS);
  }

  @Test
  void constructorPreservesCellValues() {
    assertEquals(SQUARE_CELLS, grid.getCells());
    assertEquals(RECT_CELLS, rectGrid.getCells());
  }

  @Test
  void constructorAcceptsOneByOneGrid() {
    List<List<Cell>> smallestGridPossible = List.of(List.of(Cell.EMPTY));
    Griddler smallestGriddler = new Griddler(smallestGridPossible);
    assertEquals(1, smallestGriddler.getWidth());
    assertEquals(Cell.EMPTY, smallestGriddler.getCell(0, 0));
    assertEquals(smallestGridPossible, smallestGriddler.getCells());
  }

  @Test
  void constructorRejectsNullRow() {
    List<List<Cell>> cellsWithNullRow =
        Arrays.asList(
            null,
            List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY),
            List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY));

    assertThrows(IllegalArgumentException.class, () -> new Griddler(cellsWithNullRow));
  }

  @Test
  void constructorRejectsRaggedRows() {
    List<List<Cell>> cellsWithRaggedRows =
        List.of(
            List.of(Cell.EMPTY, Cell.EMPTY),
            List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY),
            List.of(Cell.EMPTY, Cell.EMPTY));

    List<List<Cell>> cellsWithUnevenShape =
        List.of(
            List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY),
            List.of(Cell.EMPTY, Cell.EMPTY),
            List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY));

    assertThrows(IllegalArgumentException.class, () -> new Griddler(cellsWithRaggedRows));
    assertThrows(IllegalArgumentException.class, () -> new Griddler(cellsWithUnevenShape));
  }

  @Test
  void constructorRejectsNullCell() {
    List<List<Cell>> cellsWithNullCell =
        List.of(
            Arrays.asList(Cell.EMPTY, null, Cell.EMPTY),
            List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY),
            List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY));

    assertThrows(IllegalArgumentException.class, () -> new Griddler(cellsWithNullCell));
  }

  @Test
  void constructorRejectsNoRows() {
    List<List<Cell>> cellsWithEmptyShape = List.of();

    assertThrows(IllegalArgumentException.class, () -> new Griddler(cellsWithEmptyShape));
  }

  @Test
  void constructorRejectsEmptyRow() {
    List<List<Cell>> cellsWithEmptyRow =
        List.of(List.of(Cell.EMPTY, Cell.FILLED), List.of(), List.of(Cell.FILLED, Cell.UNKNOWN));
    assertThrows(IllegalArgumentException.class, () -> new Griddler(cellsWithEmptyRow));
  }

  @Test
  void getWidthReturnsColumnCount() {
    assertEquals(GRID_WIDTH, grid.getWidth());
  }

  @Test
  void getCellReturnsValueAtRequestedCoordinates() {
    assertEquals(Cell.FILLED, grid.getCell(0, 0));
    assertEquals(Cell.EMPTY, grid.getCell(3, 0));
  }

  @ParameterizedTest(name = "getCell rejects row={0}, column={1}")
  @CsvSource({
    "0, -1", "-1, 0",
    "0, 4", "4, 0"
  })
  void getCellRejectsInvalidCoordinates(int row, int column) {
    assertThrows(IndexOutOfBoundsException.class, () -> grid.getCell(row, column));
  }

  @Test
  void setCellChangesOnlyRequestedCell() {
    List<List<Cell>> expectedCells =
        List.of(
            List.of(Cell.FILLED, Cell.FILLED, Cell.FILLED, Cell.FILLED),
            List.of(Cell.UNKNOWN, Cell.UNKNOWN, Cell.UNKNOWN, Cell.UNKNOWN),
            List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.UNKNOWN),
            List.of(Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY));

    grid.setCell(2, 3, Cell.UNKNOWN);

    assertEquals(expectedCells, grid.getCells());
  }

  @ParameterizedTest(name = "setCell rejects row={0}, column={1}")
  @CsvSource({
    "0, -1", "-1, 0",
    "0, 4", "4, 0"
  })
  void setCellRejectsInvalidCoordinates(int row, int column) {
    assertThrows(IndexOutOfBoundsException.class, () -> grid.setCell(row, column, Cell.UNKNOWN));
  }

  @Test
  void setCellRejectsNullCell() {
    assertThrows(IllegalArgumentException.class, () -> grid.setCell(0, 0, null));
  }

  @Test
  void modifyingReturnedCellsDoesNotChangeGrid() {
    List<List<Cell>> snapshot = grid.getCells();
    snapshot.get(0).set(0, Cell.UNKNOWN);

    assertEquals(Cell.FILLED, grid.getCell(0, 0));
  }
}

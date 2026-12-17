package com.connorjensen.griddlers.tools;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class GriddlerCommandTest {
  private record Result(int status, String out, String err) {}

  private static Result runWith(String[] args) {
    ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
    ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

    int status =
        GriddlerCommand.run(
            args,
            new PrintStream(outBytes, true, StandardCharsets.UTF_8),
            new PrintStream(errBytes, true, StandardCharsets.UTF_8));

    return new Result(
        status,
        outBytes.toString(StandardCharsets.UTF_8),
        errBytes.toString(StandardCharsets.UTF_8));
  }

  // Red if: GriddlerCommand.run() returns 1 on success
  @Test
  void noFlagsPrints4x4GridWithNoErrorOutputAndReturns0() {
    Result results = runWith(new String[] {});

    String expectedOutString =
        """
            | 1 | 1 | 1 | 1 |
            | 1 | 1 | 1 | 1 |
        ----+---+---+---+---+
        1 1 | # | . | # | . |
        ----+---+---+---+---+
        1 1 | . | # | . | # |
        ----+---+---+---+---+
        1 1 | # | . | # | . |
        ----+---+---+---+---+
        1 1 | . | # | . | # |
        ----+---+---+---+---+
        """;

    assertAll(
        () -> assertEquals(expectedOutString, results.out()),
        () -> assertEquals("", results.err()),
        () -> assertEquals(0, results.status()));
  }

  // Red if: Seed was not used to correctly seed the randomization on the grid
  @Test
  void basicFlagsPrints5x5GridWithCorrectErrorOutputAndReturns0() {
    String[] input = {"--seed", "42", "-s", "5"};
    Result first = runWith(input);
    Result second = runWith(input);

    assertAll(
        () -> assertEquals(0, first.status(), second.status()),
        () -> assertEquals(first.out(), second.out()),
        () -> assertEquals("seed: 42\n", first.err(), second.err()));
  }
}

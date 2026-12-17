package com.connorjensen.griddlers.tools;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class GriddlerCommandTest {

  // Red if: GriddlerCommand.run() returns 1 on success
  @Test
  void noFlagsPrints4x4GridWithNoErrorOutputAndReturns0() {
    ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
    ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

    int exitCode =
        GriddlerCommand.run(
            new String[] {},
            new PrintStream(outBytes, true, StandardCharsets.UTF_8),
            new PrintStream(errBytes, true, StandardCharsets.UTF_8));

    String outString = outBytes.toString(StandardCharsets.UTF_8);
    String errString = errBytes.toString(StandardCharsets.UTF_8);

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
        () -> assertEquals(expectedOutString, outString),
        () -> assertEquals("", errString),
        () -> assertEquals(0, exitCode));
  }
}

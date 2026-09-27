package com.connorjensen.griddlers.tools;

import static com.connorjensen.griddlers.tools.CLIParser.ParsedArgs;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

public class CLIParserTest {

  @Nested
  @DisplayName("ParsedArgs record tests")
  class ParsedArgsTests {
    @ParameterizedTest
    @DisplayName("Constructor preserves values")
    @CsvSource({"testFile.txt, 20, true", "example.txt, 5, false", "test.txt, 100, true"})
    void constructorPreservesValues(
        String fileName, int size, boolean randomize, @TempDir Path dir) {
      Optional<Path> outDir = Optional.of(dir.resolve(fileName));
      ParsedArgs parsedArgs = new ParsedArgs(outDir, size, randomize);

      assertAll(
          () -> assertEquals(outDir, parsedArgs.outPath()),
          () -> assertEquals(size, parsedArgs.size()),
          () -> assertEquals(randomize, parsedArgs.randomize()));
    }
  }

  @Nested
  @DisplayName("parse() method/function tests")
  class ParseTests {
    @TempDir private static Path DIR;

    private static Stream<Arguments> deriveParseErrorFlags() {
      return Stream.of(
          /* testName, Args, expected */
          arguments(
              "--out file name cannot start with '-'",
              new String[] {"--out", "-s", "20"},
              "file name cannot start with '-'"),
          arguments("output requires a value", new String[] {"--out"}, "--out must have a value"),
          arguments(
              "output requires a '.txt' file",
              new String[] {"--out", "error.pdf"},
              "file must end with file extension '.txt'"),
          arguments("size flag requires a value", new String[] {"-s"}, "-s requires an integer"),
          arguments(
              "size flag has a maximum",
              new String[] {"-s", "500"},
              "size has to be between 1 and 50"),
          arguments(
              "size flag cannot be negative",
              new String[] {"-s", "-100"},
              "-s cannot start with a '-'"),
          arguments(
              "size flag doesn't accept strings",
              new String[] {"-s", "5s"},
              "'5s' is not an integer"),
          arguments(
              "random doesn't accept values starting with '-'",
              new String[] {"--random", "-false"},
              "--random - value has to be true, false, or blank"),
          arguments(
              "unexpected args fail",
              new String[] {"--unexpected"},
              "Unknown argument at index: 0"));
    }

    @ParameterizedTest(name = "{0} ==> throws {1}")
    @MethodSource("deriveParseErrorFlags")
    /* @CsvSource({
      "-R -s 20 --out test.txt, Unknown argument at index: 0",
      "-r -S 20 --out test.txt, Unknown argument at index: 1",
      "-r -s 20 --outDir test.txt, Unknown argument at index: 3",
      "-r -s 20 --out test.txt --fake, Unknown argument at index: 5"
    })
     */
    void flagsThrowOnInvalidValues(String name, String[] args, String errorText) {
      IllegalArgumentException exception =
          assertThrows(IllegalArgumentException.class, () -> CLIParser.parse(args));

      assertEquals(errorText, exception.getMessage());
    }

    private static Stream<Arguments> deriveParseFlags() {
      return Stream.of(
          /* testName, Args, expected */
          arguments("no flags works", new String[] {}, new ParsedArgs(Optional.empty(), 4, false)),
          arguments(
              "'--size' flag works",
              new String[] {"--size", "30"},
              new ParsedArgs(Optional.empty(), 30, false)),
          arguments(
              "'--out' flag works ('testOut.txt')",
              new String[] {"--out", "testOut.txt"},
              new ParsedArgs(Optional.of(Path.of("testOut.txt")), 4, false)),
          arguments(
              "'--random' flag works",
              new String[] {"--random"},
              new ParsedArgs(Optional.empty(), 4, true)),
          arguments(
              "'--random' flag works (with 'false')",
              new String[] {"--random", "false"},
              new ParsedArgs(Optional.empty(), 4, false)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("deriveParseFlags")
    void argumentsWorkCorrectly(String name, String[] args, ParsedArgs expected) {
      assertEquals(expected, CLIParser.parse(args));
    }
  }
}

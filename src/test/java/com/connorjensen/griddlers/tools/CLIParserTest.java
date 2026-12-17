package com.connorjensen.griddlers.tools;

import static com.connorjensen.griddlers.tools.CLIParser.ParsedArgs;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.nio.file.Path;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CLIParserTest {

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
            "size flag has a minimum", new String[] {"-s", "0"}, "size has to be between 1 and 50"),
        arguments(
            "size flag cannot be negative",
            new String[] {"-s", "-100"},
            "-s cannot start with a '-'"),
        arguments(
            "size flag doesn't accept strings",
            new String[] {"-s", "5s"},
            "'5s' is not an integer"),
        arguments(
            "random flag errors on non-boolean string entry",
            new String[] {"--random", "maybe"},
            "--random - value has to be true, false, or blank"),
        arguments(
            "random flag throws default error on boolean string starting with `-`",
            new String[] {"--random", "-false"},
            "Unknown argument at index: 1"),
        arguments(
            "--seed flag requires a long value", new String[] {"--seed"}, "--seed requires a long"),
        arguments(
            "--seed flag fails on invalid value",
            new String[] {"--seed", "abc"},
            "'abc' is not a valid seed"),
        arguments(
            "unexpected args fail", new String[] {"--unexpected"}, "Unknown argument at index: 0"),
        arguments(
            "`--random false --seed <n>` flags fail as an illegal argument combo",
            new String[] {"--random", "false", "--seed", "42"},
            "--seed needs a random board; remove -r false"));
  }

  @ParameterizedTest(name = "{0} ==> throws {1}")
  @MethodSource("deriveParseErrorFlags")
  void parseRejectsInvalidArgumentsWithAMessage(String name, String[] args, String errorText) {
    IllegalArgumentException exception =
        assertThrows(IllegalArgumentException.class, () -> CLIParser.parse(args));

    assertEquals(errorText, exception.getMessage());
  }

  private static Stream<Arguments> deriveParseFlags() {
    return Stream.of(
        /* testName, Args, expected */
        arguments(
            "no flags works",
            new String[] {},
            new ParsedArgs(Optional.empty(), 4, false, OptionalLong.empty())),
        arguments(
            "'--size' flag works",
            new String[] {"--size", "30"},
            new ParsedArgs(Optional.empty(), 30, false, OptionalLong.empty())),
        arguments(
            "'--out' flag works ('testOut.txt')",
            new String[] {"--out", "testOut.txt"},
            new ParsedArgs(Optional.of(Path.of("testOut.txt")), 4, false, OptionalLong.empty())),
        arguments(
            "'--random' flag works",
            new String[] {"--random"},
            new ParsedArgs(Optional.empty(), 4, true, OptionalLong.empty())),
        arguments(
            "'--random false' works",
            new String[] {"--random", "false"},
            new ParsedArgs(Optional.empty(), 4, false, OptionalLong.empty())),
        arguments(
            "'--random true' works",
            new String[] {"--random", "true"},
            new ParsedArgs(Optional.empty(), 4, true, OptionalLong.empty())),
        arguments(
            "'--seed' flag doesn't set randomize if it is set",
            new String[] {"--random", "true", "--seed", "42"},
            new ParsedArgs(Optional.empty(), 4, true, OptionalLong.of(42))),
        arguments(
            "'--seed' flag accepts a positive value",
            new String[] {"--seed", "99859"},
            new ParsedArgs(Optional.empty(), 4, true, OptionalLong.of(99859))),
        arguments(
            "'--seed' flag accepts a negative value",
            new String[] {"--seed", "-999"},
            new ParsedArgs(Optional.empty(), 4, true, OptionalLong.of(-999))),
        arguments(
            "'--random' flag works (with 'false')",
            new String[] {"--random", "false"},
            new ParsedArgs(Optional.empty(), 4, false, OptionalLong.empty())));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("deriveParseFlags")
  void parseReadsValidArguments(String name, String[] args, ParsedArgs expected) {
    assertEquals(expected, CLIParser.parse(args));
  }
}

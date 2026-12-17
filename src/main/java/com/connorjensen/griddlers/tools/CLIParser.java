package com.connorjensen.griddlers.tools;

import java.nio.file.Path;
import java.util.Optional;
import java.util.OptionalLong;

public class CLIParser {
  public static final int DEFAULT_SIZE = 4;

  private CLIParser() {}

  public record ParsedArgs(
      Optional<Path> outPath, int size, boolean randomize, OptionalLong seed) {}

  public static ParsedArgs parse(String[] args) {
    Optional<Path> outPath = Optional.empty();
    int size = DEFAULT_SIZE;
    OptionalLong seed = OptionalLong.empty();
    Optional<Boolean> randomize = Optional.empty();

    for (int i = 0; i < args.length; i++) {
      switch (args[i]) {
        case "--out", "-o" -> {
          if (i + 1 >= args.length) {
            throw new IllegalArgumentException(args[i] + " must have a value");
          } else if (args[i + 1].startsWith("-")) {
            throw new IllegalArgumentException("file name cannot start with '-'");
          } else if (!args[i + 1].endsWith(".txt")) {
            throw new IllegalArgumentException("file must end with file extension '.txt'");
          }

          outPath = Optional.of(Path.of(args[++i]));
        }
        case "--size", "-s" -> {
          if (i + 1 >= args.length) {
            throw new IllegalArgumentException(args[i] + " requires an integer");
          } else if (args[i + 1].startsWith("-")) {
            throw new IllegalArgumentException(args[i] + " cannot start with a '-'");
          }
          try {
            size = Integer.parseInt(args[++i]);
          } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + args[i] + "' is not an integer");
          }
          if (size < 1 || size > 50) {
            throw new IllegalArgumentException("size has to be between 1 and 50");
          }
        }
        case "--random", "-r" -> {
          randomize = Optional.of(true);
          if (i < args.length - 1) {
            if (args[i + 1].equalsIgnoreCase("true") || args[i + 1].equalsIgnoreCase("false")) {
              randomize = Optional.of(Boolean.parseBoolean(args[++i]));
            } else if (!args[i + 1].startsWith("-")) {
              throw new IllegalArgumentException(
                  args[i] + " - value has to be true, false, or blank");
            }
          }
        }
        case "--seed" -> {
          if (randomize.isEmpty()) {
            randomize = Optional.of(true);
          }
          if (i + 1 >= args.length) {
            throw new IllegalArgumentException(args[i] + " requires a long");
          }
          try {
            seed = OptionalLong.of(Long.parseLong(args[++i]));
          } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + args[i] + "' is not a valid seed");
          }
        }
        default -> throw new IllegalArgumentException("Unknown argument at index: " + i);
      }
    }
    if (seed.isPresent() && !randomize.get()) {
      throw new IllegalArgumentException("--seed needs a random board; remove -r false");
    }
    boolean random = randomize.orElse(false);
    return new ParsedArgs(outPath, size, random, seed);
  }
}

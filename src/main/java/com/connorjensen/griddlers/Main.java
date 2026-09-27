package com.connorjensen.griddlers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import com.connorjensen.griddlers.engine.GriddlerEngine;
import com.connorjensen.griddlers.model.Cell;
import com.connorjensen.griddlers.model.Griddler;
import com.connorjensen.griddlers.tools.CLIParser;
import com.connorjensen.griddlers.tools.CLIParser.ParsedArgs;

public final class Main {
  private Main() {}

  public static void main(String[] args) throws IOException {
    ParsedArgs parsed;
    List<List<Cell>> cells;

    try {
      parsed = CLIParser.parse(args);
    } catch (IllegalArgumentException e) {
      System.err.println("error: " + e.getMessage());
      return;
    }

    if (parsed.randomize()) {
      cells = GriddlerEngine.randomizeCells(parsed.size(), new Random());
    } else {
      cells = GriddlerEngine.alternatingCells(parsed.size(), parsed.size());
    }

    Griddler griddler = new Griddler(cells);
    String griddlerString = GriddlerEngine.render(griddler, GriddlerEngine.clues(griddler));

    Path target = parsed.outPath().isPresent() ? parsed.outPath().get() : freshPath();
    Files.writeString(target, griddlerString, StandardCharsets.UTF_8);

    System.out.print(griddlerString);
  }

  private static Path freshPath() throws IOException {
    Path newPath = Files.createTempDirectory("Griddlers_");
    newPath = Path.of(String.valueOf(newPath), "Griddler.txt");
    return newPath;
  }
}

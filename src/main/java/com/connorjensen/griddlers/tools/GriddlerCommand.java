package com.connorjensen.griddlers.tools;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import com.connorjensen.griddlers.engine.GriddlerEngine;
import com.connorjensen.griddlers.model.Cell;
import com.connorjensen.griddlers.model.Griddler;

public final class GriddlerCommand {
  private GriddlerCommand() {}

  public static int run(String[] args, PrintStream out, PrintStream err) throws IOException {
    CLIParser.ParsedArgs parsed;
    List<List<Cell>> cells;

    try {
      parsed = CLIParser.parse(args);
    } catch (IllegalArgumentException e) {
      err.println("error: " + e.getMessage());
      return 2;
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

    out.print(griddlerString);
    return 0;
  }

  static Path freshPath() throws IOException {
    Path newPath = Files.createTempDirectory("Griddlers_");
    newPath = Path.of(String.valueOf(newPath), "Griddler.txt");
    return newPath;
  }
}

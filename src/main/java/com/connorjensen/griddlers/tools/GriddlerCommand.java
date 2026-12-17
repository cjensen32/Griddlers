package com.connorjensen.griddlers.tools;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import com.connorjensen.griddlers.engine.GriddlerEngine;
import com.connorjensen.griddlers.model.Cell;
import com.connorjensen.griddlers.model.Griddler;

public final class GriddlerCommand {
  private GriddlerCommand() {}

  public static int run(String[] args, PrintStream out, PrintStream err) {
    CLIParser.ParsedArgs parsed;
    List<List<Cell>> cells;
    long seed;

    try {
      parsed = CLIParser.parse(args);
    } catch (IllegalArgumentException e) {
      err.println("error: " + e.getMessage());
      return 2;
    }

    if (parsed.seed().isPresent()) {
      seed = parsed.seed().getAsLong();
    } else {
      seed = new Random().nextLong();
    }
    if (parsed.randomize()) {
      err.println("seed: " + seed);
      cells = GriddlerEngine.randomizeCells(parsed.size(), new Random(seed));
    } else {
      cells = GriddlerEngine.alternatingCells(parsed.size(), parsed.size());
    }

    Griddler griddler = new Griddler(cells);
    String griddlerString = GriddlerEngine.render(griddler, GriddlerEngine.clues(griddler));
    out.print(griddlerString);

    if (parsed.outPath().isPresent()) {
      Path target = parsed.outPath().get().toAbsolutePath();
      try {
        Files.writeString(target, griddlerString, StandardCharsets.UTF_8);
        err.println("Saved to: " + target.toAbsolutePath());

      } catch (NoSuchFileException n) {
        err.println("error: Directory doesn't exist: " + target.getParent());
        return 1;
      } catch (AccessDeniedException a) {
        err.println("error: Access denied to " + target.toAbsolutePath());
        return 1;
      } catch (FileSystemException f) {
        err.println("error: " + target.toAbsolutePath() + " " + f.getReason());
        return 1;
      } catch (IOException e) {
        err.println(e.getMessage());
        return 1;
      }
    }
    return 0;
  }
}

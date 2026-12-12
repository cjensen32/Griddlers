package com.connorjensen.griddlers;

import java.io.IOException;

import com.connorjensen.griddlers.tools.GriddlerCommand;

public final class Main {
  private Main() {}

  public static void main(String[] args) throws IOException {
    System.exit(GriddlerCommand.run(args, System.out, System.err));
  }
}

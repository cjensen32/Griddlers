package com.connorjensen.griddlers;

import com.connorjensen.griddlers.tools.GriddlerCommand;

public final class Main {
  private Main() {}

  public static void main(String[] args) {
    System.exit(GriddlerCommand.run(args, System.out, System.err));
  }
}

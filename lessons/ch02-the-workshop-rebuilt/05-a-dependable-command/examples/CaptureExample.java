import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

// Run it from this folder with: java CaptureExample.java
class CaptureExample {

  // Like GriddlerCommand.run: it prints to whatever PrintStream it is handed.
  static void greet(PrintStream out) {
    out.println("hello");
    out.println("world");
  }

  public static void main(String[] args) {
    // 1. A bucket of bytes in memory, instead of the terminal.
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();

    // 2. A PrintStream that writes into the bucket. Pass it wherever a PrintStream is wanted.
    PrintStream captured = new PrintStream(bytes, true, StandardCharsets.UTF_8);

    // 3. Call the code. Nothing appears on screen: it all went into the bucket.
    greet(captured);

    // 4. Read the bucket back as text.
    String text = bytes.toString(StandardCharsets.UTF_8);

    // 5. Compare with what we expected. A text block ends each line with \n,
    //    and so does println on macOS and Linux.
    String expected =
        """
        hello
        world
        """;

    System.out.println("captured " + text.length() + " characters");
    System.out.println("matches: " + expected.equals(text));
  }
}

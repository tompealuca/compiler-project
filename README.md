# Terminal Buffer

This project implements a terminal text buffer in Java, providing core functionality for terminal emulators to store and manipulate displayed text.

## Features

- Configurable screen dimensions (width, height) and scrollback buffer size
- Character cells with:
  - Character (or empty)
  - Foreground color (16 standard terminal colors or default)
  - Background color (16 standard terminal colors or default)
  - Style flags (bold, italic, underline)
- Cursor position tracking and movement within screen bounds
- Text operations:
  - Write text (overwrites existing content, moves cursor)
  - Insert text (shifts content, may wrap lines, moves cursor)
  - Fill line with character from cursor position
- Buffer management:
  - Insert empty line at screen bottom
  - Clear screen (preserves scrollback)
  - Clear all (screen and scrollback)
- Content access:
  - Get character or cell at position (supports screen and scrollback)
  - Get line as string
  - Get entire screen content
  - Get entire buffer content (screen + scrollback)

## Build

This project uses Maven for build management.

Compile:
```bash
mvn clean compile
```

Run tests:
```bash
mvn test
```

## Usage Example

If Maven not installed:

### Compile
javac -d target/classes src/main/java/com/terminal/buffer/*.java

### Run demo
java -cp target/classes com.terminal.buffer.App

### Compile tests
javac -cp "target/classes;junit-platform-console-standalone-1.10.0.jar" -d target/test-classes src/test/java/com/terminal/buffer/*.java

### Run tests
java -cp "target/classes;target/test-classes;junit-platform-console-standalone-1.10.0.jar" org.junit.platform.console.ConsoleLauncher --scan-classpath    


```java
// Create buffer: 80x24 screen, 1000 lines scrollback
TerminalBuffer buffer = new TerminalBuffer(80, 24, 1000);

// Set attributes
buffer.setCurrentForeground(Color.RED);
buffer.setCurrentBackground(Color.BLACK);
buffer.setCurrentStyles(EnumSet.of(Style.BOLD));

// Write text
buffer.writeText("Hello World!\n");
buffer.writeText("This is a test.");

// Move cursor and insert
buffer.setCursorPosition(1, 5);
buffer.insertText("inserted ");

// Get content
String screenContent = buffer.getScreenContent();
char charAt = buffer.getCharacterAt(0, 0);
Cell cellAt = buffer.getCellAt(0, 0);
```

## Design Decisions

### Data Structures
- **Lines storage**: `List<List<Cell>>` where each inner list represents a line of cells
- **Screen vs Scrollback**: Screen is the last N lines, scrollback is everything before
- **Cell**: Contains character, colors, and style set
- **Cursor**: Position relative to screen (0-based row/col within screen bounds)

### Key Behaviors
- **Cursor movement**: Constrained to screen bounds (0 to width-1, 0 to height-1)
- **Text writing**: Overwrites cells, handles newlines and automatic wrapping at screen width
- **Text insertion**: Shifts existing content right, wraps if necessary
- **Scrolling**: When cursor moves beyond screen bottom, new empty line added, oldest line removed if exceeding max buffer size
- **Content access**: Row 0+ = screen rows, Row -1 = closest scrollback line, etc.

### Trade-offs

**Pros:**
- Simple and efficient for typical terminal usage
- Type-safe enums for colors and styles
- Comprehensive test coverage
- Memory efficient for reasonable scrollback sizes

**Cons:**
- No wide character support (CJK, emoji occupy 2 cells)
- No resize functionality
- Linear search for content access (could be optimized with indexing)
- Memory usage grows linearly with scrollback size

## Improvements for Future Versions

### Wide Characters
Implement support for characters that occupy 2 cells (e.g., CJK ideographs, emoji):
- Track cell width in Cell class
- Adjust cursor movement and text insertion to skip occupied cells
- Handle partial overwriting of wide characters

### Resize
Add method to change screen dimensions:
- **Truncation strategy**: Simply truncate content that doesn't fit
- **Reflow strategy**: Re-wrap text content to new width
- **Scrollback preservation**: Keep all scrollback, adjust screen portion

### Performance Optimizations
- Use circular buffer for lines to avoid ArrayList shifting
- Cache frequently accessed content
- Lazy initialization of cell attributes

### Additional Features
- More style attributes (strikethrough, blink, etc.)
- 256-color and true color support
- Unicode combining character handling
- Bidirectional text support

## Project Structure

```
src/
├── main/java/com/terminal/buffer/
│   ├── Color.java          # 16 standard terminal colors
│   ├── Style.java          # Text style flags
│   ├── Cell.java           # Character cell with attributes
│   ├── Position.java       # Row/column position
│   └── TerminalBuffer.java # Main buffer implementation
└── test/java/com/terminal/buffer/
    └── TerminalBufferTest.java # Comprehensive unit tests
pom.xml                        # Maven build configuration
README.md                       # This file
```

## Testing

The project includes comprehensive unit tests covering:
- Initialization and configuration
- Cursor movement and bounds checking
- Attribute setting
- Text writing with wrapping and newlines
- Text insertion
- Buffer operations (clear, scroll)
- Content access for screen and scrollback
- Edge cases and boundary conditions

All tests use JUnit Jupiter framework.
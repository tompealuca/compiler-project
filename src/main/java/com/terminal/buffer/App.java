package com.terminal.buffer;

import java.util.EnumSet;

/**
 * Simple demonstration of the TerminalBuffer functionality.
 */
public class App {
    public static void main(String[] args) {
        // Create a buffer: 10x5 screen, 3 lines scrollback
        TerminalBuffer buffer = new TerminalBuffer(10, 5, 3);

        // Set some attributes
        buffer.setCurrentForeground(Color.RED);
        buffer.setCurrentBackground(Color.BLUE);
        buffer.setCurrentStyles(EnumSet.of(Style.BOLD));

        // Write some text
        buffer.writeText("Hello\nWorld!");
        System.out.println("After writing 'Hello\\nWorld!':");
        System.out.println(buffer.getScreenContent());

        // Move cursor and insert
        buffer.setCursorPosition(1, 2);
        buffer.setCurrentForeground(Color.GREEN);
        buffer.insertText("INSERT");
        System.out.println("\nAfter inserting 'INSERT' at (1,2):");
        System.out.println(buffer.getScreenContent());

        // Fill a line
        buffer.setCursorPosition(2, 5);
        buffer.fillLine('X');
        System.out.println("\nAfter filling line 2 from col 5 with 'X':");
        System.out.println(buffer.getScreenContent());

        // Scroll by writing more
        buffer.setCursorPosition(4, 0);
        buffer.writeText("\nLine6\nLine7\nLine8");
        System.out.println("\nAfter writing more lines to cause scrolling:");
        System.out.println(buffer.getScreenContent());
        System.out.println("Scrollback line -1: " + buffer.getLineAsString(-1));

        // Resize
        buffer.resize(5, 3);
        System.out.println("\nAfter resizing to 5x3:");
        System.out.println(buffer.getScreenContent());

        System.out.println("\nDemo completed successfully!");
    }
}
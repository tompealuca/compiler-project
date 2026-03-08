package com.terminal.buffer;

import java.util.*;

/**
 * Terminal text buffer implementation.
 * Maintains a grid of character cells with screen and scrollback areas.
 */
public class TerminalBuffer {
    private int screenWidth;
    private int screenHeight;
    private final int scrollbackMax;

    private List<List<Cell>> lines; // All lines: scrollback + screen
    private int cursorRow; // 0-based, relative to screen (0 to screenHeight-1)
    private int cursorCol; // 0-based, 0 to screenWidth-1

    private Color currentForeground;
    private Color currentBackground;
    private Set<Style> currentStyles;

    /**
     * Creates a new terminal buffer with the specified dimensions.
     * @param width Screen width in characters
     * @param height Screen height in lines
     * @param scrollbackMax Maximum number of scrollback lines
     */
    public TerminalBuffer(int width, int height, int scrollbackMax) {
        if (width <= 0 || height <= 0 || scrollbackMax < 0) {
            throw new IllegalArgumentException("Invalid dimensions");
        }
        this.screenWidth = width;
        this.screenHeight = height;
        this.scrollbackMax = scrollbackMax;

        this.lines = new ArrayList<>();
        this.cursorRow = 0;
        this.cursorCol = 0;

        this.currentForeground = Color.DEFAULT;
        this.currentBackground = Color.DEFAULT;
        this.currentStyles = EnumSet.noneOf(Style.class);

        // Initialize screen with empty lines
        for (int i = 0; i < height; i++) {
            lines.add(createEmptyLine());
        }
    }

    private List<Cell> createEmptyLine() {
        List<Cell> line = new ArrayList<>();
        for (int i = 0; i < screenWidth; i++) {
            line.add(new Cell());
        }
        return line;
    }

    // Getters for dimensions
    public int getScreenWidth() {
        return screenWidth;
    }

    public int getScreenHeight() {
        return screenHeight;
    }

    public int getScrollbackMax() {
        return scrollbackMax;
    }

    // Cursor operations
    public Position getCursorPosition() {
        return new Position(cursorRow, cursorCol);
    }

    public void setCursorPosition(int row, int col) {
        if (row < 0 || row >= screenHeight || col < 0 || col >= screenWidth) {
            throw new IllegalArgumentException("Cursor position out of bounds");
        }
        this.cursorRow = row;
        this.cursorCol = col;
    }

    public void moveCursorUp(int n) {
        cursorRow = Math.max(0, cursorRow - n);
    }

    public void moveCursorDown(int n) {
        cursorRow = Math.min(screenHeight - 1, cursorRow + n);
    }

    public void moveCursorLeft(int n) {
        cursorCol = Math.max(0, cursorCol - n);
    }

    public void moveCursorRight(int n) {
        cursorCol = Math.min(screenWidth - 1, cursorCol + n);
    }

    // Attributes
    public void setCurrentForeground(Color color) {
        this.currentForeground = color != null ? color : Color.DEFAULT;
    }

    public void setCurrentBackground(Color color) {
        this.currentBackground = color != null ? color : Color.DEFAULT;
    }

    public void setCurrentStyles(Set<Style> styles) {
        this.currentStyles = styles != null ? EnumSet.copyOf(styles) : EnumSet.noneOf(Style.class);
    }

    public Color getCurrentForeground() {
        return currentForeground;
    }

    public Color getCurrentBackground() {
        return currentBackground;
    }

    public Set<Style> getCurrentStyles() {
        return EnumSet.copyOf(currentStyles);
    }

    // Editing operations
    public void writeText(String text) {
        if (text == null) return;
        for (char c : text.toCharArray()) {
            if (c == '\n') {
                moveCursorToNextLine();
            } else {
                writeChar(c);
            }
        }
    }

    private void writeChar(char c) {
        ensureScreenLines();
        List<Cell> line = getScreenLine(cursorRow);
        line.set(cursorCol, new Cell(c, currentForeground, currentBackground, currentStyles));
        cursorCol++;
        if (cursorCol >= screenWidth) {
            cursorCol = 0;
            if (cursorRow + 1 >= screenHeight) {
                scrollUp();
            } else {
                cursorRow++;
            }
        }
    }

    private void moveCursorToNextLine() {
        cursorCol = 0;
        if (cursorRow + 1 >= screenHeight) {
            scrollUp();
        } else {
            cursorRow++;
        }
    }

    private void scrollUp() {
        // Add new empty line at the end
        lines.add(createEmptyLine());
        // If exceeded max total lines, remove from front
        int maxTotal = screenHeight + scrollbackMax;
        if (lines.size() > maxTotal) {
            lines.remove(0);
        }
        // Cursor stays at bottom
        cursorRow = screenHeight - 1;
    }

    public void insertText(String text) {
        if (text == null) return;
        for (char c : text.toCharArray()) {
            if (c == '\n') {
                insertNewline();
            } else {
                insertChar(c);
            }
        }
    }

    private void insertChar(char c) {
        ensureScreenLines();
        List<Cell> line = getScreenLine(cursorRow);
        // Shift cells from cursorCol to the right
        for (int i = screenWidth - 1; i > cursorCol; i--) {
            line.set(i, line.get(i - 1));
        }
        line.set(cursorCol, new Cell(c, currentForeground, currentBackground, currentStyles));
        cursorCol++;
        if (cursorCol >= screenWidth) {
            cursorCol = 0;
            insertNewline();
        }
    }

    private void insertNewline() {
        // Insert new line at cursor row, shift down
        ensureScreenLines();
        lines.add(getScreenIndex(cursorRow), createEmptyLine());
        // Remove excess if needed
        int maxTotal = screenHeight + scrollbackMax;
        if (lines.size() > maxTotal) {
            lines.remove(0);
        }
        cursorCol = 0;
        // Cursor row stays the same, but since we inserted, the content shifted
    }

    public void fillLine(char c) {
        ensureScreenLines();
        List<Cell> line = getScreenLine(cursorRow);
        for (int i = cursorCol; i < screenWidth; i++) {
            line.set(i, new Cell(c, currentForeground, currentBackground, currentStyles));
        }
    }

    public void insertEmptyLineAtBottom() {
        lines.add(createEmptyLine());
        int maxTotal = screenHeight + scrollbackMax;
        if (lines.size() > maxTotal) {
            lines.remove(0);
        }
    }

    public void clearScreen() {
        // Clear screen lines
        int start = Math.max(0, lines.size() - screenHeight);
        for (int i = start; i < lines.size(); i++) {
            lines.set(i, createEmptyLine());
        }
        cursorRow = 0;
        cursorCol = 0;
    }

    public void clearAll() {
        lines.clear();
        for (int i = 0; i < screenHeight; i++) {
            lines.add(createEmptyLine());
        }
        cursorRow = 0;
        cursorCol = 0;
    }

    // Content access
    public char getCharacterAt(int row, int col) {
        if (col < 0 || col >= screenWidth) return ' ';
        int index;
        if (row >= 0) {
            // Screen row
            index = lines.size() - screenHeight + row;
        } else {
            // Scrollback row, -1 is closest to screen
            index = lines.size() - screenHeight + row;
        }
        if (index < 0 || index >= lines.size()) return ' ';
        List<Cell> line = lines.get(index);
        if (col >= line.size()) return ' ';
        return line.get(col).getCharacter();
    }

    public Cell getCellAt(int row, int col) {
        if (col < 0 || col >= screenWidth) return new Cell();
        int index;
        if (row >= 0) {
            index = lines.size() - screenHeight + row;
        } else {
            index = lines.size() - screenHeight + row;
        }
        if (index < 0 || index >= lines.size()) return new Cell();
        List<Cell> line = lines.get(index);
        if (col >= line.size()) return new Cell();
        return line.get(col);
    }

    public String getLineAsString(int row) {
        StringBuilder sb = new StringBuilder();
        for (int col = 0; col < screenWidth; col++) {
            sb.append(getCharacterAt(row, col));
        }
        return sb.toString();
    }

    public String getScreenContent() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < screenHeight; row++) {
            if (row > 0) sb.append('\n');
            sb.append(getLineAsString(row));
        }
        return sb.toString();
    }

    public String getAllContent() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) sb.append('\n');
            List<Cell> line = lines.get(i);
            for (Cell cell : line) {
                sb.append(cell.getCharacter());
            }
        }
        return sb.toString();
    }

    // Helper methods
    private void ensureScreenLines() {
        while (lines.size() < screenHeight) {
            lines.add(0, createEmptyLine()); // Add to scrollback
        }
    }

    private List<Cell> getScreenLine(int screenRow) {
        int index = getScreenIndex(screenRow);
        return lines.get(index);
    }

    private int getScreenIndex(int screenRow) {
        return lines.size() - screenHeight + screenRow;
    }

    /**
     * Resize the screen dimensions. Content is truncated to fit new size.
     * @param newWidth New screen width
     * @param newHeight New screen height
     */
    public void resize(int newWidth, int newHeight) {
        if (newWidth <= 0 || newHeight <= 0) {
            throw new IllegalArgumentException("Invalid dimensions");
        }
        this.screenWidth = newWidth;
        this.screenHeight = newHeight;

        // Adjust all lines to new width
        for (List<Cell> line : lines) {
            if (line.size() > newWidth) {
                line.subList(newWidth, line.size()).clear();
            } else {
                while (line.size() < newWidth) {
                    line.add(new Cell());
                }
            }
        }

        // Adjust number of lines
        if (lines.size() < screenHeight) {
            while (lines.size() < screenHeight) {
                lines.add(0, createEmptyLine());
            }
        } else if (lines.size() > screenHeight + scrollbackMax) {
            int toRemove = lines.size() - (screenHeight + scrollbackMax);
            lines.subList(0, toRemove).clear();
        }

        // Adjust cursor position
        cursorRow = Math.min(cursorRow, screenHeight - 1);
        cursorCol = Math.min(cursorCol, screenWidth - 1);
    }
}
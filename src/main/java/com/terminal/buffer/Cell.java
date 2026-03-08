package com.terminal.buffer;

import java.util.EnumSet;
import java.util.Set;

/**
 * Represents a single character cell in the terminal buffer.
 */
public class Cell {
    private char character;
    private Color foreground;
    private Color background;
    private Set<Style> styles;
    private int width; // Character width in cells (1 for normal, 2 for wide)

    public Cell() {
        this.character = ' ';
        this.foreground = Color.DEFAULT;
        this.background = Color.DEFAULT;
        this.styles = EnumSet.noneOf(Style.class);
        this.width = 1;
    }

    public Cell(char character, Color foreground, Color background, Set<Style> styles) {
        this(character, foreground, background, styles, 1);
    }

    public Cell(char character, Color foreground, Color background, Set<Style> styles, int width) {
        this.character = character;
        this.foreground = foreground != null ? foreground : Color.DEFAULT;
        this.background = background != null ? background : Color.DEFAULT;
        this.styles = styles != null ? EnumSet.copyOf(styles) : EnumSet.noneOf(Style.class);
        this.width = width;
    }

    public char getCharacter() {
        return character;
    }

    public void setCharacter(char character) {
        this.character = character;
    }

    public Color getForeground() {
        return foreground;
    }

    public void setForeground(Color foreground) {
        this.foreground = foreground;
    }

    public Color getBackground() {
        return background;
    }

    public void setBackground(Color background) {
        this.background = background;
    }

    public Set<Style> getStyles() {
        return EnumSet.copyOf(styles);
    }

    public void setStyles(Set<Style> styles) {
        this.styles = styles != null ? EnumSet.copyOf(styles) : EnumSet.noneOf(Style.class);
    }

    public boolean hasStyle(Style style) {
        return styles.contains(style);
    }

    public void addStyle(Style style) {
        styles.add(style);
    }

    public void removeStyle(Style style) {
        styles.remove(style);
    }

    @Override
    public String toString() {
        return String.valueOf(character);
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Cell cell = (Cell) obj;
        return character == cell.character &&
                foreground == cell.foreground &&
                background == cell.background &&
                styles.equals(cell.styles) &&
                width == cell.width;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(character, foreground, background, styles, width);
    }
}
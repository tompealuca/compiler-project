package com.terminal.buffer;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.EnumSet;

public class TerminalBufferTest {

    @Test
    public void testInitialization() {
        TerminalBuffer buffer = new TerminalBuffer(80, 24, 100);
        assertEquals(80, buffer.getScreenWidth());
        assertEquals(24, buffer.getScreenHeight());
        assertEquals(100, buffer.getScrollbackMax());
        assertEquals(new Position(0, 0), buffer.getCursorPosition());
    }

    @Test
    public void testCursorMovement() {
        TerminalBuffer buffer = new TerminalBuffer(10, 5, 0);
        buffer.moveCursorDown(2);
        buffer.moveCursorRight(3);
        assertEquals(new Position(2, 3), buffer.getCursorPosition());

        buffer.moveCursorUp(1);
        buffer.moveCursorLeft(2);
        assertEquals(new Position(1, 1), buffer.getCursorPosition());

        // Test bounds
        buffer.moveCursorUp(10);
        assertEquals(0, buffer.getCursorPosition().getRow());
        buffer.moveCursorLeft(10);
        assertEquals(0, buffer.getCursorPosition().getCol());
        buffer.moveCursorDown(10);
        assertEquals(4, buffer.getCursorPosition().getRow());
        buffer.moveCursorRight(10);
        assertEquals(9, buffer.getCursorPosition().getCol());
    }

    @Test
    public void testSetCursorPosition() {
        TerminalBuffer buffer = new TerminalBuffer(10, 5, 0);
        buffer.setCursorPosition(2, 3);
        assertEquals(new Position(2, 3), buffer.getCursorPosition());

        assertThrows(IllegalArgumentException.class, () -> buffer.setCursorPosition(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> buffer.setCursorPosition(0, -1));
        assertThrows(IllegalArgumentException.class, () -> buffer.setCursorPosition(5, 0));
        assertThrows(IllegalArgumentException.class, () -> buffer.setCursorPosition(0, 10));
    }

    @Test
    public void testAttributes() {
        TerminalBuffer buffer = new TerminalBuffer(10, 5, 0);
        buffer.setCurrentForeground(Color.RED);
        buffer.setCurrentBackground(Color.BLUE);
        buffer.setCurrentStyles(EnumSet.of(Style.BOLD, Style.UNDERLINE));

        assertEquals(Color.RED, buffer.getCurrentForeground());
        assertEquals(Color.BLUE, buffer.getCurrentBackground());
        assertEquals(EnumSet.of(Style.BOLD, Style.UNDERLINE), buffer.getCurrentStyles());
    }

    @Test
    public void testWriteText() {
        TerminalBuffer buffer = new TerminalBuffer(10, 5, 0);
        buffer.setCurrentForeground(Color.GREEN);
        buffer.writeText("Hello");
        assertEquals(new Position(0, 5), buffer.getCursorPosition());
        assertEquals('H', buffer.getCharacterAt(0, 0));
        assertEquals('e', buffer.getCharacterAt(0, 1));
        assertEquals('l', buffer.getCharacterAt(0, 2));
        assertEquals('l', buffer.getCharacterAt(0, 3));
        assertEquals('o', buffer.getCharacterAt(0, 4));
        assertEquals(Color.GREEN, buffer.getCellAt(0, 0).getForeground());
    }

    @Test
    public void testWriteTextWithNewline() {
        TerminalBuffer buffer = new TerminalBuffer(10, 5, 0);
        buffer.writeText("Hi\nWorld");
        assertEquals(new Position(1, 5), buffer.getCursorPosition());
        assertEquals("Hi        ", buffer.getLineAsString(0));
        assertEquals("World     ", buffer.getLineAsString(1));
    }

    @Test
    public void testWriteTextWrapping() {
        TerminalBuffer buffer = new TerminalBuffer(5, 5, 0);
        buffer.writeText("HelloWorld");
        assertEquals(new Position(2, 0), buffer.getCursorPosition());
        assertEquals("Hello", buffer.getLineAsString(0));
        assertEquals("World", buffer.getLineAsString(1));
    }

    @Test
    public void testInsertText() {
        TerminalBuffer buffer = new TerminalBuffer(10, 5, 0);
        buffer.writeText("Hello");
        buffer.setCursorPosition(0, 2);
        buffer.insertText("XX");
        assertEquals("HeXXllo   ", buffer.getLineAsString(0));
        assertEquals(new Position(0, 4), buffer.getCursorPosition());
    }

    @Test
    public void testFillLine() {
        TerminalBuffer buffer = new TerminalBuffer(10, 5, 0);
        buffer.setCursorPosition(0, 3);
        buffer.fillLine('X');
        assertEquals("   XXXXXXX", buffer.getLineAsString(0));
    }

    @Test
    public void testClearScreen() {
        TerminalBuffer buffer = new TerminalBuffer(10, 5, 0);
        buffer.writeText("Test");
        buffer.clearScreen();
        assertEquals(new Position(0, 0), buffer.getCursorPosition());
        assertEquals("          ", buffer.getLineAsString(0));
    }

    @Test
    public void testClearAll() {
        TerminalBuffer buffer = new TerminalBuffer(10, 5, 0);
        buffer.writeText("Test");
        buffer.clearAll();
        assertEquals(new Position(0, 0), buffer.getCursorPosition());
        assertEquals("          ", buffer.getLineAsString(0));
    }

    @Test
    public void testGetScreenContent() {
        TerminalBuffer buffer = new TerminalBuffer(5, 3, 0);
        buffer.writeText("A\nB\nC");
        String expected = "A    \nB    \nC    ";
        assertEquals(expected, buffer.getScreenContent());
    }

    @Test
    public void testGetAllContent() {
        TerminalBuffer buffer = new TerminalBuffer(5, 2, 1);
        buffer.writeText("1\n2\n3");
        String expected = "1    \n2    \n3    ";
        assertEquals(expected, buffer.getAllContent());
    }
}
package com.sm.rpg.gui.render;

import java.util.Locale;
import java.util.Map;

import com.sime.gui.render.SquareRenderer2D;

public final class BlockTextRenderer {

    private static final int GLYPH_WIDTH = 3;
    private static final int GLYPH_HEIGHT = 5;

    private static final Map<Character, String[]> GLYPHS = Map.ofEntries(
        entry('A', "010", "101", "111", "101", "101"),
        entry('B', "110", "101", "110", "101", "110"),
        entry('C', "011", "100", "100", "100", "011"),
        entry('D', "110", "101", "101", "101", "110"),
        entry('E', "111", "100", "110", "100", "111"),
        entry('F', "111", "100", "110", "100", "100"),
        entry('G', "011", "100", "101", "101", "011"),
        entry('H', "101", "101", "111", "101", "101"),
        entry('I', "111", "010", "010", "010", "111"),
        entry('J', "001", "001", "001", "101", "010"),
        entry('K', "101", "101", "110", "101", "101"),
        entry('L', "100", "100", "100", "100", "111"),
        entry('M', "101", "111", "111", "101", "101"),
        entry('N', "101", "111", "111", "111", "101"),
        entry('O', "111", "101", "101", "101", "111"),
        entry('P', "110", "101", "110", "100", "100"),
        entry('Q', "111", "101", "101", "111", "001"),
        entry('R', "110", "101", "110", "101", "101"),
        entry('S', "011", "100", "111", "001", "110"),
        entry('T', "111", "010", "010", "010", "010"),
        entry('U', "101", "101", "101", "101", "111"),
        entry('V', "101", "101", "101", "101", "010"),
        entry('W', "101", "101", "111", "111", "101"),
        entry('X', "101", "101", "010", "101", "101"),
        entry('Y', "101", "101", "010", "010", "010"),
        entry('Z', "111", "001", "010", "100", "111"),

        entry('0', "111", "101", "101", "101", "111"),
        entry('1', "010", "110", "010", "010", "111"),
        entry('2', "111", "001", "111", "100", "111"),
        entry('3', "111", "001", "111", "001", "111"),
        entry('4', "101", "101", "111", "001", "001"),
        entry('5', "111", "100", "111", "001", "111"),
        entry('6', "111", "100", "111", "101", "111"),
        entry('7', "111", "001", "001", "001", "001"),
        entry('8', "111", "101", "111", "101", "111"),
        entry('9', "111", "101", "111", "001", "111"),

        entry(' ', "000", "000", "000", "000", "000"),
        entry('.', "000", "000", "000", "000", "010"),
        entry(',', "000", "000", "000", "010", "100"),
        entry(':', "000", "010", "000", "010", "000"),
        entry('-', "000", "000", "111", "000", "000"),
        entry('!', "010", "010", "010", "000", "010"),
        entry('?', "111", "001", "011", "000", "010"),
        entry('#', "101", "111", "101", "111", "101"),
        entry('$', "111", "110", "111", "011", "111"),
        entry('@', "111", "101", "111", "100", "111"),
        entry('/', "001", "001", "010", "100", "100"),
        entry('(', "001", "010", "010", "010", "001"),
        entry(')', "100", "010", "010", "010", "100"),
        entry('+', "000", "010", "111", "010", "000"),
        entry('=', "000", "111", "000", "111", "000")
    );

    private static Map.Entry<Character, String[]> entry(char c, String r0, String r1, String r2, String r3, String r4) {
        return Map.entry(c, new String[]{r0, r1, r2, r3, r4});
    }

    public float drawText(
        SquareRenderer2D squares,
        String text,
        float left,
        float top,
        float pixelSize,
        float r,
        float g,
        float b,
        float a) {

        String value = text == null ? "" : text.toUpperCase(Locale.ROOT);

        float cursorX = left;
        float cursorY = top;
        float advance = pixelSize * (GLYPH_WIDTH + 1);
        float lineHeight = pixelSize * (GLYPH_HEIGHT + 2);

        squares.color(r, g, b, a);

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\n') {
                cursorX = left;
                cursorY -= lineHeight;
                continue;
            }

            var rows = GLYPHS.getOrDefault(c, GLYPHS.get('?'));
            drawGlyph(squares, rows, cursorX, cursorY, pixelSize);
            cursorX += advance;
        }

        return lineHeight;
    }

    public void drawCharCentered(
        SquareRenderer2D squares,
        char value,
        float centerX,
        float centerY,
        float pixelSize,
        float r,
        float g,
        float b,
        float a) {

        char c = Character.toUpperCase(value);
        var rows = GLYPHS.getOrDefault(c, GLYPHS.get('?'));

        float width = GLYPH_WIDTH * pixelSize;
        float height = GLYPH_HEIGHT * pixelSize;
        float left = centerX - width * 0.5f;
        float top = centerY + height * 0.5f;

        squares.color(r, g, b, a);
        drawGlyph(squares, rows, left, top, pixelSize);
    }

    private static void drawGlyph(SquareRenderer2D squares, String[] rows, float left, float top, float pixelSize) {
        for (int row = 0; row < GLYPH_HEIGHT; row++) {
            for (int col = 0; col < GLYPH_WIDTH; col++) {
                if (rows[row].charAt(col) != '1') {
                    continue;
                }

                float x = left + (col + 0.5f) * pixelSize;
                float y = top - (row + 0.5f) * pixelSize;
                squares.drawSquare(x, y, pixelSize);
            }
        }
    }
}

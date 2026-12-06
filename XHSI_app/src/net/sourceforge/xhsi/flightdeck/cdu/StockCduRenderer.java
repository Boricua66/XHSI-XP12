/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Added during XHSI XP12 development.
 * Last recorded development change: 2026-12-05.
 * Existing copyright and license notices are preserved.
 */

// XP12 Community Edition: visible-glyph typography fitting, Candidate 6.
/*
 * XHSI XP12 Community Edition
 * Added 2026-12-05.
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Stock CDU display geometry and metric-based text fitting.
 */
package net.sourceforge.xhsi.flightdeck.cdu;

import java.awt.*;
import java.awt.font.*;
import java.awt.geom.*;

public final class StockCduRenderer {

    static final int COLS = 24;
    static final int ROWS = 14;

    private final Rectangle2D screen;
    private final double cellWidth;
    private final double rowHeight;
    private final Font normal;
    private final Font small;
    private final double baselineOffset;

    static Rectangle2D screenBounds(
            Rectangle panel, int border, boolean displayOnly) {

        if (displayOnly) {
            double mx = panel.width * 0.02;
            double my = panel.height * 0.02;

            return new Rectangle2D.Double(
                    panel.x + mx, panel.y + my,
                    panel.width - 2 * mx,
                    panel.height - 2 * my);
        }

        double sx = panel.width / 480.0;
        double sy = panel.height / 800.0;

        return new Rectangle2D.Double(
                border + 92 * sx,
                border + 35 * sy,
                316 * sx,
                270 * sy);
    }

    StockCduRenderer(Graphics2D g, Rectangle2D screen,
                     Font base) {

        this.screen = screen;
        cellWidth = screen.getWidth() / COLS;
        rowHeight = screen.getHeight() / ROWS;

        FontRenderContext frc = g.getFontRenderContext();

        /*
         * Fit the visible CDU character repertoire rather than
         * the global maximum bounds of every glyph in the font.
         * Preserve the selected font family, but normalize any
         * inherited tracking, width and transform attributes.
         */
        java.util.Map<TextAttribute,Object> attributes =
            new java.util.HashMap<TextAttribute,Object>();

        attributes.put(TextAttribute.SIZE, 32f);
        attributes.put(TextAttribute.WEIGHT,
                       TextAttribute.WEIGHT_BOLD);
        attributes.put(TextAttribute.TRACKING, 0f);
        attributes.put(TextAttribute.WIDTH,
                       TextAttribute.WIDTH_REGULAR);
        attributes.put(TextAttribute.POSTURE,
                       TextAttribute.POSTURE_REGULAR);
        attributes.put(TextAttribute.SUPERSCRIPT, 0);

        attributes.put(TextAttribute.TRANSFORM,
            new TransformAttribute(new AffineTransform()));

        Font reference = base.deriveFont(attributes);

        double minY = 0;
        double maxY = 0;
        double maxAdvance = 1;
        double maxCenteredInk = 1;

        StringBuilder repertoire = new StringBuilder();

        for (char c = 33; c <= 126; c++) {
            repertoire.append(c);
        }

        repertoire.append("\u00b0\u00b1\u2190\u2191\u2192\u2193");

        for (int i = 0; i < repertoire.length(); i++) {

            String value =
                Character.toString(repertoire.charAt(i));

            GlyphVector glyph =
                reference.createGlyphVector(frc, value);

            Rectangle2D ink = glyph.getVisualBounds();

            double advance =
                reference.getStringBounds(value, frc).getWidth();

            minY = Math.min(minY, ink.getMinY());
            maxY = Math.max(maxY, ink.getMaxY());

            maxAdvance = Math.max(maxAdvance, advance);

            double center = advance / 2.0;

            double extent = 2.0 * Math.max(
                Math.abs(ink.getMinX() - center),
                Math.abs(ink.getMaxX() - center));

            maxCenteredInk =
                Math.max(maxCenteredInk, extent);
        }

        double capHeight = reference.createGlyphVector(
            frc, "H").getVisualBounds().getHeight();

        double sy = Math.min(
            rowHeight * 0.90 / Math.max(1.0, maxY - minY),
            rowHeight * 0.76 / Math.max(1.0, capHeight));

        double sx = Math.min(
            cellWidth * 0.96 / maxAdvance,
            cellWidth * 0.92 / maxCenteredInk);

        // Permit moderate aspect adaptation while avoiding
        // excessively wide or excessively tall characters.
        sx = Math.min(sx, sy * 1.40);
        sy = Math.min(sy, sx * 1.35);

        float fittedSize =
            (float)Math.max(0.1, 32.0 * sy);

        normal = reference.deriveFont(fittedSize)
            .deriveFont(AffineTransform.getScaleInstance(
                sx / sy, 1.0));

        small = normal.deriveFont(fittedSize * 0.80f);

        baselineOffset = rowHeight / 2.0
            - (minY + maxY) * sy / 2.0;
    }

    void drawRun(Graphics2D g, int row, int column,
                 String text, boolean smallText,
                 boolean reverse) {

        if (row < 0 || row >= ROWS || text == null) {
            return;
        }

        int first = Math.max(0, -column);
        int last = Math.min(text.length(), COLS - column);

        if (first >= last) {
            return;
        }

        Font font = smallText ? small : normal;

        g.setFont(font);

        Color foreground = g.getColor();

        double top = screen.getY() + row * rowHeight;
        double baseline = top + baselineOffset;

        if (reverse) {
            g.fill(new Rectangle2D.Double(
                    screen.getX() + (column + first) * cellWidth,
                    top,
                    (last - first) * cellWidth,
                    rowHeight));

            g.setColor(Color.BLACK);
        }

        FontRenderContext frc = g.getFontRenderContext();

        for (int i = first; i < last; i++) {

            char c = text.charAt(i);

            if (c == ' ') {
                continue;
            }

            String value = Character.toString(c);

            // Quad rendering reserves a normal character cell.
            String measured = c == '\u2395' ? " " : value;

            double advance = font.getStringBounds(
                    measured, frc).getWidth();

            double x = screen.getX()
                    + (column + i) * cellWidth
                    + (cellWidth - advance) / 2.0;

            CduTextRenderer.draw(
                    g, value, (float)x, (float)baseline);
        }

        g.setColor(foreground);
    }

    public static void drawExec(Graphics2D graphics,
                                boolean illuminated) {

        Graphics2D g = (Graphics2D)graphics.create();

        try {
            // Stock EXEC key center: x=404.
            // Key begins at approximately y=404.
            // Lamp ends at y=399, leaving a visible gap.

            g.setColor(new Color(12, 18, 22));
            g.fillRoundRect(385, 390, 38, 9, 4, 4);

            g.setColor(new Color(90, 108, 118));
            g.setStroke(new BasicStroke(0.8f));
            g.drawRoundRect(385, 390, 37, 8, 4, 4);

            g.setColor(illuminated
                    ? new Color(48, 218, 235)
                    : new Color(35, 49, 54));

            g.fillRoundRect(388, 392, 32, 5, 3, 3);

        } finally {
            g.dispose();
        }
    }
}
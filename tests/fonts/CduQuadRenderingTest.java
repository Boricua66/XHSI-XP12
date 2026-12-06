/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Added during XHSI XP12 development.
 * Last recorded development change: 2026-12-05.
 * Existing copyright and license notices are preserved.
 */

/*
 * SPDX-License-Identifier: GPL-2.0-or-later
 * XHSI XP12 Community Edition, 2026-12-05.
 */
package net.sourceforge.xhsi.flightdeck.cdu;

import java.awt.*;
import java.awt.font.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Map;
import java.util.HashMap;

public class CduQuadRenderingTest {

    private static int passed;

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        passed++;
        System.out.println("PASS: " + message);
    }

    private static Graphics2D graphics(
            BufferedImage image, Font font) {

        Graphics2D g = image.createGraphics();

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());

        g.setColor(Color.GREEN);
        g.setFont(font);

        g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setRenderingHint(
                RenderingHints.KEY_FRACTIONALMETRICS,
                RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        return g;
    }

    private static BufferedImage image() {
        return new BufferedImage(
                1400, 90, BufferedImage.TYPE_INT_RGB);
    }

    private static void verify(Font font, int columns) {

        StringBuilder line = new StringBuilder();

        for (int i = 0; i < columns; i++) {
            line.append((char) ('A' + i % 26));
        }

        int[] positions = {0, columns / 2, columns - 1};

        for (int pos : positions) {
            line.setCharAt(pos, '\u2395');
        }

        String text = line.toString();
        String masked = text.replace('\u2395', ' ');

        BufferedImage actual = image();
        BufferedImage expected = image();

        Graphics2D a = graphics(actual, font);
        Graphics2D e = graphics(expected, font);

        float x = 8f;
        float y = 60f;

        TextLayout layout = new TextLayout(
                masked, font, e.getFontRenderContext());

        layout.draw(e, x, y);

        CduTextRenderer.draw(a, text, x, y);

        float[] left = new float[positions.length];
        float[] right = new float[positions.length];
        int[] changed = new int[positions.length];

        for (int j = 0; j < positions.length; j++) {

            int pos = positions[j];

            float p = layout.getCaretInfo(
                    TextHitInfo.leading(pos))[0];

            float q = layout.getCaretInfo(
                    TextHitInfo.trailing(pos))[0];

            left[j] = x + Math.min(p, q);
            right[j] = x + Math.max(p, q);
        }

        boolean outsideUnchanged = true;

        for (int py = 0; py < actual.getHeight(); py++) {
            for (int px = 0; px < actual.getWidth(); px++) {

                if (actual.getRGB(px, py)
                        == expected.getRGB(px, py)) {
                    continue;
                }

                boolean inside = false;

                for (int j = 0; j < positions.length; j++) {
                    if (px >= left[j] - 1
                            && px <= right[j] + 1
                            && py >= y - font.getSize2D() - 2
                            && py <= y + 2) {

                        inside = true;
                        changed[j]++;
                        break;
                    }
                }

                if (!inside) {
                    outsideUnchanged = false;
                }
            }
        }

        a.dispose();
        e.dispose();

        check(outsideUnchanged,
                columns + "-column text outside box cells unchanged");

        boolean allVisible = true;

        for (int count : changed) {
            if (count == 0) {
                allVisible = false;
            }
        }

        check(allVisible,
                columns + "-column first, middle and last boxes visible");

        System.out.printf(
                "Font=%s Size=%.1f GridAdvance=%.2f%n",
                font.getFontName(),
                font.getSize2D(),
                layout.getAdvance());
    }

    private static void ordinaryText(Font font) {

        BufferedImage actual = image();
        BufferedImage expected = image();

        Graphics2D a = graphics(actual, font);
        Graphics2D e = graphics(expected, font);

        String text = "KDEN  ROUTE 1  RWY 35L";

        CduTextRenderer.draw(a, text, 8f, 60f);
        e.drawString(text, 8f, 60f);

        a.dispose();
        e.dispose();

        boolean same = true;

        for (int y = 0; y < actual.getHeight(); y++) {
            for (int x = 0; x < actual.getWidth(); x++) {
                if (actual.getRGB(x, y)
                        != expected.getRGB(x, y)) {
                    same = false;
                }
            }
        }

        check(same, "Ordinary text rendering is pixel-identical");
    }

    public static void main(String[] args) throws Exception {

        Font mono;

        try (InputStream stream =
                CduQuadRenderingTest.class.getResourceAsStream(
                    "/net/sourceforge/xhsi/flightdeck/B612Mono-Regular.ttf")) {

            if (stream == null) {
                throw new AssertionError("Bundled font missing");
            }

            mono = Font.createFont(Font.TRUETYPE_FONT, stream);
        }

        for (float size : new float[] {16f, 25f, 41f}) {

            Font font = mono.deriveFont(size);

            ordinaryText(font);
            verify(font, 24);
            verify(font, 25);

            Map<TextAttribute, Object> attributes =
                    new HashMap<TextAttribute, Object>();

            attributes.put(TextAttribute.TRACKING, -0.025f);

            Font tracked = font.deriveFont(attributes);

            verify(tracked, 24);
            verify(tracked, 25);
        }

        verify(new Font(Font.MONOSPACED, Font.PLAIN, 25), 24);
        verify(new Font(Font.MONOSPACED, Font.PLAIN, 25), 25);

        System.out.println("CDU RENDERING TESTS PASSED: " + passed);
    }
}
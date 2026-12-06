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
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import java.io.File;
import net.sourceforge.xhsi.model.QpacMcduData;

public class StockCduRendererTest {

    private static int passed;

    private static void check(boolean ok, String message) {

        if (!ok) {
            throw new AssertionError(message);
        }

        passed++;
        System.out.println("PASS: " + message);
    }

    private static void configure(Graphics2D g) {

        g.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setRenderingHint(
            RenderingHints.KEY_FRACTIONALMETRICS,
            RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    private static void testGrid(
            Font font, int width, int height,
            boolean displayOnly, File evidence) throws Exception {

        int border = 8;

        BufferedImage image = new BufferedImage(
            width, height, BufferedImage.TYPE_INT_RGB);

        Graphics2D g = image.createGraphics();
        configure(g);

        Rectangle panel = new Rectangle(
            border, border,
            width - 2 * border, height - 2 * border);

        Rectangle2D screen =
            StockCduRenderer.screenBounds(
                panel, border, displayOnly);

        StockCduRenderer renderer =
            new StockCduRenderer(g, screen, font);

        String sample = "0123456789ABCDEFGHIJKLMN";

        for (int row = 0; row < 14; row++) {

            g.setColor(row % 2 == 0
                ? Color.GREEN : Color.RED);

            renderer.drawRun(
                g, row, 0, sample,
                row % 2 != 0, false);
        }

        g.dispose();

        boolean confined = true;
        boolean[][] visible = new boolean[14][24];

        double dy = screen.getHeight() / 14.0;
        double dx = screen.getWidth() / 24.0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                int rgb = image.getRGB(x, y) & 0xffffff;

                if (rgb == 0) {
                    continue;
                }

                int row = (int)Math.floor(
                    (y + 0.5 - screen.getY()) / dy);

                int col = (int)Math.floor(
                    (x + 0.5 - screen.getX()) / dx);

                if (row < 0 || row >= 14
                        || col < 0 || col >= 24) {

                    confined = false;
                    continue;
                }

                int red = (rgb >> 16) & 255;
                int green = (rgb >> 8) & 255;

                boolean correctColor = row % 2 == 0
                    ? green > 0 && red == 0
                    : red > 0 && green == 0;

                if (!correctColor) {
                    confined = false;
                }

                visible[row][col] = true;
            }
        }

        boolean allCells = true;

        for (int row = 0; row < 14; row++) {
            for (int col = 0; col < 24; col++) {
                allCells &= visible[row][col];
            }
        }

        String name = width + "x" + height
            + (displayOnly ? "-DisplayOnly" : "-FullPanel");

        check(confined, name + " text remains within its rows");
        check(allCells, name + " all 336 character cells visible");

        ImageIO.write(image, "png",
            new File(evidence, "Grid-" + name + ".png"));
    }

    private static void testStatus() {

        QpacMcduData model = QpacMcduData.getInstance();

        model.setStatus(0, 0);
        model.setStatus(1, 0);

        QpacMcduData.updated = false;
        model.setStatus(0, 1);

        check(QpacMcduData.updated,
                "Pilot status-only update flagged");

        check(QpacMcduData.getStatus(0) == 1
                && QpacMcduData.getStatus(1) == 0,
                "Pilot status isolated from copilot");

        QpacMcduData.updated = false;
        model.setStatus(0, 1);

        check(!QpacMcduData.updated,
                "Identical status does not flag update");

        model.setStatus(0, 0);

        check(QpacMcduData.updated
                && QpacMcduData.getStatus(0) == 0,
                "Pilot EXEC clearing flagged");

        QpacMcduData.updated = false;
        model.setStatus(1, 1);

        check(QpacMcduData.updated
                && QpacMcduData.getStatus(0) == 0
                && QpacMcduData.getStatus(1) == 1,
                "Copilot status isolated from pilot");

        QpacMcduData.updated = false;
        model.setStatus(1, 0);

        check(QpacMcduData.updated
                && QpacMcduData.getStatus(1) == 0,
                "Copilot EXEC clearing flagged");
    }

    private static void testLamp(File evidence) throws Exception {

        BufferedImage image = new BufferedImage(
            480, 800, BufferedImage.TYPE_INT_RGB);

        Graphics2D g = image.createGraphics();

        StockCduRenderer.drawExec(g, false);
        int off = image.getRGB(404, 394);

        StockCduRenderer.drawExec(g, true);
        int on = image.getRGB(404, 394);

        g.dispose();

        check(off != on, "EXEC lamp has distinct ON/OFF states");

        check(((on >> 8) & 255) > 180
                && (on & 255) > 180,
                "EXEC illuminated state is cyan");

        check(image.getRGB(404, 404) == Color.BLACK.getRGB(),
                "EXEC lamp does not overlap key boundary");

        ImageIO.write(image, "png",
            new File(evidence, "Stock-EXEC-On.png"));
    }

    public static void main(String[] args) throws Exception {

        File evidence = new File(args[0]);

        Font font;

        try (InputStream in =
            StockCduRendererTest.class.getResourceAsStream(
                "/net/sourceforge/xhsi/flightdeck/B612Mono-Regular.ttf")) {

            if (in == null) {
                throw new AssertionError("B612 Mono missing");
            }

            font = Font.createFont(Font.TRUETYPE_FONT, in);
        }

        int[][] sizes = {
            {240, 400},
            {360, 600},
            {480, 800},
            {720, 1200},
            {592, 592},
            {450, 550}
        };

        for (int[] size : sizes) {

            testGrid(font, size[0], size[1], false, evidence);
            testGrid(font, size[0], size[1], true, evidence);
        }

        testStatus();
        testLamp(evidence);

        System.out.println("STOCK CDU TESTS PASSED: " + passed);
    }
}
/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Added during XHSI XP12 development.
 * Last recorded development change: 2026-12-05.
 * Existing copyright and license notices are preserved.
 */

/*
 * XHSI XP12 Community Edition
 * Original CDU artwork generator, 2026-12-05.
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Derives panel geometry from existing ClickRegion definitions.
 * No inherited artwork pixels are used.
 */

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.List;
import java.util.regex.*;
import javax.imageio.ImageIO;
import net.sourceforge.xhsi.flightdeck.cdu.ClickRegion;

public final class CommunityCduPanels {

    private static Font labelFont;

    private static final Color HOUSING =
            new Color(47, 54, 62);

    private static final Color SCREEN =
            new Color(8, 14, 15);

    private static final Color KEY =
            new Color(23, 29, 35);

    private static final Color EDGE =
            new Color(103, 115, 125);

    private static final Color TEXT =
            new Color(232, 238, 242);

    private static final Color MUTED =
            new Color(103, 116, 124);

    private static int geometryChecks;
    private static int activeKeys;

    private static void require(boolean condition,
                                String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }

    private static class Region {
        int x1, y1, x2, y2, cols, rows;
        int[][] codes;
        ClickRegion actual;

        double dx() {
            return (x2 - x1) / (double)cols;
        }

        double dy() {
            return (y2 - y1) / (double)rows;
        }
    }

    private static int coordinate(String value) {

        Matcher m = Pattern.compile(
            "(-?\\d+)(?:\\s*([+-])\\s*(\\d+))?"
        ).matcher(value.trim());

        require(m.matches(),
                "Unsupported coordinate: " + value);

        int n = Integer.parseInt(m.group(1));

        if (m.group(2) != null) {
            int offset = Integer.parseInt(m.group(3));
            n += m.group(2).equals("+") ? offset : -offset;
        }

        return n;
    }

    private static List<Region> readRegions(
            File source, String list) throws Exception {

        String text = new String(
                Files.readAllBytes(source.toPath()),
                StandardCharsets.UTF_8);

        text = text.replaceAll("(?s)/\\*.*?\\*/", "");
        text = text.replaceAll("(?m)//[^\\r\\n]*", "");

        Map<String,Integer> constants =
                new HashMap<String,Integer>();

        Matcher cm = Pattern.compile(
            "\\bstatic\\s+final\\s+int\\s+(\\w+)\\s*=\\s*(-?\\d+)\\s*;"
        ).matcher(text);

        while (cm.find()) {
            constants.put(cm.group(1),
                    Integer.parseInt(cm.group(2)));
        }

        String expression =
                "(?s)\\b" + Pattern.quote(list)
                + "\\s*\\.\\s*add\\s*\\("
                + "\\s*new\\s+ClickRegion\\s*\\("
                + "\\s*new\\s+Point\\s*\\(([^,()]+),([^()]+)\\)"
                + "\\s*,\\s*new\\s+Point\\s*\\(([^,()]+),([^()]+)\\)"
                + "\\s*,\\s*(\\d+)\\s*,\\s*(\\d+)"
                + "\\s*,\\s*new\\s+int\\s*\\[\\s*\\]"
                + "\\s*\\[\\s*\\]\\s*\\{(.*?)\\}"
                + "\\s*\\)\\s*\\)\\s*;";

        Matcher m = Pattern.compile(expression).matcher(text);

        List<Region> regions = new ArrayList<Region>();

        while (m.find()) {

            Region r = new Region();

            r.x1 = coordinate(m.group(1));
            r.y1 = coordinate(m.group(2));
            r.x2 = coordinate(m.group(3));
            r.y2 = coordinate(m.group(4));
            r.cols = Integer.parseInt(m.group(5));
            r.rows = Integer.parseInt(m.group(6));

            r.codes = new int[r.rows][r.cols];

            Matcher row = Pattern.compile(
                    "\\{([^{}]*)\\}").matcher(m.group(7));

            int y = 0;

            while (row.find()) {

                require(y < r.rows, "Too many matrix rows");

                String[] tokens = row.group(1).split(",");

                require(tokens.length == r.cols,
                        "Matrix column count mismatch");

                for (int x = 0; x < r.cols; x++) {

                    String token = tokens[x].trim();

                    r.codes[y][x] =
                        constants.containsKey(token)
                        ? constants.get(token)
                        : Integer.parseInt(token);
                }

                y++;
            }

            require(y == r.rows, "Matrix row count mismatch");

            require(r.x1 >= 0 && r.y1 >= 0
                    && r.x2 <= 480 && r.y2 <= 800
                    && r.x2 > r.x1 && r.y2 > r.y1,
                    "Invalid panel geometry");

            r.actual = new ClickRegion(
                    new Point(r.x1, r.y1),
                    new Point(r.x2, r.y2),
                    r.cols, r.rows, r.codes);

            regions.add(r);
        }

        require(regions.size() == 6,
                source.getName()
                + ": expected six full-panel regions; found "
                + regions.size());

        return regions;
    }

    private static String lsk(int n) {
        return (n < 6 ? "L" : "R")
                + ((n % 6) + 1);
    }

    private static String label(String mode, int code) {

        if (code < 0) {
            return "";
        }

        if (mode.equals("JAR")) {

            if (code >= 21 && code <= 32)
                return lsk(code - 21);

            if (code >= 33 && code <= 42)
                return Integer.toString(code - 33);

            if (code >= 43 && code <= 68)
                return Character.toString(
                        (char)('A' + code - 43));

            String[] labels = {
                "MCDU|MENU", "DATA", "AIRPORT",
                "F-PLN", "", "FUEL|PRED", "LEFT",
                "DOWN", "RIGHT", "UP", "INIT",
                "PROG", "DIR", "RAD|NAV", "PERF",
                ".", "/", "+/-", "SP", "OVFY", "CLR"
            };

            if (code < labels.length)
                return labels[code];

        } else if (mode.equals("QPAC")) {

            if (code >= 96 && code <= 107)
                return lsk(code - 96);

            if (code >= 114 && code <= 123)
                return Integer.toString(code - 114);

            if (code >= 124 && code <= 149)
                return Character.toString(
                        (char)('A' + code - 124));

            String[] function = {
                "INIT", "DATA", "MCDU|MENU", "PERF",
                "PROG", "F-PLN", "DIR", "RAD|NAV",
                "AIRPORT", "SEC|FPLN", "FUEL|PRED",
                "ATC|COMM", "UP", "DOWN", "LEFT", "RIGHT"
            };

            if (code >= 80 && code <= 95)
                return function[code - 80];

            String[] symbols = {
                "CLR", "SP", "OVFY", "+/-", ".", "/"
            };

            if (code >= 108 && code <= 113)
                return symbols[code - 108];

        } else {

            boolean legacy = mode.equals("XFMC");

            if (code >= 0 && code <= 11)
                return lsk(code);

            if (code >= 27 && code <= 52)
                return Character.toString(
                        (char)('A' + code - 27));

            if (code >= 57 && code <= 65)
                return Integer.toString(code - 56);

            switch (code) {

                case 12: return "INIT|REF";
                case 13: return "RTE";
                case 14: return "DEP|ARR";
                case 15: return "AP";

                case 16:
                    return mode.equals("XPLANE")
                            ? "NAV|RAD" : "VNAV";

                case 17: return "FIX";
                case 18: return "LEGS";
                case 19: return "HOLD";
                case 20: return "PERF";
                case 21: return "PROG";
                case 22: return "EXEC";

                case 23:
                    return mode.equals("XPLANE")
                            ? "DIR|INTC" : "MENU";

                case 24: return "NAV|RAD";
                case 25: return "PREV|PAGE";
                case 26: return "NEXT|PAGE";
                case 54: return "DEL";
                case 55: return "/";
                case 56: return legacy ? "CLR" : "0";
                case 66: return ".";
                case 67: return legacy ? "0" : "CLR";
                case 68: return "+/-";
                case 69: return "SP";
                case 70: return "CLB";
                case 71: return "CRZ";
                case 72: return "DES";
            }
        }

        throw new IllegalStateException(
                "Unmapped command " + mode + ":" + code);
    }

    private static Graphics2D graphics(
            BufferedImage image) {

        Graphics2D g = image.createGraphics();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        return g;
    }

    private static void centered(
            Graphics2D g, String value, float maxSize,
            double cx, double cy, double width,
            double height) {

        String[] lines = value.split("\\|");

        float size = maxSize;

        FontMetrics fm;

        while (true) {

            g.setFont(labelFont.deriveFont(size));
            fm = g.getFontMetrics();

            int widest = 0;

            for (String line : lines) {
                widest = Math.max(widest,
                        fm.stringWidth(line));
            }

            if (widest <= width - 6
                    && fm.getHeight() * lines.length
                        <= height - 4) {
                break;
            }

            size -= 0.5f;

            require(size >= 9f,
                    "Label cannot fit: " + value);
        }

        double baseline =
                cy - fm.getHeight() * lines.length / 2.0
                + fm.getAscent();

        for (String line : lines) {

            g.drawString(line,
                    (float)(cx - fm.stringWidth(line) / 2.0),
                    (float)baseline);

            baseline += fm.getHeight();
        }
    }

    private static void key(
            Graphics2D g, String value,
            double cx, double cy,
            double w, double h) {

        RoundRectangle2D shape =
                new RoundRectangle2D.Double(
                    cx - w / 2, cy - h / 2,
                    w, h, 7, 7);

        g.setColor(new Color(12, 17, 21));

        g.fill(new RoundRectangle2D.Double(
                cx - w / 2 + 1, cy - h / 2 + 2,
                w, h, 7, 7));

        g.setColor(KEY);
        g.fill(shape);

        g.setColor(EDGE);
        g.setStroke(new BasicStroke(1.0f));
        g.draw(shape);

        g.setColor(TEXT);

        centered(g, value,
                value.length() == 1 ? 21f : 14f,
                cx, cy, w, h);
    }

    private static void testGeometry(
            List<Region> regions) {

        double[][] sizes = {
            {1.0, 1.0, 0},
            {0.6, 0.75, 12},
            {1.3, 1.1, 20}
        };

        for (Region r : regions) {

            for (int y = 0; y < r.rows; y++) {
                for (int x = 0; x < r.cols; x++) {

                    int expected = r.codes[y][x];

                    double cx = r.x1 + (x + 0.5) * r.dx();
                    double cy = r.y1 + (y + 0.5) * r.dy();

                    for (double[] scale : sizes) {

                        Point p = new Point(
                            (int)Math.round(
                                cx * scale[0] + scale[2]),
                            (int)Math.round(
                                cy * scale[1] + scale[2]));

                        int matches = 0;
                        int found = -1;

                        for (Region other : regions) {

                            int result = other.actual.check(
                                    p, scale[0], scale[1],
                                    scale[2], scale[2]);

                            if (result >= 0) {
                                matches++;
                                found = result;
                            }
                        }

                        require(
                            expected < 0
                            ? matches == 0
                            : matches == 1 && found == expected,
                            "Incorrect or overlapping click region");

                        geometryChecks++;
                    }
                }
            }
        }
    }

    private static void offLamp(
            Graphics2D g, int x, int y,
            int w, int h, String text) {

        Graphics2D lamp = (Graphics2D)g.create();

        lamp.setColor(KEY);
        lamp.fillRoundRect(x,y,w,h,4,4);

        lamp.setColor(MUTED);
        lamp.drawRoundRect(x,y,w-1,h-1,4,4);

        lamp.translate(x + w / 2.0, y + h / 2.0);

        if (h > w) {
            lamp.rotate(-Math.PI / 2);
            centered(lamp,text,12f,0,0,h,w);
        } else if (!text.isEmpty()) {
            centered(lamp,text,12f,0,0,w,h);
        }

        lamp.dispose();
    }

    private static BufferedImage panel(
            String mode, List<Region> regions) {

        BufferedImage image = new BufferedImage(
                480, 800, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = graphics(image);

        g.setColor(new Color(19, 25, 31));
        g.fillRect(0, 0, 480, 800);

        g.setColor(HOUSING);
        g.fillRoundRect(5, 5, 470, 790, 18, 18);

        g.setColor(EDGE);
        g.drawRoundRect(5, 5, 469, 789, 18, 18);

        boolean status = mode.equals("STATUS");

        boolean airbus = status || mode.equals("JAR")
                || mode.equals("QPAC");

        int screenY = airbus ? 49 : 23;
        int screenH = airbus ? 339 : 300;

        g.setColor(new Color(13, 18, 23));

        g.fillRoundRect(
                76, screenY, 348, screenH, 12, 12);

        g.setColor(SCREEN);

        g.fillRoundRect(
                80, screenY + 4, 340, screenH - 8, 5, 5);

        g.setColor(EDGE);

        g.drawRoundRect(
                76, screenY, 347, screenH - 1, 12, 12);

        g.setColor(TEXT);

        centered(g, status ? "XHSI XP12" : mode + " CDU",
                14f, 240, 15, 230, 26);

        if (status) {

            g.setColor(MUTED);

            centered(g, "SYSTEM INFORMATION",
                    19f, 240, 444, 300, 40);

            centered(g, "COMMUNITY EDITION",
                    17f, 240, 715, 300, 40);
        }

        for (Region r : regions) {

            for (int y = 0; y < r.rows; y++) {
                for (int x = 0; x < r.cols; x++) {

                    int code = r.codes[y][x];

                    if (code < 0)
                        continue;

                    String value = label(mode, code);

                    require(!value.isEmpty(),
                            "Missing active key label");

                    double cx = r.x1 + (x + 0.5) * r.dx();
                    double cy = r.y1 + (y + 0.5) * r.dy();

                    double w = Math.min(58, r.dx() - 8);
                    double h = Math.min(46, r.dy() - 8);

                    if (r.cols == 1) {
                        w = 32;
                        h = 24;
                    }

                    require(w < r.dx() && h < r.dy(),
                            "Button exceeds click cell");

                    key(g, value, cx, cy, w, h);
                    activeKeys++;
                }
            }
        }

        if (!airbus) {

            // Preserve existing EXEC overlay placement.
            if (mode.equals("XPLANE")) {
                net.sourceforge.xhsi.flightdeck.cdu.StockCduRenderer
                    .drawExec(g, false);
            } else {
                g.setColor(new Color(23, 47, 31));
                g.fillRoundRect(383, 397, 38, 9, 4, 4);
            }

            if (mode.equals("XPLANE")
                    || mode.equals("ZIBO")) {

                offLamp(g,435,541,19,63,"MSG");

            } else {

                offLamp(g,25,541,19,63,"LNAV");
                offLamp(g,25,612,19,62,"VNAV");
                offLamp(g,435,541,19,63,"A/THR");
            }
        }

        g.dispose();

        return image;
    }

    private static void save(
            BufferedImage image, File path) throws Exception {

        require(ImageIO.write(image, "png", path),
                "PNG writer unavailable");

        System.out.println(
                "Generated: " + path.getName()
                + " " + image.getWidth()
                + "x" + image.getHeight());
    }

    public static void main(String[] args) throws Exception {

        File app = new File(args[0]);
        File cdu = new File(app, "flightdeck/cdu");
        File img = new File(cdu, "img");

        labelFont = Font.createFont(
                Font.TRUETYPE_FONT,
                new File(app, "flightdeck/B612-Bold.ttf"));

        require("0".equals(label("UFMC", 56)),
                "UFMC zero label mismatch");
        require("CLR".equals(label("UFMC", 67)),
                "UFMC clear label mismatch");
        require("DEL".equals(label("UFMC", 54)),
                "UFMC delete label mismatch");
        require("0".equals(label("XFMC", 67)),
                "XFMC zero label regression");
        require("CLR".equals(label("XFMC", 56)),
                "XFMC clear label regression");

        System.out.println("PASS: Five command-label checks");

        String[] modes = {
            "STATUS", "XPLANE", "ZIBO", "JAR",
            "QPAC", "XFMC", "UFMC"
        };

        String[] classes = {
            "CDUDefault", "CDUXPlane11", "CDUZiboMod737",
            "CDUJarDesign", "CDUQpac", "CDUXfmc", "CDUUfmc"
        };

        String[] lists = {
            "", "regions", "regions", "jar_a320_regions",
            "qpac_regions", "regions", "regions"
        };

        BufferedImage[] panels = new BufferedImage[7];

        for (int i = 0; i < modes.length; i++) {

            List<Region> regions = i == 0
                    ? new ArrayList<Region>()
                    : readRegions(
                        new File(cdu, classes[i] + ".java"),
                        lists[i]);

            testGeometry(regions);

            panels[i] = panel(modes[i], regions);

            save(panels[i], new File(img,
                    "community-"
                    + modes[i].toLowerCase(Locale.ROOT)
                    + ".png"));

            System.out.println(
                    "PASS: " + modes[i]
                    + " geometry and label generation");
        }

        // Private design preview at native panel resolution.
        BufferedImage preview = new BufferedImage(
                1920, 1680, BufferedImage.TYPE_INT_RGB);

        Graphics2D g = graphics(preview);

        g.setColor(new Color(12, 17, 22));
        g.fillRect(0,0,1920,1680);

        for (int i = 0; i < panels.length; i++) {

            int x = (i % 4) * 480;
            int y = (i / 4) * 840;

            g.setColor(TEXT);
            centered(g,modes[i],20f,x+240,y+18,440,30);

            g.drawImage(panels[i],x,y+35,null);
        }

        g.dispose();

        save(preview,new File(args[1]));

        System.out.println("ACTIVE KEY LABELS: " + activeKeys);
        System.out.println("GEOMETRY CHECKS PASSED: " + geometryChecks);
        System.out.println("PANEL GENERATION COMPLETE");
    }
}
/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Added during XHSI XP12 development.
 * Last recorded development change: 2026-12-05.
 * Existing copyright and license notices are preserved.
 */

/*
 * XHSI XP12 Community Edition
 * Original artwork generator, 2026-12-05.
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * No inherited image pixels are used.
 */
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public final class CommunityGraphics {

    private static Font labelFont;

    private static final Color GREEN =
            new Color(105, 255, 151);

    private static final Color AMBER =
            new Color(255, 196, 78);

    private static final Color DARK =
            new Color(15, 23, 30);

    private static Graphics2D graphics(BufferedImage image) {
        Graphics2D g = image.createGraphics();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        return g;
    }

    private static void centered(Graphics2D g, String text,
                                 float size, int x, int y) {

        g.setFont(labelFont.deriveFont(size));

        FontMetrics fm = g.getFontMetrics();

        g.drawString(text,
                x - fm.stringWidth(text) / 2f,
                y + (fm.getAscent() - fm.getDescent()) / 2f);
    }

    private static BufferedImage logo(int size) {

        BufferedImage image = new BufferedImage(
                size, size, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = graphics(image);
        g.scale(size / 64.0, size / 64.0);

        g.setColor(DARK);
        g.fillRoundRect(1, 1, 62, 62, 13, 13);

        g.setStroke(new BasicStroke(2.0f));
        g.setColor(new Color(86, 112, 129));
        g.drawRoundRect(2, 2, 60, 60, 12, 12);

        g.setColor(new Color(74, 163, 219));
        g.setStroke(new BasicStroke(2.5f));
        g.drawArc(12, 12, 40, 40, 0, 180);

        g.setColor(new Color(155, 113, 77));
        g.drawArc(12, 12, 40, 40, 180, 180);

        g.setColor(Color.WHITE);
        g.drawLine(11, 32, 24, 32);
        g.drawLine(40, 32, 53, 32);

        g.setColor(GREEN);
        g.setStroke(new BasicStroke(
                3.5f, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));

        Path2D chevron = new Path2D.Float();
        chevron.moveTo(20, 40);
        chevron.lineTo(32, 25);
        chevron.lineTo(44, 40);
        g.draw(chevron);

        g.fillOval(29, 42, 6, 6);

        g.dispose();

        return image;
    }

    private static BufferedImage annunciator(
            int width, int height, String text,
            Color active, boolean vertical) {

        BufferedImage image = new BufferedImage(
                width, height, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = graphics(image);

        g.setColor(DARK);
        g.fillRoundRect(
                0, 0, width, height, 5, 5);

        g.setColor(active);
        g.setStroke(new BasicStroke(1.3f));

        g.drawRoundRect(
                1, 1, width - 3, height - 3, 4, 4);

        g.translate(width / 2.0, height / 2.0);

        if (vertical) {
            g.rotate(-Math.PI / 2.0);
        }

        centered(g, text, vertical ? 12f : 16f, 0, 0);

        g.dispose();

        return image;
    }

    private static BufferedImage execLamp() {

        BufferedImage image = new BufferedImage(
                38, 9, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = graphics(image);

        g.setColor(new Color(24, 70, 38));
        g.fillRoundRect(0, 0, 38, 9, 4, 4);

        g.setColor(GREEN);
        g.fillRoundRect(2, 2, 34, 5, 3, 3);

        g.dispose();

        return image;
    }

    private static void save(
            BufferedImage image, File path) throws Exception {

        if (!ImageIO.write(image, "png", path)) {
            throw new IllegalStateException(
                    "PNG writer unavailable");
        }

        System.out.println(
                "Generated: " + path.getName()
                + " " + image.getWidth()
                + "x" + image.getHeight());
    }

    public static void main(String[] args) throws Exception {

        File app = new File(args[0]);

        File cdu = new File(app, "flightdeck/cdu/img");

        labelFont = Font.createFont(
                Font.TRUETYPE_FONT,
                new File(app, "flightdeck/B612-Bold.ttf"));

        String[] filenames = {
            "XHSI_logo32.png",
            "XHSI_logo64.png",
            "xfmc_2_ap_litv_m.png",
            "xfmc_2_athr_litv_m.png",
            "xfmc_2_exec_litv_m.png",
            "xfmc_2_lnav_litv_m.png",
            "xfmc_2_vnav_litv_m.png",
            "z737cdu_msg.png"
        };

        String[] captions = {
            "Application icon (32)",
            "Startup logo (64)",
            "AP",
            "A/THR",
            "EXEC",
            "LNAV",
            "VNAV",
            "MSG"
        };

        BufferedImage[] artwork = {
            logo(32),
            logo(64),
            annunciator(50, 37, "AP", GREEN, false),
            annunciator(19, 63, "A/THR", GREEN, true),
            execLamp(),
            annunciator(19, 63, "LNAV", GREEN, true),
            annunciator(19, 62, "VNAV", GREEN, true),
            annunciator(19, 63, "MSG", AMBER, true)
        };

        for (int i = 0; i < artwork.length; i++) {
            save(artwork[i],
                 new File(i < 2 ? app : cdu, filenames[i]));
        }

        BufferedImage preview = new BufferedImage(
                880, 430, BufferedImage.TYPE_INT_RGB);

        Graphics2D g = graphics(preview);

        g.setColor(new Color(20, 26, 33));
        g.fillRect(0, 0, 880, 430);

        g.setColor(Color.WHITE);
        centered(g, "XHSI XP12 Community Artwork",
                 24f, 440, 30);

        for (int i = 0; i < artwork.length; i++) {

            int x = 20 + (i % 4) * 215;
            int y = 60 + (i / 4) * 180;

            g.setColor(new Color(34, 42, 51));
            g.fillRoundRect(x, y, 200, 165, 8, 8);

            BufferedImage img = artwork[i];

            int w = img.getWidth() * 2;
            int h = img.getHeight() * 2;

            g.drawImage(img,
                    x + (200 - w) / 2,
                    y + 7 + (126 - h) / 2,
                    w, h, null);

            g.setColor(Color.WHITE);
            centered(g, captions[i], 15f,
                     x + 100, y + 148);
        }

        g.dispose();

        save(preview, new File(args[1]));

        System.out.println("ARTWORK GENERATION COMPLETE");
    }
}
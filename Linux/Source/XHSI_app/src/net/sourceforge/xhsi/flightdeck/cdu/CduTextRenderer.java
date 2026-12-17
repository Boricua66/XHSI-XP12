/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Added during XHSI XP12 development.
 * Last recorded development change: 2026-12-05.
 * Existing copyright and license notices are preserved.
 */

/*
 * XHSI XP12 Community Edition
 * Added 2026-12-05.
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Font-independent CDU entry-box rendering.
 */
package net.sourceforge.xhsi.flightdeck.cdu;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.font.TextHitInfo;
import java.awt.font.TextLayout;
import java.awt.geom.Rectangle2D;

final class CduTextRenderer {

    private static final char QUAD = '\u2395';

    private CduTextRenderer() {
    }

    static void draw(Graphics2D g, String text,
                     float x, float y) {

        // Preserve the existing rendering path for normal text.
        if (text.indexOf(QUAD) < 0) {
            g.drawString(text, x, y);
            return;
        }

        // Reserve one character position for each box.
        String masked = text.replace(QUAD, ' ');

        TextLayout layout = new TextLayout(
                masked, g.getFont(), g.getFontRenderContext());

        layout.draw(g, x, y);

        Graphics2D boxes = (Graphics2D) g.create();

        try {
            for (int i = 0; i < text.length(); i++) {

                if (text.charAt(i) != QUAD) {
                    continue;
                }

                float left = layout.getCaretInfo(
                        TextHitInfo.leading(i))[0];

                float right = layout.getCaretInfo(
                        TextHitInfo.trailing(i))[0];

                float advance = Math.abs(right - left);

                if (advance <= 0f) {
                    continue;
                }

                float side = Math.min(
                        advance * 0.78f,
                        g.getFont().getSize2D() * 0.65f);

                float boxX = x + Math.min(left, right)
                        + (advance - side) / 2f;

                boxes.setStroke(new BasicStroke(
                        Math.max(0.5f, side * 0.08f)));

                boxes.draw(new Rectangle2D.Float(
                        boxX, y - side, side, side));
            }
        } finally {
            boxes.dispose();
        }
    }
}
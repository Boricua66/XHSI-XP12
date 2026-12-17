/* Independently developed for XHSI XP12 Community Edition, BREL.
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package net.sourceforge.xhsi.flightdeck.nd;

import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Polygon;
import java.awt.RenderingHints;

/** Renders centered geographic cells using shared projected boundaries. */
public final class WeatherTileGeometry {
    private WeatherTileGeometry() {}
    public interface Sampler { float sample(float lat, float lon); }
    public interface Projector { void point(float lat, float lon, int[] xy); }
    public interface Colorizer { Paint paint(float level); }

    public static int draw(Graphics2D target, float south, float north,
            float west, float east, int nx, int ny, Sampler sampler,
            Projector projection, Colorizer colors) {
        if (!Float.isFinite(south) || !Float.isFinite(north) ||
            !Float.isFinite(west) || !Float.isFinite(east) ||
            north <= south || east <= west || south < -90 || north > 90 ||
            east - west >= 360 || nx < 1 || ny < 1 || nx > 320 || ny > 320) return 0;
        final double dy = ((double)north - south)/ny;
        final double dx = ((double)east - west)/nx;
        int[] x0 = new int[nx+1], y0 = new int[nx+1];
        int[] x1 = new int[nx+1], y1 = new int[nx+1];
        int[] xy = new int[2];
        int[] px = new int[4], py = new int[4];
        Graphics2D g = (Graphics2D)target.create();
        int count = 0;
        try {
            // Shared edges without antialias blending across unknown cells.
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            row(projection,south,west,dx,x0,y0,xy);
            for (int j=0;j<ny;j++) {
                row(projection,(float)(south+(j+1)*dy),west,dx,x1,y1,xy);
                float lat=(float)(south+(j+.5)*dy);
                for (int i=0;i<nx;i++) {
                    float lon=(float)(west+(i+.5)*dx);
                    float level=sampler.sample(lat,lon);
                    if (!(level>0) || !Float.isFinite(level)) continue;
                    Paint paint=colors.paint(level);
                    if (paint==null) continue;
                    px[0]=x0[i]; px[1]=x0[i+1]; px[2]=x1[i+1]; px[3]=x1[i];
                    py[0]=y0[i]; py[1]=y0[i+1]; py[2]=y1[i+1]; py[3]=y1[i];
                    g.setPaint(paint);
                    g.fillPolygon(px,py,4);
                    count++;
                }
                int[] t=x0; x0=x1; x1=t; t=y0; y0=y1; y1=t;
            }
        } finally { g.dispose(); }
        return count;
    }
    private static void row(Projector p,float lat,float west,double dx,
            int[] xs,int[] ys,int[] xy) {
        for(int i=0;i<xs.length;i++) {
            p.point(lat,(float)(west+i*dx),xy);
            xs[i]=xy[0]; ys[i]=xy[1];
        }
    }
}

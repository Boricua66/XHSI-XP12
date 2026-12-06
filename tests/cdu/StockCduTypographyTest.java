/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Added during XHSI XP12 development.
 * Last recorded development change: 2026-12-05.
 * Existing copyright and license notices are preserved.
 */

/*
 * XHSI XP12 Community Edition
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Measures rendered character occupancy and generates
 * representative CDU pages using the production renderer.
 */
package net.sourceforge.xhsi.flightdeck.cdu;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Locale;
import javax.imageio.ImageIO;

public final class StockCduTypographyTest {

    private static final Color CYAN =
        new Color(48,218,235);

    private static final Color MAGENTA =
        new Color(255,40,220);

    private static Font font;

    private static void require(boolean ok, String message) {
        if (!ok) {
            throw new AssertionError(message);
        }
    }

    private static void configure(Graphics2D g) {

        g.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setRenderingHint(
            RenderingHints.KEY_FRACTIONALMETRICS,
            RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    private static Rectangle2D screen(
            int w, int h, boolean only) {

        return StockCduRenderer.screenBounds(
            new Rectangle(8,8,w-16,h-16),8,only);
    }

    private static Rectangle measure(
            int w, int h, boolean only, boolean small,
            char character) {

        BufferedImage image = new BufferedImage(
            w,h,BufferedImage.TYPE_INT_RGB);

        Graphics2D g = image.createGraphics();
        configure(g);

        StockCduRenderer renderer =
            new StockCduRenderer(g,screen(w,h,only),font);

        g.setColor(Color.WHITE);

        renderer.drawRun(g,3,4,
            Character.toString(character),small,false);

        g.dispose();

        int left=w, right=-1, top=h, bottom=-1;

        for (int y=0; y<h; y++) {
            for (int x=0; x<w; x++) {

                if ((image.getRGB(x,y)&255) >= 64) {
                    left=Math.min(left,x);
                    right=Math.max(right,x);
                    top=Math.min(top,y);
                    bottom=Math.max(bottom,y);
                }
            }
        }

        require(right>=left && bottom>=top,
                "Character not visible: " + character);

        return new Rectangle(
            left,top,right-left+1,bottom-top+1);
    }

    private static void metrics(
            int w,int h,boolean only,boolean enforce) {

        Rectangle2D bounds=screen(w,h,only);

        double cell=bounds.getWidth()/24.0;
        double row=bounds.getHeight()/14.0;

        Rectangle normal=measure(w,h,only,false,'H');
        Rectangle small=measure(w,h,only,true,'H');

        Rectangle quad=measure(
            w,h,only,false,'\u2395');

        System.out.printf(Locale.ROOT,
            "%dx%d %-11s normal=%dx%d small=%dx%d "
            + "cell=%.2f row=%.2f "
            + "normal-height=%.1f%% normal-width=%.1f%%%n",
            w,h,only?"DisplayOnly":"FullPanel",
            normal.width,normal.height,
            small.width,small.height,
            cell,row,
            100*normal.height/row,
            100*normal.width/cell);

        if (enforce) {

            // Account for exceptionally tall or wide windows.
            double usableHeight=Math.min(row,cell*1.5);
            double usableWidth=Math.min(cell,row*0.9);

            require(normal.height+1 >= usableHeight*0.60,
                "Normal character height too small");

            require(normal.width+1 >= usableWidth*0.55,
                "Normal character width too small");

            require(small.height+1 >= usableHeight*0.45,
                "Small label height too small");

            require(small.width+1 >= usableWidth*0.40,
                "Small label width too small");

            require(normal.height <= row+1,
                "Normal character exceeds row height");

            require(normal.width <= cell+1,
                "Normal character exceeds column width");

            require(quad.width <= cell+1
                    && quad.height <= row+1,
                "Entry box exceeds its character cell");
        }
    }

    private static void line(
            Graphics2D g,StockCduRenderer r,
            int row,int col,String text,
            Color color,boolean small) {

        g.setColor(color);
        r.drawRun(g,row,col,text,small,false);
    }

    private static void right(
            Graphics2D g,StockCduRenderer r,
            int row,String text,Color color,boolean small) {

        line(g,r,row,24-text.length(),text,color,small);
    }

    private static BufferedImage page(
            int w,int h,int number) {

        BufferedImage image=new BufferedImage(
            w,h,BufferedImage.TYPE_INT_RGB);

        Graphics2D g=image.createGraphics();
        configure(g);

        Rectangle2D s=screen(w,h,false);

        g.setColor(new Color(8,14,15));
        g.fill(s);
        g.clip(s);

        StockCduRenderer r =
            new StockCduRenderer(g,s,font);

        Color white=Color.WHITE;

        if (number==0) {

            line(g,r,0,9,"STATUS",CYAN,false);
            line(g,r,1,1,"NAV DATA",CYAN,true);
            line(g,r,2,0,"WORLD [XPLANE]",white,false);
            line(g,r,3,1,"ACTIVE DATABASE",CYAN,true);
            line(g,r,4,0,"26NOV26 24DEC26",white,false);
            line(g,r,5,1,"SEC DATABASE",CYAN,true);
            line(g,r,6,0,"NOT AVAIL",white,false);
            line(g,r,7,1,"UTC",CYAN,true);
            right(g,r,7,"DATE",CYAN,true);
            line(g,r,8,0,"16:26",white,false);
            right(g,r,8,"05DEC26",white,false);
            line(g,r,9,1,"PROGRAM",CYAN,true);
            line(g,r,10,0,"X-PLANE 12.4.4",white,false);
            line(g,r,12,0,"<INDEX",white,false);
            right(g,r,12,"DATABASE>",white,false);

        } else if (number==1) {

            line(g,r,0,1,"ACT FPLN",CYAN,false);
            right(g,r,0,"1/4",CYAN,false);
            line(g,r,1,1,"ORIGIN",CYAN,true);
            line(g,r,1,10,"DIST",CYAN,true);
            right(g,r,1,"DEST",CYAN,true);
            line(g,r,2,0,"KSLC",white,false);
            line(g,r,2,10,"1762",white,true);
            right(g,r,2,"KJFK",white,false);
            line(g,r,3,1,"ROUTE",CYAN,true);
            line(g,r,4,0,"KSLCKJFK01",white,false);
            right(g,r,5,"ORIG RWY",CYAN,true);
            right(g,r,6,"RW34R",white,false);
            line(g,r,7,1,"VIA",CYAN,true);
            right(g,r,7,"TO",CYAN,true);
            line(g,r,8,0,"RUGGD3",MAGENTA,false);
            right(g,r,8,"RUGGD",MAGENTA,false);
            line(g,r,9,0,"--------------",CYAN,true);
            right(g,r,9,"FLT NO",CYAN,true);
            right(g,r,10,"------",white,false);
            line(g,r,12,0,"<ROUTE MENU",white,false);
            right(g,r,12,"VNAV>",white,false);

        } else if (number==2) {

            line(g,r,0,5,"ACT RTE LEGS",CYAN,false);
            right(g,r,0,"1/3",CYAN,false);

            String[] points={
                "RUGGD","EKR","HCT","OBH","JONZE"
            };

            String[] speeds={
                "250/10000","290/FL180","300/FL240",
                "300/FL350","300/FL350"
            };

            for (int i=0;i<points.length;i++) {

                line(g,r,1+i*2,1,
                    (12+i*7)+" NM",CYAN,true);

                line(g,r,2+i*2,0,
                    points[i],i==0?MAGENTA:white,false);

                right(g,r,2+i*2,speeds[i],
                    white,false);
            }

            line(g,r,12,0,"<RTE DATA",white,false);
            right(g,r,12,"STEP>",white,false);

        } else {

            line(g,r,0,1,"KSLC DEPART",CYAN,false);
            right(g,r,0,"1/2",CYAN,false);
            line(g,r,1,1,"SIDS",CYAN,true);
            line(g,r,1,8,"MOD FPLN",CYAN,true);
            right(g,r,1,"RWYS",CYAN,true);

            String[] sids={
                "CGULL1","DEZRT2","FFU9","RUGGD3","SLC4"
            };

            for (int i=0;i<sids.length;i++) {
                line(g,r,2+i*2,0,sids[i],white,false);
            }

            right(g,r,2,"<SEL>RW16R",white,false);
            line(g,r,11,0,
                "------------------------",CYAN,true);

            line(g,r,12,0,"<CANCEL MOD",white,false);
            right(g,r,12,"FPLN>",white,false);
        }

        line(g,r,13,0,"[",CYAN,false);
        right(g,r,13,"]",CYAN,false);

        if (number==2) {
            line(g,r,13,1,
                "\u2395\u2395\u2395\u2395",white,false);
        }

        g.dispose();

        int x=(int)Math.floor(s.getX());
        int y=(int)Math.floor(s.getY());

        int sw=(int)Math.ceil(s.getMaxX())-x;
        int sh=(int)Math.ceil(s.getMaxY())-y;

        return image.getSubimage(x,y,sw,sh);
    }

    private static void preview(
            File directory,String label,int w,int h)
            throws Exception {

        BufferedImage[] pages=new BufferedImage[4];

        for (int i=0;i<4;i++) {
            pages[i]=page(w,h,i);
        }

        int pw=pages[0].getWidth();
        int ph=pages[0].getHeight();

        BufferedImage sheet=new BufferedImage(
            2*pw+36,2*ph+90,
            BufferedImage.TYPE_INT_RGB);

        Graphics2D g=sheet.createGraphics();
        configure(g);

        g.setColor(new Color(26,32,38));
        g.fillRect(0,0,sheet.getWidth(),sheet.getHeight());

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif",Font.BOLD,14));

        g.drawString(label+" - "+w+"x"+h,12,20);

        String[] titles={"STATUS","FLIGHT PLAN","LEGS","DEPARTURE"};

        for (int i=0;i<4;i++) {

            int x=12+(i%2)*(pw+12);
            int y=48+(i/2)*(ph+30);

            g.drawString(titles[i],x,y-6);
            g.drawImage(pages[i],x,y,null);
        }

        g.dispose();

        File output=new File(directory,
            label+"-"+w+"x"+h+".png");

        ImageIO.write(sheet,"png",output);
    }

    public static void main(String[] args) throws Exception {

        File directory=new File(args[0]);
        String label=args[1];

        try (InputStream in=
            StockCduTypographyTest.class.getResourceAsStream(
                "/net/sourceforge/xhsi/flightdeck/B612Mono-Regular.ttf")) {

            require(in!=null,"B612 Mono resource missing");
            font=Font.createFont(Font.TRUETYPE_FONT,in);
        }

        boolean enforce=label.equals("Candidate6");

        int[][] sizes={
            {240,400},{360,600},{480,800},
            {720,1200},{592,592},{450,550}
        };

        for (int[] size:sizes) {
            metrics(size[0],size[1],false,enforce);
            metrics(size[0],size[1],true,enforce);
        }

        preview(directory,label,360,600);
        preview(directory,label,480,800);
        preview(directory,label,592,592);

        System.out.println(
            label+" TYPOGRAPHY MEASUREMENT COMPLETE");
    }
}
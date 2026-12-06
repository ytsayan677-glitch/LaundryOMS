package laundry.ui.widgets;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Small vector icon set drawn with Java2D (no image files needed). */
public final class Icons {
    private Icons() {
    }

    public static void draw(Graphics g0, String name, double x, double y, double s, Color c) {
        Graphics2D g = Theme.hints(g0.create());
        g.setColor(c);
        g.setStroke(new BasicStroke((float) Math.max(1.6, s / 11.0), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.translate(x, y);
        switch (name) {
            case "dashboard":
                for (int i = 0; i < 2; i++)
                    for (int j = 0; j < 2; j++)
                        g.draw(new RoundRectangle2D.Double(s * (.1 + .5 * i), s * (.1 + .5 * j), s * .36, s * .36, s * .1, s * .1));
                break;
            case "plus":
                g.draw(new Line2D.Double(s * .5, s * .18, s * .5, s * .82));
                g.draw(new Line2D.Double(s * .18, s * .5, s * .82, s * .5));
                break;
            case "orders":
                g.draw(new RoundRectangle2D.Double(s * .2, s * .1, s * .6, s * .8, s * .12, s * .12));
                g.draw(new Line2D.Double(s * .35, s * .36, s * .65, s * .36));
                g.draw(new Line2D.Double(s * .35, s * .54, s * .65, s * .54));
                g.draw(new Line2D.Double(s * .35, s * .72, s * .5, s * .72));
                break;
            case "users":
                g.draw(new Ellipse2D.Double(s * .32, s * .1, s * .36, s * .36));
                g.draw(new Arc2D.Double(s * .14, s * .55, s * .72, s * .7, 0, 180, Arc2D.OPEN));
                break;
            case "tag": {
                Path2D p = new Path2D.Double();
                p.moveTo(s * .12, s * .12);
                p.lineTo(s * .52, s * .12);
                p.lineTo(s * .9, s * .5);
                p.lineTo(s * .5, s * .9);
                p.lineTo(s * .12, s * .52);
                p.closePath();
                g.draw(p);
                g.fill(new Ellipse2D.Double(s * .27, s * .27, s * .12, s * .12));
                break;
            }
            case "logout": {
                Path2D p = new Path2D.Double();
                p.moveTo(s * .45, s * .15);
                p.lineTo(s * .2, s * .15);
                p.lineTo(s * .2, s * .85);
                p.lineTo(s * .45, s * .85);
                g.draw(p);
                g.draw(new Line2D.Double(s * .4, s * .5, s * .85, s * .5));
                g.draw(new Line2D.Double(s * .7, s * .33, s * .87, s * .5));
                g.draw(new Line2D.Double(s * .7, s * .67, s * .87, s * .5));
                break;
            }
            case "rupee": {
                g.setFont(Theme.font(Font.BOLD, (float) (s * .95)));
                FontMetrics fm = g.getFontMetrics();
                g.drawString("₹", (float) ((s - fm.stringWidth("₹")) / 2), (float) ((s + fm.getAscent() - fm.getDescent()) / 2));
                break;
            }
            case "clock":
                g.draw(new Ellipse2D.Double(s * .1, s * .1, s * .8, s * .8));
                g.draw(new Line2D.Double(s * .5, s * .5, s * .5, s * .28));
                g.draw(new Line2D.Double(s * .5, s * .5, s * .68, s * .6));
                break;
            case "check": {
                Path2D p = new Path2D.Double();
                p.moveTo(s * .2, s * .55);
                p.lineTo(s * .42, s * .75);
                p.lineTo(s * .8, s * .28);
                g.draw(p);
                break;
            }
            case "alert": {
                Path2D p = new Path2D.Double();
                p.moveTo(s * .5, s * .1);
                p.lineTo(s * .92, s * .86);
                p.lineTo(s * .08, s * .86);
                p.closePath();
                g.draw(p);
                g.draw(new Line2D.Double(s * .5, s * .4, s * .5, s * .62));
                g.fill(new Ellipse2D.Double(s * .46, s * .7, s * .08, s * .08));
                break;
            }
            case "search":
                g.draw(new Ellipse2D.Double(s * .12, s * .12, s * .55, s * .55));
                g.draw(new Line2D.Double(s * .6, s * .6, s * .88, s * .88));
                break;
            case "box": {
                g.draw(new RoundRectangle2D.Double(s * .15, s * .32, s * .7, s * .55, s * .08, s * .08));
                Path2D p = new Path2D.Double();
                p.moveTo(s * .15, s * .32);
                p.lineTo(s * .3, s * .12);
                p.lineTo(s * .7, s * .12);
                p.lineTo(s * .85, s * .32);
                g.draw(p);
                g.draw(new Line2D.Double(s * .5, s * .32, s * .5, s * .5));
                break;
            }
            case "wash":
                g.draw(new RoundRectangle2D.Double(s * .14, s * .06, s * .72, s * .88, s * .14, s * .14));
                g.draw(new Ellipse2D.Double(s * .27, s * .38, s * .46, s * .46));
                g.fill(new Ellipse2D.Double(s * .24, s * .17, s * .07, s * .07));
                g.fill(new Ellipse2D.Double(s * .36, s * .17, s * .07, s * .07));
                g.draw(new Line2D.Double(s * .56, s * .2, s * .74, s * .2));
                break;
            default:
                g.draw(new Ellipse2D.Double(s * .2, s * .2, s * .6, s * .6));
        }
        g.dispose();
    }

    /** Icon inside a soft coloured rounded square, handy for stat cards and dialogs. */
    public static class Bubble extends JComponent {
        private final String name;
        private final Color color;
        private final int size;

        public Bubble(String name, Color color, int size) {
            this.name = name;
            this.color = color;
            this.size = size;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.hints(g.create());
            g2.setColor(Theme.alpha(color, 30));
            g2.fill(new RoundRectangle2D.Double(0, 0, size, size, size * .34, size * .34));
            draw(g2, name, size * .26, size * .26, size * .48, color);
            g2.dispose();
        }
    }
}

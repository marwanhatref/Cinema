package com.cinema.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import javax.swing.Icon;



/** Colours and fonts shared by every screen of the application. */
public final class Theme {
    private Theme() { }

    public static final Color BG = new Color(11, 15, 35);
    public static final Color PANEL = new Color(22, 27, 57);
    public static final Color PANEL2 = new Color(30, 36, 73);
    public static final Color SIDEBAR = new Color(14, 18, 43);
    public static final Color BRAND_PANEL = new Color(17, 15, 48);

    public static final Color PURPLE = new Color(112, 55, 245);
    public static final Color PURPLE2 = new Color(145, 91, 255);
    public static final Color ACCENT = new Color(198, 164, 255);

    public static final Color TEXT = new Color(244, 242, 255);
    public static final Color MUTED = new Color(166, 169, 199);
    public static final Color GREEN = new Color(42, 194, 133);
    public static final Color RED = new Color(224, 76, 104);
    public static final Color LINE = new Color(55, 61, 103);
    public static final Color SELECTION = new Color(76, 55, 145);

    // Seat map colours (change SEAT_SELECTED to restyle the chosen seats everywhere).
    public static final Color SEAT_FREE = PANEL2;
    public static final Color SEAT_FREE_HOVER = new Color(46, 54, 108);
    public static final Color SEAT_FREE_BORDER = new Color(96, 104, 160);
    public static final Color SEAT_SELECTED = GREEN;
    public static final Color SEAT_SELECTED_TEXT = new Color(5, 25, 17);
    public static final Color SEAT_TAKEN = new Color(88, 36, 56);
    public static final Color SEAT_TAKEN_TEXT = new Color(232, 168, 184);

    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BOLD = new Font("Segoe UI", Font.BOLD, 13);

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    /**
     * Vector icons drawn with Java2D. They do not depend on any font, so they look the same on
     * every machine (text symbols such as "◉" or "⇥" show up as empty boxes when a font lacks them).
     */
    public static final class Icons {
        private Icons() { }

        /** A film reel, used as the My Cinema logo. */
        public static Icon reel(int size, Color color) {
            return new VectorIcon(size, color) {
                @Override void draw(Graphics2D g, double s) {
                    float stroke = (float) (s * 0.08);
                    g.setStroke(new BasicStroke(stroke));
                    double pad = s * 0.06 + stroke / 2.0;
                    g.draw(new Ellipse2D.Double(pad, pad, s - 2 * pad, s - 2 * pad));
                    double c = s / 2.0, hub = s * 0.07;
                    g.fill(new Ellipse2D.Double(c - hub, c - hub, hub * 2, hub * 2));
                    double ring = s * 0.24, hole = s * 0.085;
                    for (int i = 0; i < 5; i++) {
                        double a = Math.toRadians(-90 + 72 * i);
                        double hx = c + ring * Math.cos(a), hy = c + ring * Math.sin(a);
                        g.fill(new Ellipse2D.Double(hx - hole, hy - hole, hole * 2, hole * 2));
                    }
                }
            };
        }

        /** A door with an arrow leaving it, used for "Log out". */
        public static Icon logout(int size, Color color) {
            return new VectorIcon(size, color) {
                @Override void draw(Graphics2D g, double s) {
                    g.setStroke(new BasicStroke((float) (s * 0.1), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    Path2D door = new Path2D.Double();
                    door.moveTo(0.46 * s, 0.14 * s);
                    door.lineTo(0.16 * s, 0.14 * s);
                    door.lineTo(0.16 * s, 0.86 * s);
                    door.lineTo(0.46 * s, 0.86 * s);
                    g.draw(door);
                    g.draw(new Line2D.Double(0.38 * s, 0.5 * s, 0.88 * s, 0.5 * s));
                    Path2D head = new Path2D.Double();
                    head.moveTo(0.68 * s, 0.28 * s);
                    head.lineTo(0.88 * s, 0.5 * s);
                    head.lineTo(0.68 * s, 0.72 * s);
                    g.draw(head);
                }
            };
        }

        private abstract static class VectorIcon implements Icon {
            private final int size;
            private final Color color;

            VectorIcon(int size, Color color) {
                this.size = size;
                this.color = color;
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }

            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                g2.setColor(color);
                draw(g2, size);
                g2.dispose();
            }

            abstract void draw(Graphics2D g, double s);
        }
    }
}

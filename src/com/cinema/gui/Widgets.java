package com.cinema.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;



/** Custom Swing components and helpers: wrapped text, wrapping grid layout and poster loading. */
final class Widgets {
    private Widgets() { }

    /**
     * Text that is centred and wrapped onto at most {@code maxLines} lines inside a fixed box.
     * Anything that does not fit ends with "…". It is measured with the real font, so it never
     * gets clipped the way an HTML label can.
     */
    static final class CenteredText extends JComponent {
        private final String text;
        private final int maxLines;

        CenteredText(String text, int width, int height, int maxLines, Font font, Color color) {
            this.text = text == null ? "" : text;
            this.maxLines = Math.max(1, maxLines);
            setFont(font);
            setForeground(color);
            Dimension d = new Dimension(width, height);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
            setToolTipText(this.text);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            List<String> lines = wrap(fm, getWidth());
            int y = (getHeight() - fm.getHeight() * lines.size()) / 2 + fm.getAscent();
            for (String line : lines) {
                g2.drawString(line, (getWidth() - fm.stringWidth(line)) / 2, y);
                y += fm.getHeight();
            }
            g2.dispose();
        }

        private List<String> wrap(FontMetrics fm, int width) {
            List<String> lines = new ArrayList<>();
            StringBuilder current = new StringBuilder();
            for (String word : text.trim().split("\\s+")) {
                String candidate = current.length() == 0 ? word : current + " " + word;
                if (fm.stringWidth(candidate) <= width) {
                    current.setLength(0);
                    current.append(candidate);
                    continue;
                }
                if (current.length() > 0) {
                    lines.add(current.toString());
                    current.setLength(0);
                }
                String rest = word;                       // a single word wider than the box is split
                while (fm.stringWidth(rest) > width) {
                    int n = rest.length();
                    while (n > 1 && fm.stringWidth(rest.substring(0, n)) > width) n--;
                    lines.add(rest.substring(0, n));
                    rest = rest.substring(n);
                }
                current.append(rest);
            }
            if (current.length() > 0) lines.add(current.toString());
            if (lines.size() > maxLines) {
                String last = String.join(" ", lines.subList(maxLines - 1, lines.size()));
                lines = new ArrayList<>(lines.subList(0, maxLines - 1));
                lines.add(ellipsize(fm, last, width));
            }
            return lines;
        }

        private static String ellipsize(FontMetrics fm, String s, int width) {
            String ellipsis = "\u2026";
            while (s.length() > 1 && fm.stringWidth(s + ellipsis) > width) s = s.substring(0, s.length() - 1);
            return s.trim() + ellipsis;
        }
    }

    /** FlowLayout variant that wraps components to the available viewport width. */
    static class WrapLayout extends FlowLayout {
        WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override public Dimension preferredLayoutSize(Container target) { return layoutSize(target, true); }

        @Override public Dimension minimumLayoutSize(Container target) {
            Dimension d = layoutSize(target, false);
            d.width -= getHgap() + 1;
            return d;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                if (targetWidth == 0) {
                    Container parent = target.getParent();
                    targetWidth = parent == null ? 0 : parent.getSize().width;
                }
                if (targetWidth <= 0) targetWidth = Integer.MAX_VALUE;
                Insets insets = target.getInsets();
                int maxWidth = targetWidth - (insets.left + insets.right + getHgap() * 2);
                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0, rowHeight = 0;
                for (Component comp : target.getComponents()) {
                    if (!comp.isVisible()) continue;
                    Dimension d = preferred ? comp.getPreferredSize() : comp.getMinimumSize();
                    if (rowWidth > 0 && rowWidth + getHgap() + d.width > maxWidth) {
                        dim.width = Math.max(dim.width, rowWidth);
                        dim.height += rowHeight + getVgap();
                        rowWidth = 0;
                        rowHeight = 0;
                    }
                    if (rowWidth > 0) rowWidth += getHgap();
                    rowWidth += d.width;
                    rowHeight = Math.max(rowHeight, d.height);
                }
                dim.width = Math.max(dim.width, rowWidth);
                dim.height += rowHeight;
                dim.width += insets.left + insets.right + getHgap() * 2;
                dim.height += insets.top + insets.bottom + getVgap() * 2;
                return dim;
            }
        }
    }

    /** A scrollable, wrapping grid whose movie cards keep a compact fixed size. */
    static class WrapPanel extends JPanel implements Scrollable {
        WrapPanel() {
            super(new WrapLayout(FlowLayout.LEFT, 16, 16));
            setOpaque(false);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return new Dimension(900, 520); }

        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 24; }

        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(24, (orientation == SwingConstants.VERTICAL ? visibleRect.height : visibleRect.width) - 24);
        }

        @Override public boolean getScrollableTracksViewportWidth() { return true; }

        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** Loads movie posters from data/posters and scales them without distorting the aspect ratio. */
    static final class Posters {
        private static final Map<String, Icon> CACHE = new HashMap<>();

        private Posters() { }

        /** Returns the poster fitted (centred, ratio preserved) inside w x h, or null if there is none. */
        static Icon load(String fileName, int w, int h) {
            if (fileName == null || fileName.isBlank()) return null;
            File file = new File("data/posters", fileName);
            if (!file.isFile()) return null;
            String key = file.getAbsolutePath() + "|" + file.lastModified() + "|" + w + "x" + h;
            Icon cached = CACHE.get(key);
            if (cached != null) return cached;
            try {
                BufferedImage source = ImageIO.read(file);
                if (source == null) return null;
                double scale = Math.min((double) w / source.getWidth(), (double) h / source.getHeight());
                int dw = Math.max(1, (int) Math.round(source.getWidth() * scale));
                int dh = Math.max(1, (int) Math.round(source.getHeight() * scale));
                BufferedImage scaled = source;
                // Halve repeatedly first: one big jump down produces jagged edges.
                while (scaled.getWidth() / 2 >= dw && scaled.getHeight() / 2 >= dh)
                    scaled = resize(scaled, scaled.getWidth() / 2, scaled.getHeight() / 2);
                scaled = resize(scaled, dw, dh);

                BufferedImage canvas = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = canvas.createGraphics();
                g.setColor(Theme.PANEL2);
                g.fillRect(0, 0, w, h);
                g.drawImage(scaled, (w - dw) / 2, (h - dh) / 2, null);
                g.dispose();
                Icon icon = new ImageIcon(canvas);
                CACHE.put(key, icon);
                return icon;
            } catch (IOException e) {
                return null;
            }
        }

        private static BufferedImage resize(BufferedImage src, int w, int h) {
            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(src, 0, 0, w, h, null);
            g.dispose();
            return out;
        }
    }
}

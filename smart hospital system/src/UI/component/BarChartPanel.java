package UI.component;

import UI.theme.Theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public final class BarChartPanel extends JPanel {

    
    public record Series(String name, double[] values, Color color) {
        public Series {
            Objects.requireNonNull(name, "name");
            Objects.requireNonNull(values, "values");
            Objects.requireNonNull(color, "color");
        }
    }

    private static final int PAD_LEFT = 38;
    private static final int PAD_RIGHT = 12;
    private static final int PAD_TOP = 14;
    private static final int PAD_BOTTOM = 44;

    private List categories = List.of();
    private final List series = new ArrayList();
    private String emptyMessage = "No data for this period.";

    public BarChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(420, 220));
        getAccessibleContext().setAccessibleName("Bar chart");
    }

    
    public void setData(List categories, List newSeries) {
        for (Object value : newSeries) {
            Series s = (Series) value;
            if (s.values().length != categories.size()) {
                throw new IllegalArgumentException("Series '" + s.name() + "' has " + s.values().length
                        + " values but there are " + categories.size() + " categories");
            }
        }
        this.categories = List.copyOf(categories);
        this.series.clear();
        this.series.addAll(newSeries);
        getAccessibleContext().setAccessibleDescription(describe());
        repaint();
    }

    public void setEmptyMessage(String message) {
        this.emptyMessage = message;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(Theme.FONT_SMALL);
            FontMetrics fm = g2.getFontMetrics();

            double max = maxValue();
            if (categories.isEmpty() || max <= 0) {
                g2.setColor(Theme.TEXT_MUTED);
                int w = fm.stringWidth(emptyMessage);
                g2.drawString(emptyMessage, (getWidth() - w) / 2, getHeight() / 2);
                return;
            }

            int plotLeft = PAD_LEFT;
            int plotTop = PAD_TOP;
            int plotWidth = getWidth() - PAD_LEFT - PAD_RIGHT;
            int plotHeight = getHeight() - PAD_TOP - PAD_BOTTOM;
            if (plotWidth <= 0 || plotHeight <= 0) {
                return;
            }
            int baseline = plotTop + plotHeight;
            double axisMax = niceCeiling(max);

            // grid lines and y labels
            int steps = 4;
            for (int i = 0; i <= steps; i++) {
                int y = baseline - (int) Math.round(plotHeight * i / (double) steps);
                g2.setColor(Theme.BORDER);
                g2.drawLine(plotLeft, y, plotLeft + plotWidth, y);
                String label = formatValue(axisMax * i / steps);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString(label, plotLeft - 6 - fm.stringWidth(label), y + fm.getAscent() / 2 - 1);
            }

            // bars
            double slot = plotWidth / (double) categories.size();
            int barWidth = (int) Math.max(6, Math.min(44, slot * 0.55));
            for (int c = 0; c < categories.size(); c++) {
                int x = plotLeft + (int) Math.round(slot * c + (slot - barWidth) / 2);
                for (Object value : series) {
                    Series s = (Series) value;
                    int h = (int) Math.round(plotHeight * s.values()[c] / axisMax);
                    if (h <= 0) {
                        continue;
                    }
                    g2.setColor(s.color());
                    g2.fillRoundRect(x, baseline - h, barWidth, h, 8, 8);
                    if (h > 8) {
                        g2.fillRect(x, baseline - 8, barWidth, 8); // square off the bottom corners
                    }
                }
                String name = (String) categories.get(c);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString(name, x + (barWidth - fm.stringWidth(name)) / 2, baseline + fm.getAscent() + 6);
            }

            // legend
            int lx = plotLeft;
            int ly = getHeight() - 8;
            for (Object value : series) {
                Series s = (Series) value;
                g2.setColor(s.color());
                g2.fillRoundRect(lx, ly - 9, 10, 10, 3, 3);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString(s.name(), lx + 15, ly);
                lx += 15 + fm.stringWidth(s.name()) + 16;
            }
        } finally {
            g2.dispose();
        }
    }

    private double maxValue() {
        double max = 0;
        for (Object value : series) {
            Series s = (Series) value;
            for (double v : s.values()) {
                max = Math.max(max, v);
            }
        }
        return max;
    }

    
    static double niceCeiling(double value) {
        if (value <= 0) {
            return 1;
        }
        double exponent = Math.pow(10, Math.floor(Math.log10(value)));
        double fraction = value / exponent;
        double nice = fraction <= 1 ? 1 : fraction <= 2 ? 2 : fraction <= 5 ? 5 : 10;
        return nice * exponent;
    }

    private static String formatValue(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format("%.1f", v);
    }

    private String describe() {
        StringBuilder sb = new StringBuilder();
        for (Object value : series) {
            Series s = (Series) value;
            sb.append(s.name()).append(": ");
            for (int i = 0; i < categories.size(); i++) {
                sb.append((String) categories.get(i)).append(' ').append(formatValue(s.values()[i]));
                sb.append(i < categories.size() - 1 ? ", " : ". ");
            }
        }
        return sb.toString();
    }
}

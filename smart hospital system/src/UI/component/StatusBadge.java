package UI.component;

import UI.theme.Theme;
import common.NamedValue;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Locale;


public final class StatusBadge extends JLabel {

    
    public static final class Kind extends NamedValue {
        public static final Kind SUCCESS = new Kind("SUCCESS", new Color(0xE3F5EC), new Color(0x1F7A4F));
        public static final Kind WARNING = new Kind("WARNING", new Color(0xFFF1DC), new Color(0xB86A0B));
        public static final Kind DANGER = new Kind("DANGER", new Color(0xFCE6E5), new Color(0xB3322E));
        public static final Kind INFO = new Kind("INFO", new Color(0xE2EEFB), new Color(0x1D5FA8));
        public static final Kind NEUTRAL = new Kind("NEUTRAL", new Color(0xECEFF3), new Color(0x4F5F73));

        private final Color background;
        private final Color foreground;

        private Kind(String name, Color background, Color foreground) {
            super(name);
            this.background = background;
            this.foreground = foreground;
        }

        public Color background() {
            return background;
        }

        public Color foreground() {
            return foreground;
        }
    }

    private Kind kind = Kind.NEUTRAL;

    public StatusBadge() {
        this("", Kind.NEUTRAL);
    }

    public StatusBadge(String text) {
        this(text, kindFor(text));
    }

    public StatusBadge(String text, Kind kind) {
        super(text, CENTER);
        setOpaque(false);
        setFont(Theme.FONT_SMALL.deriveFont(java.awt.Font.BOLD));
        setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        setStatus(text, kind);
    }

    public void setStatus(String text, Kind kind) {
        this.kind = kind == null ? Kind.NEUTRAL : kind;
        setText(text);
        setForeground(this.kind.foreground());
        getAccessibleContext().setAccessibleName("Status: " + text);
        repaint();
    }

    
    public void setStatus(String text) {
        setStatus(text, kindFor(text));
    }

    public Kind getKind() {
        return kind;
    }

    
    public static Kind kindFor(String status) {
        if (status == null) {
            return Kind.NEUTRAL;
        }
        String s = status.trim().toUpperCase(Locale.ROOT).replace(' ', '_').replace('-', '_');
        switch (s) {
            case "COMPLETED", "PAID", "ACTIVE", "IN_STOCK", "DONE", "DISPENSED", "SUCCESS":
                return Kind.SUCCESS;
            case "IN_PROGRESS", "PARTIALLY_PAID", "LOW_STOCK", "CALLED", "PARTIAL", "PARTIALLY_DISPENSED",
                 "NO_RESPONSE", "IN_CONSULTATION", "WARNING":
                return Kind.WARNING;
            case "CANCELLED", "UNPAID", "INACTIVE", "OUT_OF_STOCK", "NO_SHOW", "REJECTED", "URGENT", "ERROR":
                return Kind.DANGER;
            case "BOOKED", "CHECKED_IN", "WAITING", "PENDING", "UPCOMING", "HIGH", "INFO":
                return Kind.INFO;
            default:
                return Kind.NEUTRAL;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(kind.background());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}

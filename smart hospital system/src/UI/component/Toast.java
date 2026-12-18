package UI.component;

import UI.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;


public final class Toast {

    private static final int VISIBLE_MILLIS = 3500;
    private static final int MARGIN = 24;

    private Toast() {
    }

    public static void success(Component anchor, String message) {
        show(anchor, message, StatusBadge.Kind.SUCCESS);
    }

    public static void error(Component anchor, String message) {
        show(anchor, message, StatusBadge.Kind.DANGER);
    }

    public static void warning(Component anchor, String message) {
        show(anchor, message, StatusBadge.Kind.WARNING);
    }

    public static void info(Component anchor, String message) {
        show(anchor, message, StatusBadge.Kind.INFO);
    }

    
    public static void show(Component anchor, String message, StatusBadge.Kind kind) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> show(anchor, message, kind));
            return;
        }
        Window owner = anchor == null ? null : SwingUtilities.getWindowAncestor(anchor);
        if (owner == null && anchor instanceof Window w) {
            owner = w;
        }
        if (owner == null || !owner.isShowing()) {
            return; 
        }

        JWindow window = new JWindow(owner);
        window.setFocusableWindowState(false);
        window.setContentPane(new ToastPanel(message, kind));
        window.pack();
        Dimension size = window.getSize();
        window.setLocation(
                owner.getX() + owner.getWidth() - size.width - MARGIN,
                owner.getY() + owner.getHeight() - size.height - MARGIN);
        window.setVisible(true);

        Timer timer = new Timer(VISIBLE_MILLIS, e -> window.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    private static final class ToastPanel extends JPanel {
        private final StatusBadge.Kind kind;

        ToastPanel(String message, StatusBadge.Kind kind) {
            this.kind = kind;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
            JLabel label = new JLabel(message);
            label.setFont(Theme.FONT_BOLD);
            label.setForeground(kind.foreground());
            add(label);
            getAccessibleContext().setAccessibleName("Notification: " + message);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(kind.background());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(kind.foreground());
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            } finally {
                g2.dispose();
            }
        }
    }
}

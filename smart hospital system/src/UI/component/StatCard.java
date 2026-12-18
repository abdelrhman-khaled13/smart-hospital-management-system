package UI.component;

import UI.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;


public final class StatCard extends JPanel {

    private final JLabel titleLabel = new JLabel();
    private final JLabel valueLabel = new JLabel();
    private final JLabel noteLabel = new JLabel();

    public StatCard(String title, Color accent) {
        this(title, "-", "", accent);
    }

    public StatCard(String title, String value, String note, Color accent) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(Theme.SPACE_MD, Theme.SPACE_MD, Theme.SPACE_MD, Theme.SPACE_MD));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.X_AXIS));
        top.add(new Marker(accent));
        top.add(Box.createHorizontalStrut(Theme.SPACE_SM));
        titleLabel.setFont(Theme.FONT_BOLD);
        titleLabel.setForeground(Theme.TEXT);
        top.add(titleLabel);
        top.add(Box.createHorizontalGlue());
        top.setAlignmentX(LEFT_ALIGNMENT);

        valueLabel.setFont(Theme.FONT_STAT);
        valueLabel.setForeground(Theme.TEXT);
        valueLabel.setAlignmentX(LEFT_ALIGNMENT);

        noteLabel.setFont(Theme.FONT_SMALL);
        noteLabel.setForeground(Theme.TEXT_MUTED);
        noteLabel.setAlignmentX(LEFT_ALIGNMENT);

        add(top);
        add(Box.createVerticalStrut(Theme.SPACE_SM));
        add(valueLabel);
        add(noteLabel);

        titleLabel.setText(title);
        setValue(value);
        setNote(note);
        setPreferredSize(new Dimension(190, 110));
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
        refreshAccessibility();
    }

    public void setValue(String value) {
        valueLabel.setText(value);
        refreshAccessibility();
    }

    public void setNote(String note) {
        noteLabel.setText(note == null || note.isEmpty() ? " " : note);
        refreshAccessibility();
    }

    public String getValue() {
        return valueLabel.getText();
    }

    private void refreshAccessibility() {
        getAccessibleContext().setAccessibleName(titleLabel.getText() + ": " + valueLabel.getText());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.SURFACE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.CARD_ARC, Theme.CARD_ARC);
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.CARD_ARC, Theme.CARD_ARC);
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }

    
    private static final class Marker extends JComponent {
        private final Color color;

        Marker(Color color) {
            this.color = color;
            Dimension size = new Dimension(18, 18);
            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 7, 7);
            } finally {
                g2.dispose();
            }
        }
    }
}

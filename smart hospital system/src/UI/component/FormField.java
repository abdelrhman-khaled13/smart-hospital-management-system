package UI.component;

import UI.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.text.JTextComponent;
import java.awt.Dimension;


public final class FormField extends JPanel {

    private final String labelText;
    private final JLabel label = new JLabel();
    private final JLabel errorLabel = new JLabel(" ");
    private final JComponent input;
    private final Border normalBorder;
    private boolean required;

    public FormField(String labelText, JComponent input) {
        this.labelText = labelText;
        this.input = input;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        label.setFont(Theme.FONT_SMALL.deriveFont(java.awt.Font.BOLD));
        label.setForeground(Theme.TEXT);
        label.setLabelFor(input);
        label.setAlignmentX(LEFT_ALIGNMENT);

        input.setAlignmentX(LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, input.getPreferredSize().height));
        normalBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8));
        if (input instanceof JTextComponent || input instanceof JComboBox<?>) {
            input.setBorder(input instanceof JComboBox<?> ? BorderFactory.createLineBorder(Theme.BORDER) : normalBorder);
        }

        errorLabel.setFont(Theme.FONT_SMALL);
        errorLabel.setForeground(Theme.RED);
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);

        add(label);
        add(javax.swing.Box.createVerticalStrut(Theme.SPACE_XS));
        add(input);
        add(errorLabel);
        refreshLabel();
    }

    public static FormField text(String label, int columns) {
        return new FormField(label, new JTextField(columns));
    }

    public static FormField combo(String label, Object... items) {
        return new FormField(label, new JComboBox<>(items));
    }

    
    public FormField required() {
        this.required = true;
        refreshLabel();
        return this;
    }

    public JComponent input() {
        return input;
    }

    
    public String value() {
        if (input instanceof JTextComponent text) {
            return text.getText().trim();
        }
        if (input instanceof JComboBox<?> combo) {
            Object selected = combo.getSelectedItem();
            return selected == null ? "" : selected.toString().trim();
        }
        return "";
    }

    public void setValue(String value) {
        if (input instanceof JTextComponent text) {
            text.setText(value == null ? "" : value);
        } else if (input instanceof JComboBox<?> combo) {
            combo.setSelectedItem(value);
        }
    }

    public void setError(String message) {
        if (message == null || message.isBlank()) {
            clearError();
            return;
        }
        errorLabel.setText(message);
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.RED),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        input.getAccessibleContext().setAccessibleDescription("Error: " + message);
    }

    public void clearError() {
        errorLabel.setText(" ");
        input.setBorder(input instanceof JComboBox<?> ? BorderFactory.createLineBorder(Theme.BORDER) : normalBorder);
        input.getAccessibleContext().setAccessibleDescription(null);
    }

    public boolean hasError() {
        return !errorLabel.getText().isBlank();
    }

    public String getErrorMessage() {
        return errorLabel.getText().trim();
    }

    private void refreshLabel() {
        label.setText(required ? labelText + " *" : labelText);
        input.getAccessibleContext().setAccessibleName(required ? labelText + " (required)" : labelText);
    }
}

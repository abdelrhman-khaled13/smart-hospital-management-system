package UI.component;

import javax.swing.JOptionPane;
import java.awt.Component;


public final class ConfirmDialog {

    private static final String KEEP = "Cancel";

    private ConfirmDialog() {
    }

    
    public static boolean confirm(Component parent, String title, String message) {
        return ask(parent, title, message, "Confirm", JOptionPane.QUESTION_MESSAGE, 0);
    }

    
    public static boolean confirmDestructive(Component parent, String title, String message, String actionLabel) {
        return ask(parent, title, message, actionLabel, JOptionPane.WARNING_MESSAGE, 1);
    }

    private static boolean ask(Component parent, String title, String message, String actionLabel,
                               int messageType, int defaultIndex) {
        Object[] options = {actionLabel, KEEP};
        int choice = JOptionPane.showOptionDialog(parent, message, title,
                JOptionPane.DEFAULT_OPTION, messageType, null, options, options[defaultIndex]);
        return choice == 0;
    }
}

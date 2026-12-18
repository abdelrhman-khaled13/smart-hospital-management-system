package UI.mainframe;

import UI.theme.Theme;
import UI.consultation.ConsultationPanel;
import UI.pharmacy.PharmacyPanel;
import UI.billing.BillingPanel;
import UI.reports.ReportsPanel;
import UI.screen.dashboard.DashboardPanel;
import UI.screen.patients.PatientsPanel;
import UI.screen.appointments.AppointmentsPanel;
import UI.screen.queue.QueuePanel;
import UI.screen.doctors.DoctorsPanel;
import UI.screen.users.UsersPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;


public final class Navigator {

    
    public record Destination(String id, String title, String subtitle, String icon,
                              Supplier factory, BooleanSupplier visible) {
        public Destination {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(title, "title");
            Objects.requireNonNull(factory, "factory");
            subtitle = subtitle == null ? "" : subtitle;
            icon = icon == null ? "" : icon;
            visible = visible == null ? () -> true : visible;
        }

        
        public Destination(String id, String title, String subtitle, String icon,
                           Supplier factory) {
            this(id, title, subtitle, icon, factory, () -> true);
        }
    }

    
    public interface ScreenLifecycle {
        
        void onShow();

        default void onHide() {
        }
    }

    @FunctionalInterface
    public interface DestinationListener {
        void destinationChanged(Destination destination);
    }

    private final Map destinations = new LinkedHashMap();
    private final Map screens = new LinkedHashMap();
    private final Map buttons = new LinkedHashMap();
    private final List listeners = new ArrayList();

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel menu = new JPanel();
    private final ButtonGroup group = new ButtonGroup();

    private String currentId;

    public Navigator() {
        content.setOpaque(false);
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.getAccessibleContext().setAccessibleName("Main navigation");

        register(new Destination("overview", "Overview", "Hospital activity at a glance", "⌂", DashboardPanel::new));
        register(new Destination("patients", "Patients", "Register and find patients", "♙", PatientsPanel::new));
        register(new Destination("appointments", "Appointments", "Book and manage appointments", "▦", AppointmentsPanel::new));
        register(new Destination("queue", "Patient Queue", "Check in and call waiting patients", "☰", QueuePanel::new));
        register(new Destination("doctors", "Doctors", "Manage doctors and departments", "⚕", DoctorsPanel::new));
        register(new Destination("users", "Users", "Manage staff accounts", "♧", UsersPanel::new));

        register(new Destination(
                "consultation",
                "Consultation",
                "Complete consultations and visits",
                "",
                ConsultationPanel::new));
        register(new Destination(
                "pharmacy",
                "Pharmacy",
                "Dispense medication and manage stock",
                "",
                PharmacyPanel::new));
        register(new Destination(
                "billing",
                "Billing",
                "Manage invoices and payments",
                "",
                BillingPanel::new));
        register(new Destination(
                "reports",
                "Reports",
                "View hospital reports",
                "",
                ReportsPanel::new));
    }

    // ---- registration ----

    
    public void register(Destination destination) {
        if (destinations.containsKey(destination.id())) {
            throw new IllegalArgumentException("Screen already registered: " + destination.id());
        }
        destinations.put(destination.id(), destination);

        JToggleButton button = new MenuButton(destination);
        button.addActionListener(e -> navigateTo(destination.id()));
        group.add(button);
        buttons.put(destination.id(), button);
        menu.add(button);
        menu.add(Box.createVerticalStrut(2));
        refreshMenu();
    }

    public void replaceFactory(
            String id,
            Supplier factory) {
        Destination current = (Destination) destinations.get(id);
        if (current == null) {
            throw new IllegalArgumentException("Unknown screen: " + id);
        }
        Objects.requireNonNull(factory, "factory");
        destinations.put(id, new Destination(
        current.id(), current.title(), current.subtitle(), current.icon(),
        factory::get, current.visible()));
    }

    public void setVisibleWhen(String id, BooleanSupplier visible) {
        Destination current = (Destination) destinations.get(id);
        if (current == null) throw new IllegalArgumentException("Unknown screen: " + id);
        Objects.requireNonNull(visible, "visible");
        destinations.put(id, new Destination(current.id(), current.title(), current.subtitle(), current.icon(),
                current.factory(), visible));
        refreshMenu();
    }

    public void addListener(DestinationListener listener) {
        listeners.add(listener);
    }

    // ---- navigation ----

   
    public boolean navigateTo(String id) {
        Destination destination = (Destination) destinations.get(id);
        if (destination == null) {
            throw new IllegalArgumentException("Unknown screen: " + id);
        }
        if (!destination.visible().getAsBoolean()) {
            return false;
        }
        if (id.equals(currentId)) {
            notifyShown(id);
            return true;
        }
        JComponent previous = currentId == null ? null : (JComponent) screens.get(currentId);
        if (previous instanceof ScreenLifecycle lifecycle) {
            lifecycle.onHide();
        }

        JComponent screen = (JComponent) screens.get(id);
        if (screen == null) {
            screen = (JComponent) destination.factory().get();
            screens.put(id, screen);
            content.add(screen, id);
        }
        currentId = id;
        cards.show(content, id);
        ((JToggleButton) buttons.get(id)).setSelected(true);
        notifyShown(id);
        for (Object value : listeners) {
            ((DestinationListener) value).destinationChanged(destination);
        }
        return true;
    }

    
    public boolean navigateToFirstVisible() {
        for (Object value : destinations.values()) {
            Destination destination = (Destination) value;
            if (destination.visible().getAsBoolean()) {
                return navigateTo(destination.id());
            }
        }
        return false;
    }

    public String currentId() {
        return currentId;
    }

    public Destination current() {
        return currentId == null ? null : (Destination) destinations.get(currentId);
    }

    
    public void refreshMenu() {
        for (Object value : destinations.entrySet()) {
            Map.Entry entry = (Map.Entry) value;
            Destination destination = (Destination) entry.getValue();
            boolean visible = destination.visible().getAsBoolean();
            JToggleButton button = (JToggleButton) buttons.get(entry.getKey());
            button.setVisible(visible);
        }
        if (currentId != null && !((Destination) destinations.get(currentId)).visible().getAsBoolean()) {
            currentId = null;
        }
        menu.revalidate();
        menu.repaint();
    }

    
    public void reset() {
        JComponent shown = currentId == null ? null : (JComponent) screens.get(currentId);
        if (shown instanceof ScreenLifecycle lifecycle) {
            lifecycle.onHide();
        }
        screens.clear();
        content.removeAll();
        currentId = null;
        group.clearSelection();
        content.revalidate();
        content.repaint();
    }

    // ---- components for MainFrame ----

    JComponent menuComponent() {
        return menu;
    }

    JComponent contentComponent() {
        return content;
    }

    private void notifyShown(String id) {
        if (screens.get(id) instanceof ScreenLifecycle lifecycle) {
            lifecycle.onShow();
        }
    }

    
    private static final class MenuButton extends JToggleButton {
        private boolean hover;

        MenuButton(Destination destination) {
            super(destination.icon().isEmpty() ? destination.title() : destination.icon() + "   " + destination.title());
            setUI(new BasicToggleButtonUI());
            setFont(Theme.FONT_BOLD);
            setForeground(Theme.TEXT_ON_DARK);
            setBackground(Theme.NAVY);
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setToolTipText(destination.subtitle().isEmpty() ? destination.title() : destination.subtitle());
            getAccessibleContext().setAccessibleName(destination.title());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (isSelected()) {
                g.setColor(Theme.NAVY_SELECTED);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Theme.TEAL);
                g.fillRect(0, 0, 4, getHeight());
            } else if (hover) {
                g.setColor(Theme.NAVY_HOVER);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
            super.paintComponent(g);
        }
    }
}

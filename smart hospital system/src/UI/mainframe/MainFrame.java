package UI.mainframe;

import UI.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JButton;


public final class MainFrame extends JFrame {
    @FunctionalInterface
    public interface SignOutAction {
        void run();
    }

    private static final String CARD_LOGIN = "login";
    private static final String CARD_APP = "app";

    private final Navigator navigator = new Navigator();
    private final CardLayout rootCards = new CardLayout();
    private final JPanel root = new JPanel(rootCards);
    private final JPanel loginHost = new JPanel(new BorderLayout());

    private final JLabel screenTitle = Theme.titleLabel(" ");
    private final JLabel screenSubtitle = Theme.mutedLabel(" ");
    private final JLabel userName = new JLabel(" ");
    private final JLabel userRole = new JLabel(" ");
    private final JButton signOutButton = Theme.secondaryButton("Sign out");

    private SignOutAction onSignOut = () -> { };

    public MainFrame(String applicationName) {
        super(applicationName);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 640));
        setSize(1280, 800);
        setLocationRelativeTo(null);

        loginHost.setBackground(Theme.BACKGROUND);
        root.add(loginHost, CARD_LOGIN);
        root.add(buildApplicationLayout(applicationName), CARD_APP);
        setContentPane(root);

        navigator.addListener(destination -> setScreenTitle(destination.title(), destination.subtitle()));
        signOutButton.addActionListener(e -> onSignOut.run());
    }

    public Navigator navigator() {
        return navigator;
    }

    // ---- switching between login and application ----

    
    public void showLogin(JComponent loginPanel) {
        loginHost.removeAll();
        loginHost.add(loginPanel, BorderLayout.CENTER);
        loginHost.revalidate();
        loginHost.repaint();
        rootCards.show(root, CARD_LOGIN);
        setScreenTitle(" ", " ");
    }

    
    public void showApplication() {
        navigator.refreshMenu();
        rootCards.show(root, CARD_APP);
        if (navigator.currentId() == null) {
            navigator.navigateToFirstVisible();
        }
    }

    // ---- header and sidebar information ----

    public void setScreenTitle(String title, String subtitle) {
        screenTitle.setText(title == null || title.isEmpty() ? " " : title);
        screenSubtitle.setText(subtitle == null || subtitle.isEmpty() ? " " : subtitle);
    }

    
    public void setSessionInfo(String displayName, String roleLabel) {
        userName.setText(displayName == null ? " " : displayName);
        userRole.setText(roleLabel == null ? " " : roleLabel);
        userName.getAccessibleContext().setAccessibleName("Signed in as " + displayName);
    }

    
    public void setOnSignOut(SignOutAction action) {
        this.onSignOut = action == null ? () -> { } : action;
    }

    public static void showStartupError(String message) {
        javax.swing.JOptionPane.showMessageDialog(
                null,
                message == null ? "The hospital system could not be initialized." : message,
                "Startup failed",
                javax.swing.JOptionPane.ERROR_MESSAGE);
    }

    public void showStorageWarnings(String[] warnings) {
        javax.swing.JOptionPane.showMessageDialog(
                this,
                String.join("\n", warnings),
                "Data recovery notice",
                javax.swing.JOptionPane.WARNING_MESSAGE);
    }

    // ---- layout ----

    private JComponent buildApplicationLayout(String applicationName) {
        JPanel layout = new JPanel(new BorderLayout());
        layout.add(buildSidebar(applicationName), BorderLayout.WEST);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(14, Theme.SPACE_LG, 12, Theme.SPACE_LG)));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(screenTitle);
        titles.add(screenSubtitle);
        header.add(titles, BorderLayout.WEST);

        JComponent content = navigator.contentComponent();
        content.setBorder(BorderFactory.createEmptyBorder(Theme.SPACE_MD, Theme.SPACE_LG, Theme.SPACE_LG, Theme.SPACE_LG));

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BACKGROUND);
        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        layout.add(main, BorderLayout.CENTER);
        return layout;
    }

    private JComponent buildSidebar(String applicationName) {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.NAVY);
        sidebar.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 0));

        JLabel brand = new JLabel("+  " + applicationName);
        brand.setFont(Theme.FONT_SECTION);
        brand.setForeground(Theme.TEXT_ON_DARK);
        JLabel tagline = new JLabel("HOSPITAL SYSTEM");
        tagline.setFont(Theme.FONT_SMALL);
        tagline.setForeground(Theme.TEXT_ON_DARK_MUTED);
        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setBorder(BorderFactory.createEmptyBorder(Theme.SPACE_LG, 16, Theme.SPACE_LG, 16));
        brand.setAlignmentX(LEFT_ALIGNMENT);
        tagline.setAlignmentX(LEFT_ALIGNMENT);
        brandBox.add(brand);
        brandBox.add(tagline);

        userName.setFont(Theme.FONT_BOLD);
        userName.setForeground(Theme.TEXT_ON_DARK);
        userRole.setFont(Theme.FONT_SMALL);
        userRole.setForeground(Theme.TEXT_ON_DARK_MUTED);
        userName.setAlignmentX(LEFT_ALIGNMENT);
        userRole.setAlignmentX(LEFT_ALIGNMENT);
        signOutButton.setAlignmentX(LEFT_ALIGNMENT);
        JPanel userBox = new JPanel();
        userBox.setOpaque(false);
        userBox.setLayout(new BoxLayout(userBox, BoxLayout.Y_AXIS));
        userBox.setBorder(BorderFactory.createEmptyBorder(Theme.SPACE_MD, 16, Theme.SPACE_MD, 16));
        userBox.add(userName);
        userBox.add(userRole);
        userBox.add(Box.createVerticalStrut(Theme.SPACE_SM));
        userBox.add(signOutButton);

        sidebar.add(brandBox, BorderLayout.NORTH);
        sidebar.add(navigator.menuComponent(), BorderLayout.CENTER);
        sidebar.add(userBox, BorderLayout.SOUTH);
        return sidebar;
    }

}

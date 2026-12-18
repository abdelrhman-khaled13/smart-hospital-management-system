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
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;


public final class MainFrame extends JFrame {

    private static final String CARD_LOGIN = "login";
    private static final String CARD_APP = "app";

    private final Navigator navigator = new Navigator();
    private final CardLayout rootCards = new CardLayout();
    private final JPanel root = new JPanel(rootCards);
    private final JPanel loginHost = new JPanel(new BorderLayout());

    private final JLabel screenTitle = Theme.titleLabel(" ");
    private final JLabel screenSubtitle = Theme.mutedLabel(" ");
    private final OnlineIndicator onlineIndicator = new OnlineIndicator();
    private final JLabel userName = new JLabel(" ");
    private final JLabel userRole = new JLabel(" ");
    private final JButton signOutButton = Theme.secondaryButton("Sign out");

    private Runnable onSignOut = () -> { };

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

    
    public void setOnSignOut(Runnable action) {
        this.onSignOut = action == null ? () -> { } : action;
    }

    
    public void setOnline(boolean online) {
        onlineIndicator.setOnline(online);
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
        header.add(onlineIndicator, BorderLayout.EAST);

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

    
    private static final class OnlineIndicator extends JPanel {
        private boolean online = true;

        OnlineIndicator() {
            setOpaque(false);
            setPreferredSize(new Dimension(92, 28));
            getAccessibleContext().setAccessibleName("Connection status: Online");
        }

        void setOnline(boolean online) {
            this.online = online;
            getAccessibleContext().setAccessibleName("Connection status: " + (online ? "Online" : "Offline"));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                Color dot = online ? Theme.GREEN : Theme.RED;
                g2.setColor(new Color(0xEEF3F8));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                g2.setColor(dot);
                g2.fillOval(12, getHeight() / 2 - 4, 8, 8);
                g2.setFont(Theme.FONT_SMALL.deriveFont(java.awt.Font.BOLD));
                g2.setColor(dot);
                g2.drawString(online ? "Online" : "Offline", 28, getHeight() / 2 + 4);
            } finally {
                g2.dispose();
            }
        }
    }
}

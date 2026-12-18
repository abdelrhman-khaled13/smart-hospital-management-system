public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            AppContext appContext = new AppContext();
            UI.mainframe.MainFrame mainFrame =
                    new UI.mainframe.MainFrame("Smart Hospital");
            appContext.configureNavigator(mainFrame.navigator());
            UI.screen.login.LoginPanel loginPanel = new UI.screen.login.LoginPanel();
            UI.screen.login.LoginPresenter loginPresenter =
                    new UI.screen.login.LoginPresenter(loginPanel, appContext.authService());
            final boolean[] startupWarningsShown = {false};
            loginPresenter.setOnLoginSuccess(() -> {
                domain.people.UserAccount user = appContext.authService().currentUser();
                if (user != null) mainFrame.setSessionInfo(user.getDisplayName(), user.getRole().displayName());
                mainFrame.showApplication();
                String[] warnings = appContext.storageWarnings();
                if (!startupWarningsShown[0] && warnings.length > 0) {
                    startupWarningsShown[0] = true;
                    javax.swing.JOptionPane.showMessageDialog(mainFrame, String.join("\n", warnings),
                            "Data recovery notice", javax.swing.JOptionPane.WARNING_MESSAGE);
                }
            });
            loginPanel.setPresenter(loginPresenter);
            mainFrame.setOnSignOut(() -> {
                appContext.authService().logout();
                mainFrame.navigator().reset();
                mainFrame.showLogin(loginPanel);
            });
            mainFrame.showLogin(loginPanel);
            mainFrame.setVisible(true);
        });
    }
}

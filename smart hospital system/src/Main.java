import common.StorageException;
import UI.mainframe.MainFrame;

public class Main {
    public static void main(String[] args) {
        AppContext appContext;
        try {
            appContext = new AppContext();
        } catch (StorageException exception) {
            MainFrame.showStartupError(exception.getMessage());
            return;
        }

        MainFrame mainFrame = new MainFrame("Smart Hospital");
        appContext.configureNavigator(mainFrame.navigator());
        UI.login.LoginPanel loginPanel = new UI.login.LoginPanel();
        UI.login.LoginPresenter loginPresenter =
                new UI.login.LoginPresenter(loginPanel, appContext.authService());

        loginPresenter.setOnLoginSuccess(() -> {
            domain.people.UserAccount user = appContext.authService().currentUser();
            if (user != null) {
                mainFrame.setSessionInfo(user.getDisplayName(), user.getRole().displayName());
            }
            mainFrame.showApplication();
            String[] warnings = appContext.storageWarnings();
            if (warnings.length > 0) mainFrame.showStorageWarnings(warnings);
            for (data.Store store : appContext.storesNeedingRepair()) {
                UI.component.StorageNotifications.offerClean(mainFrame, store);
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
    }
}

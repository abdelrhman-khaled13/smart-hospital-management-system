public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            AppContext appContext = new AppContext();
            UI.mainframe.MainFrame mainFrame =
                    new UI.mainframe.MainFrame("Smart Hospital");
            appContext.configureNavigator(mainFrame.navigator());
            mainFrame.showApplication();
            mainFrame.setVisible(true);
        });
    }
}
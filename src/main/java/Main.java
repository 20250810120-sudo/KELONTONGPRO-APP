import javax.swing.SwingUtilities;

import util.UI;
import view.LoginFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UI.pasangTema();
            new LoginFrame().setVisible(true);
        });
    }
}

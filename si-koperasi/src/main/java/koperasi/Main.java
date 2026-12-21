package koperasi;

import javax.swing.SwingUtilities;
import koperasi.view.LoginForm;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}

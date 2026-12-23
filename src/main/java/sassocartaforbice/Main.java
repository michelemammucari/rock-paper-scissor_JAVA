package sassocartaforbice;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GUI().frame.setVisible(true));
    }
}

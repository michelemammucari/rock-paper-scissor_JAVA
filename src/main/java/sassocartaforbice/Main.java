package sassocartaforbice;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Tema tema = Tema.rileva();
        System.setProperty("apple.awt.application.name", "Sasso Carta Forbice");
        System.setProperty("apple.awt.application.appearance", tema.aspettoMac());

        SwingUtilities.invokeLater(() -> {
            tema.applica();
            new GUI().frame.setVisible(true);
        });
    }
}

package sassocartaforbice;

import javax.swing.SwingUtilities;

/** Punto di avvio del gioco. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Tema tema = Tema.rileva();
        System.setProperty("apple.awt.application.name", "Sasso Carta Forbice");
        System.setProperty("apple.awt.application.appearance", tema.aspettoMac());

        SwingUtilities.invokeLater(() -> {
            tema.applica();
            new FinestraGioco(tema).setVisible(true);
        });
    }
}

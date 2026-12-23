package sassocartaforbice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Fotografa esiti e punti del gioco originale, prima di riorganizzare il codice. */
class GUITest {

    @BeforeEach
    void serveUnoSchermo() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Serve un ambiente grafico");
    }

    @ParameterizedTest(name = "{0} contro {1}: {2}")
    @CsvSource(quoteCharacter = '"', textBlock = """
            SASSO,   SASSO,   PARITA',     5,  5
            SASSO,   CARTA,   IL COMPUTER, 5,  10
            SASSO,   FORBICE, L'UTENTE,    10, 5
            CARTA,   SASSO,   L'UTENTE,    10, 5
            CARTA,   CARTA,   PARITA',     5,  5
            CARTA,   FORBICE, IL COMPUTER, 5,  10
            FORBICE, SASSO,   IL COMPUTER, 5,  10
            FORBICE, CARTA,   L'UTENTE,    10, 5
            FORBICE, FORBICE, PARITA',     5,  5
            """)
    void esitoEPunti(String utente, String computer, String vincitore, String puntiUtente, String puntiComputer)
            throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GUI gui = new GUI();
            gui.scelta_utente.setText(utente);
            gui.scelta_avversario.setText(computer);
            gui.VERIFICAButton.setEnabled(true);
            gui.VERIFICAButton.doClick(0);
            gui.PUNTIButton.doClick(0);

            assertEquals(vincitore, gui.Vincitore.getText().strip());
            assertEquals(puntiUtente, gui.punteggio_utente.getText());
            assertEquals(puntiComputer, gui.punteggio_NPC.getText());
            gui.frame.dispose();
        });
    }
}

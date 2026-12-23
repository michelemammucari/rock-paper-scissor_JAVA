package sassocartaforbice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Verifica che la finestra segua le fasi della partita. */
class GUITest {

    @BeforeEach
    void serveUnoSchermo() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Serve un ambiente grafico");
    }

    /** Apre la finestra contro un computer che sceglie sempre la stessa mossa. */
    private static void conComputer(Mossa mossa, Consumer<GUI> prova) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GUI gui = new GUI(() -> new Partita(() -> mossa));
            try {
                prova.accept(gui);
            } finally {
                gui.frame.dispose();
            }
        });
    }

    @Test
    void turnoCompletoEPunteggioFinale() throws Exception {
        conComputer(Mossa.FORBICE, gui -> {
            gui.SASSOButton.doClick(0);
            gui.NPCButton.doClick(0);
            gui.VERIFICAButton.doClick(0);
            assertEquals("L'UTENTE", gui.Vincitore.getText());
            assertEquals("", gui.punteggio_utente.getText(), "i punti si scoprono solo alla fine");

            gui.PUNTIButton.doClick(0);
            assertEquals("10", gui.punteggio_utente.getText());
            assertEquals("5", gui.punteggio_NPC.getText());
            assertEquals("L'UTENTE", gui.Vincitore.getText());
        });
    }

    @Test
    void nonSiPuoFarScegliereDiNuovoIlComputer() throws Exception {
        conComputer(Mossa.CARTA, gui -> {
            gui.SASSOButton.doClick(0);
            gui.NPCButton.doClick(0);
            assertFalse(gui.SASSOButton.isEnabled());
            assertFalse(gui.NPCButton.isEnabled());
        });
    }

    @Test
    void verificaSiAttivaSoloDopoIlComputer() throws Exception {
        conComputer(Mossa.CARTA, gui -> {
            for (int turno = 0; turno < 2; turno++) {
                assertFalse(gui.VERIFICAButton.isEnabled());
                gui.SASSOButton.doClick(0);
                assertFalse(gui.VERIFICAButton.isEnabled());
                gui.NPCButton.doClick(0);
                assertTrue(gui.VERIFICAButton.isEnabled());
                gui.VERIFICAButton.doClick(0);
            }
        });
    }

    @Test
    void dopoPuntiSiPuoGiocareUnaNuovaPartita() throws Exception {
        conComputer(Mossa.CARTA, gui -> {
            gui.SASSOButton.doClick(0);
            gui.NPCButton.doClick(0);
            gui.VERIFICAButton.doClick(0);
            assertFalse(gui.nuovaPartita.isEnabled());
            gui.PUNTIButton.doClick(0);
            assertFalse(gui.SASSOButton.isEnabled());

            gui.nuovaPartita.doClick(0);
            assertTrue(gui.SASSOButton.isEnabled());
            assertFalse(gui.PUNTIButton.isEnabled());
            assertEquals("", gui.punteggio_utente.getText());
        });
    }

    @Test
    void chiudereLaFinestraLaEliminaDavvero() throws Exception {
        conComputer(Mossa.CARTA, gui ->
                assertEquals(WindowConstants.DISPOSE_ON_CLOSE, gui.frame.getDefaultCloseOperation()));
    }
}

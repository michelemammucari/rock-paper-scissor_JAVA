package sassocartaforbice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Verifica che la finestra segua le fasi della partita. */
class FinestraGiocoTest {

    @BeforeEach
    void serveUnoSchermo() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Serve un ambiente grafico");
    }

    /** Crea la finestra contro un computer che sceglie sempre la stessa mossa. */
    private static void conComputer(Mossa mossa, Consumer<FinestraGioco> prova) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Tema.CHIARO.applica();
            FinestraGioco finestra = new FinestraGioco(Tema.CHIARO, () -> new Partita(() -> mossa));
            try {
                prova.accept(finestra);
            } finally {
                finestra.dispose();
            }
        });
    }

    private static void turno(FinestraGioco finestra, Mossa mossa) {
        finestra.mosse.get(mossa).doClick(0);
        finestra.npc.doClick(0);
        finestra.verifica.doClick(0);
    }

    private static void premi(FinestraGioco finestra, char tasto) {
        JComponent radice = finestra.getRootPane();
        Object nome = radice.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(KeyStroke.getKeyStroke(tasto, 0));
        radice.getActionMap().get(nome).actionPerformed(new ActionEvent(radice, ActionEvent.ACTION_PERFORMED, ""));
    }

    @Test
    void turnoCompletoEPunteggioFinale() throws Exception {
        conComputer(Mossa.FORBICE, f -> {
            turno(f, Mossa.SASSO);
            assertEquals("Hai vinto il turno!", f.messaggio.getText());
            assertTrue(f.guida.getText().startsWith("SASSO batte FORBICE."));
            assertEquals("SASSO", f.utente.mossa.getText(), "le mosse restano visibili con l'esito");
            assertEquals("FORBICE", f.computer.mossa.getText());
            assertEquals("Punti a fine partita", f.utente.punti.getText());

            f.punti.doClick(0);
            assertEquals("Hai vinto la partita!", f.messaggio.getText());
            assertEquals("10 a 5 in 1 turno.", f.guida.getText());
            assertEquals("10 punti", f.utente.punti.getText());
            assertEquals("5 punti", f.computer.punti.getText());
        });
    }

    @Test
    void sconfittaEPareggioSonoSpiegati() throws Exception {
        conComputer(Mossa.CARTA, f -> {
            turno(f, Mossa.SASSO);
            assertEquals("Il computer vince il turno", f.messaggio.getText());
            assertTrue(f.guida.getText().startsWith("CARTA batte SASSO."));
            turno(f, Mossa.CARTA);
            assertEquals("Turno in parità", f.messaggio.getText());
            f.punti.doClick(0);
            assertEquals("Il computer vince la partita", f.messaggio.getText());
            assertEquals("10 a 15 in 2 turni.", f.guida.getText());
        });
    }

    @Test
    void nonSiPuoFarScegliereDiNuovoIlComputer() throws Exception {
        conComputer(Mossa.CARTA, f -> {
            f.mosse.get(Mossa.SASSO).doClick(0);
            f.npc.doClick(0);
            f.mosse.values().forEach(pulsante -> assertFalse(pulsante.isEnabled()));
            assertFalse(f.npc.isEnabled());
        });
    }

    @Test
    void ilProssimoPassoEUnicoEdEvidenziato() throws Exception {
        conComputer(Mossa.CARTA, f -> {
            for (int turno = 0; turno < 2; turno++) {
                assertNull(f.getRootPane().getDefaultButton());
                assertFalse(f.verifica.isEnabled());
                f.mosse.get(Mossa.SASSO).doClick(0);
                assertSame(f.npc, f.getRootPane().getDefaultButton());
                assertFalse(f.verifica.isEnabled());
                assertFalse(f.punti.isEnabled());
                f.npc.doClick(0);
                assertSame(f.verifica, f.getRootPane().getDefaultButton());
                f.verifica.doClick(0);
            }
            f.punti.doClick(0);
            assertSame(f.ricomincia, f.getRootPane().getDefaultButton());
        });
    }

    @Test
    void dopoPuntiSiPuoGiocareUnaNuovaPartita() throws Exception {
        conComputer(Mossa.CARTA, f -> {
            turno(f, Mossa.SASSO);
            assertFalse(f.ricomincia.isEnabled());
            f.punti.doClick(0);
            assertFalse(f.mosse.get(Mossa.SASSO).isEnabled());

            f.ricomincia.doClick(0);
            assertTrue(f.mosse.get(Mossa.SASSO).isEnabled());
            assertFalse(f.punti.isEnabled());
            assertEquals("Fai la tua mossa", f.messaggio.getText());
            assertEquals("In attesa", f.utente.mossa.getText());
            turno(f, Mossa.CARTA);
            f.punti.doClick(0);
            assertEquals("5 punti", f.utente.punti.getText(), "i punti ripartono da zero");
        });
    }

    @Test
    void siGiocaSoloConLaTastiera() throws Exception {
        conComputer(Mossa.SASSO, f -> {
            premi(f, 'V');
            assertEquals("Fai la tua mossa", f.messaggio.getText(), "un tasto fuori turno non fa nulla");
            premi(f, 'C');
            premi(f, 'N');
            premi(f, 'V');
            assertEquals("Hai vinto il turno!", f.messaggio.getText());
            premi(f, 'P');
            assertEquals("Hai vinto la partita!", f.messaggio.getText());
            premi(f, 'N');
            assertEquals("Fai la tua mossa", f.messaggio.getText());
        });
    }

    @ParameterizedTest
    @EnumSource(Mossa.class)
    void iTestiNonVengonoTagliatiAllaDimensioneMinima(Mossa computer) throws Exception {
        conComputer(computer, f -> {
            f.setSize(f.getMinimumSize());
            f.validate();
            turno(f, Mossa.FORBICE);
            f.validate();
            assertTrue(f.guida.getPreferredSize().width <= f.guida.getWidth(), f.guida.getText());
            assertTrue(f.messaggio.getPreferredSize().width <= f.messaggio.getWidth(), f.messaggio.getText());
            assertTrue(f.ricomincia.getY() + f.ricomincia.getHeight() <= f.ricomincia.getParent().getHeight());
        });
    }

    @Test
    void chiudereLaFinestraLaEliminaDavvero() throws Exception {
        conComputer(Mossa.CARTA, f -> assertEquals(WindowConstants.DISPOSE_ON_CLOSE, f.getDefaultCloseOperation()));
    }
}

package sassocartaforbice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PartitaTest {

    private static Partita contro(Mossa... mosse) {
        Iterator<Mossa> sequenza = List.of(mosse).iterator();
        return new Partita(sequenza::next);
    }

    private static Esito turno(Partita partita, Mossa mossa) {
        partita.scegli(mossa);
        partita.giocaComputer();
        return partita.verifica();
    }

    @ParameterizedTest(name = "{0} contro {1}: {2}")
    @CsvSource(textBlock = """
            SASSO,   SASSO,   PAREGGIO,  5,  5
            SASSO,   CARTA,   SCONFITTA, 5,  10
            SASSO,   FORBICE, VITTORIA,  10, 5
            CARTA,   SASSO,   VITTORIA,  10, 5
            CARTA,   CARTA,   PAREGGIO,  5,  5
            CARTA,   FORBICE, SCONFITTA, 5,  10
            FORBICE, SASSO,   SCONFITTA, 5,  10
            FORBICE, CARTA,   VITTORIA,  10, 5
            FORBICE, FORBICE, PAREGGIO,  5,  5
            """)
    void esitoEPunti(Mossa utente, Mossa computer, Esito esito, int puntiUtente, int puntiComputer) {
        Partita partita = contro(computer);

        assertEquals(esito, turno(partita, utente));
        assertEquals(puntiUtente, partita.puntiUtente());
        assertEquals(puntiComputer, partita.puntiComputer());
    }

    @Test
    void iPuntiSiSommanoEDecidonoLaPartita() {
        Partita partita = contro(Mossa.FORBICE, Mossa.SASSO, Mossa.FORBICE);
        turno(partita, Mossa.SASSO);
        turno(partita, Mossa.SASSO);
        turno(partita, Mossa.SASSO);

        assertEquals(3, partita.turniGiocati());
        assertEquals(25, partita.puntiUtente());
        assertEquals(15, partita.puntiComputer());
        assertEquals(Esito.VITTORIA, partita.concludi());
        assertEquals(Partita.Fase.CONCLUSA, partita.fase());
    }

    @Test
    void laPartitaPuoFinireInParitaOSconfitta() {
        Partita pari = contro(Mossa.FORBICE, Mossa.CARTA);
        turno(pari, Mossa.SASSO);
        turno(pari, Mossa.SASSO);
        assertEquals(Esito.PAREGGIO, pari.concludi());

        Partita persa = contro(Mossa.CARTA);
        turno(persa, Mossa.SASSO);
        assertEquals(Esito.SCONFITTA, persa.concludi());
    }

    @Test
    void ilComputerNonPuoScegliereDiNuovoNelloStessoTurno() {
        Partita partita = contro(Mossa.CARTA, Mossa.FORBICE);
        partita.scegli(Mossa.SASSO);
        partita.giocaComputer();

        assertThrows(IllegalStateException.class, () -> partita.scegli(Mossa.SASSO));
        assertThrows(IllegalStateException.class, partita::giocaComputer);
        assertEquals(Mossa.CARTA, partita.mossaComputer());
    }

    @Test
    void nonSiVerificaPrimaDellaMossaDelComputer() {
        Partita partita = contro(Mossa.CARTA);
        assertThrows(IllegalStateException.class, partita::verifica);
        partita.scegli(Mossa.SASSO);
        assertThrows(IllegalStateException.class, partita::verifica);
        assertEquals(0, partita.turniGiocati());
    }

    @Test
    void siConcludeSoloTraUnTurnoELAltro() {
        Partita partita = contro(Mossa.CARTA, Mossa.CARTA);
        assertFalse(partita.puoConcludere());
        assertThrows(IllegalStateException.class, partita::concludi);

        turno(partita, Mossa.SASSO);
        assertTrue(partita.puoConcludere());

        partita.scegli(Mossa.SASSO);
        assertFalse(partita.puoConcludere());
    }

    @Test
    void leMosseRestanoVisibiliFinoAlTurnoSuccessivo() {
        Partita partita = contro(Mossa.CARTA, Mossa.CARTA);
        turno(partita, Mossa.SASSO);
        assertEquals(Mossa.SASSO, partita.mossaUtente());
        assertEquals(Mossa.CARTA, partita.mossaComputer());

        partita.scegli(Mossa.FORBICE);
        assertNull(partita.mossaComputer());
        assertNull(partita.esitoTurno());
    }

    @Test
    void ilComputerUsaTutteLeMosse() {
        EnumSet<Mossa> viste = EnumSet.noneOf(Mossa.class);
        Partita partita = new Partita();
        for (int i = 0; i < 500; i++) {
            turno(partita, Mossa.SASSO);
            viste.add(partita.mossaComputer());
        }
        assertEquals(EnumSet.allOf(Mossa.class), viste);
    }
}

package sassocartaforbice;

import java.util.Objects;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;

/**
 * Stato e regole di una partita, senza alcuna dipendenza dalla grafica.
 *
 * <p>Ogni turno segue sempre l'ordine: mossa dell'utente, mossa del computer, verifica.
 * Un'azione fuori ordine solleva {@link IllegalStateException}.
 */
public class Partita {

    /** Che cosa ci si aspetta come prossima azione. */
    public enum Fase { SCELTA_UTENTE, SCELTA_COMPUTER, VERIFICA, CONCLUSA }

    private final Supplier<Mossa> avversario;

    private Fase fase = Fase.SCELTA_UTENTE;
    private Mossa mossaUtente;
    private Mossa mossaComputer;
    private Esito esitoTurno;
    private int puntiUtente;
    private int puntiComputer;
    private int turniGiocati;

    /** Crea una partita contro un avversario che gioca a caso. */
    public Partita() {
        this(Partita::mossaCasuale);
    }

    /** Crea una partita contro un avversario a scelta, utile nei test. */
    Partita(Supplier<Mossa> avversario) {
        this.avversario = Objects.requireNonNull(avversario);
    }

    private static Mossa mossaCasuale() {
        Mossa[] mosse = Mossa.values();
        return mosse[RandomGenerator.getDefault().nextInt(mosse.length)];
    }

    /** Apre un turno con la mossa dell'utente, che da qui non può più cambiare. */
    public void scegli(Mossa mossa) {
        richiedi(Fase.SCELTA_UTENTE);
        mossaUtente = Objects.requireNonNull(mossa);
        mossaComputer = null;
        esitoTurno = null;
        fase = Fase.SCELTA_COMPUTER;
    }

    /** Fa scegliere il computer, una sola volta per turno. */
    public void giocaComputer() {
        richiedi(Fase.SCELTA_COMPUTER);
        mossaComputer = avversario.get();
        fase = Fase.VERIFICA;
    }

    /** Chiude il turno e assegna i punti. */
    public Esito verifica() {
        richiedi(Fase.VERIFICA);
        esitoTurno = Esito.di(mossaUtente, mossaComputer);
        puntiUtente += esitoTurno.puntiUtente();
        puntiComputer += esitoTurno.puntiComputer();
        turniGiocati++;
        fase = Fase.SCELTA_UTENTE;
        return esitoTurno;
    }

    /** Indica se la partita può finire: serve almeno un turno e nessuno in corso. */
    public boolean puoConcludere() {
        return fase == Fase.SCELTA_UTENTE && turniGiocati > 0;
    }

    /** Chiude la partita e dice com'è andata in base ai punti totali. */
    public Esito concludi() {
        if (!puoConcludere()) {
            throw new IllegalStateException("La partita non può finire ora: " + fase);
        }
        fase = Fase.CONCLUSA;
        return esitoFinale();
    }

    private Esito esitoFinale() {
        if (puntiUtente == puntiComputer) {
            return Esito.PAREGGIO;
        }
        return puntiUtente > puntiComputer ? Esito.VITTORIA : Esito.SCONFITTA;
    }

    private void richiedi(Fase attesa) {
        if (fase != attesa) {
            throw new IllegalStateException("Azione prevista in fase " + attesa + ", ma la fase è " + fase);
        }
    }

    public Fase fase() {
        return fase;
    }

    /** Mossa dell'utente nell'ultimo turno, o {@code null} se non ha ancora scelto. */
    public Mossa mossaUtente() {
        return mossaUtente;
    }

    /** Mossa del computer nell'ultimo turno, o {@code null} se non ha ancora scelto. */
    public Mossa mossaComputer() {
        return mossaComputer;
    }

    /** Esito dell'ultimo turno, o {@code null} se non è ancora stato verificato. */
    public Esito esitoTurno() {
        return esitoTurno;
    }

    public int puntiUtente() {
        return puntiUtente;
    }

    public int puntiComputer() {
        return puntiComputer;
    }

    public int turniGiocati() {
        return turniGiocati;
    }
}

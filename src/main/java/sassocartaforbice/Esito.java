package sassocartaforbice;

/** Risultato di un turno o di una partita, dal punto di vista dell'utente. */
public enum Esito {
    VITTORIA(10, 5),
    PAREGGIO(5, 5),
    SCONFITTA(5, 10);

    private final int puntiUtente;
    private final int puntiComputer;

    Esito(int puntiUtente, int puntiComputer) {
        this.puntiUtente = puntiUtente;
        this.puntiComputer = puntiComputer;
    }

    /** Confronta le mosse di un turno. */
    public static Esito di(Mossa utente, Mossa computer) {
        if (utente == computer) {
            return PAREGGIO;
        }
        return utente.batte(computer) ? VITTORIA : SCONFITTA;
    }

    /** Punti assegnati all'utente per un turno finito così. */
    public int puntiUtente() {
        return puntiUtente;
    }

    /** Punti assegnati al computer per un turno finito così. */
    public int puntiComputer() {
        return puntiComputer;
    }
}

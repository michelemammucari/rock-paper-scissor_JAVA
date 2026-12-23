package sassocartaforbice;

/** Le tre mosse del gioco. */
public enum Mossa {
    SASSO, CARTA, FORBICE;

    /** Indica se questa mossa batte l'altra. */
    public boolean batte(Mossa altra) {
        return altra == switch (this) {
            case SASSO -> FORBICE;
            case CARTA -> SASSO;
            case FORBICE -> CARTA;
        };
    }
}

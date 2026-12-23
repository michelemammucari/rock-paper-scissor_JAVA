package sassocartaforbice;

import java.awt.Color;

/** Colori dell'interfaccia: l'azzurro e il rosso del gioco originale, in versione chiara e scura. */
public record Tavolozza(
        Color sfondo,
        Color carta,
        Color bordo,
        Color testo,
        Color titolo,
        Color accento,
        Color testoSuAccento,
        Color vittoria,
        Color sconfitta) {

    private static final Tavolozza CHIARA = new Tavolozza(
            new Color(0xE0FFFF), new Color(0xFFFFFF), new Color(0x9CCBD1), new Color(0x12343B),
            new Color(0xB3261E), new Color(0x0B6B78), new Color(0xFFFFFF),
            new Color(0x1B6E3C), new Color(0xB3261E));

    private static final Tavolozza SCURA = new Tavolozza(
            new Color(0x0F2A30), new Color(0x173A42), new Color(0x3A6670), new Color(0xE6F7F8),
            new Color(0xFF8A80), new Color(0x5FD3DF), new Color(0x0B2126),
            new Color(0x7BE0A0), new Color(0xFF8A80));

    /** Restituisce i colori adatti al tema. */
    public static Tavolozza di(Tema tema) {
        return tema == Tema.SCURO ? SCURA : CHIARA;
    }
}

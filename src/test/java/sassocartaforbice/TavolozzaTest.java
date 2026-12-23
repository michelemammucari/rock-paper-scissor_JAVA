package sassocartaforbice;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Controlla che i testi rispettino il contrasto WCAG AA (4,5:1) in entrambi i temi. */
class TavolozzaTest {

    @ParameterizedTest
    @EnumSource(Tema.class)
    void iTestiSonoLeggibili(Tema tema) {
        Tavolozza c = Tavolozza.di(tema);
        assertAll(
                () -> leggibile("testo su sfondo", c.testo(), c.sfondo()),
                () -> leggibile("testo su carta", c.testo(), c.carta()),
                () -> leggibile("titolo", c.titolo(), c.sfondo()),
                () -> leggibile("pulsante principale", c.testoSuAccento(), c.accento()),
                () -> leggibile("vittoria", c.vittoria(), c.sfondo()),
                () -> leggibile("sconfitta", c.sconfitta(), c.sfondo()));
    }

    private static void leggibile(String nome, Color testo, Color sfondo) {
        double a = luminanza(testo);
        double b = luminanza(sfondo);
        double contrasto = (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
        assertTrue(contrasto >= 4.5, () -> "%s: contrasto %.2f".formatted(nome, contrasto));
    }

    private static double luminanza(Color colore) {
        return 0.2126 * lineare(colore.getRed())
                + 0.7152 * lineare(colore.getGreen())
                + 0.0722 * lineare(colore.getBlue());
    }

    private static double lineare(int canale) {
        double v = canale / 255.0;
        return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    }
}

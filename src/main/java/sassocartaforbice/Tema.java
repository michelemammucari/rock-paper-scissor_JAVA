package sassocartaforbice;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Tema chiaro o scuro dell'applicazione.
 *
 * <p>All'avvio segue il sistema operativo. Per forzarlo: {@code -Dtema=chiaro} oppure {@code -Dtema=scuro}.
 */
public enum Tema {
    CHIARO, SCURO;

    /** Sceglie il tema da usare: quello forzato, altrimenti quello del sistema. */
    public static Tema rileva() {
        return switch (System.getProperty("tema", "").toLowerCase(Locale.ROOT)) {
            case "chiaro" -> CHIARO;
            case "scuro" -> SCURO;
            default -> delSistema(System.getProperty("os.name", ""));
        };
    }

    /** Java non espone questa preferenza, quindi la chiede al sistema operativo. */
    private static Tema delSistema(String sistema) {
        String nome = sistema.toLowerCase(Locale.ROOT);
        boolean scuro;
        if (nome.contains("mac")) {
            scuro = esegui("defaults", "read", "-g", "AppleInterfaceStyle").contains("Dark");
        } else if (nome.contains("win")) {
            scuro = esegui("reg", "query",
                    "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize",
                    "/v", "AppsUseLightTheme").contains("0x0");
        } else {
            scuro = esegui("gsettings", "get", "org.gnome.desktop.interface", "color-scheme").contains("dark");
        }
        return scuro ? SCURO : CHIARO;
    }

    /** Esegue un comando breve; se non c'è o non risponde, restituisce una stringa vuota. */
    private static String esegui(String... comando) {
        try {
            Process processo = new ProcessBuilder(comando).redirectErrorStream(true).start();
            if (!processo.waitFor(2, TimeUnit.SECONDS)) {
                processo.destroy();
                return "";
            }
            return new String(processo.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        }
    }

    /** Aspetto della barra del titolo su macOS: va impostato prima di avviare Swing. */
    public String aspettoMac() {
        return this == SCURO ? "NSAppearanceNameDarkAqua" : "NSAppearanceNameAqua";
    }

    /** Attiva il tema per tutte le finestre create da qui in poi. */
    public void applica() {
        Tavolozza colori = Tavolozza.di(this);
        FlatLaf.setGlobalExtraDefaults(Map.of(
                "@background", esadecimale(colori.sfondo()),
                "@foreground", esadecimale(colori.testo()),
                "@accentColor", esadecimale(colori.accento()),
                "Button.background", esadecimale(colori.carta()),
                "Button.default.background", esadecimale(colori.accento()),
                "Button.default.foreground", esadecimale(colori.testoSuAccento()),
                "Button.arc", "14",
                "Component.focusWidth", "2"));
        if (this == SCURO) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }
    }

    private static String esadecimale(Color colore) {
        return "#%06x".formatted(colore.getRGB() & 0xFFFFFF);
    }
}

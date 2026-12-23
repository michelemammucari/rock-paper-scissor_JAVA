package sassocartaforbice;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.Objects;
import javax.swing.Icon;
import javax.swing.UIManager;

/**
 * Icona vettoriale di una mossa, nitida a ogni dimensione.
 *
 * <p>Prende il colore del testo del componente, quindi segue da sola tema e stato disattivato.
 */
public record IconaMossa(Mossa mossa, int lato) implements Icon {

    /** I disegni sono definiti su una griglia di 100 x 100. */
    private static final double GRIGLIA = 100;

    public IconaMossa {
        Objects.requireNonNull(mossa);
    }

    @Override
    public int getIconWidth() {
        return lato;
    }

    @Override
    public int getIconHeight() {
        return lato;
    }

    @Override
    public void paintIcon(Component componente, Graphics grafica, int x, int y) {
        Graphics2D g = (Graphics2D) grafica.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.translate(x, y);
            g.scale(lato / GRIGLIA, lato / GRIGLIA);
            g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(colore(componente));
            switch (mossa) {
                case SASSO -> disegnaSasso(g);
                case CARTA -> disegnaCarta(g);
                case FORBICE -> disegnaForbice(g);
            }
        } finally {
            g.dispose();
        }
    }

    private static Color colore(Component componente) {
        Color disattivato = UIManager.getColor("Button.disabledText");
        return componente.isEnabled() || disattivato == null ? componente.getForeground() : disattivato;
    }

    private static void disegnaSasso(Graphics2D g) {
        g.draw(poligono(true, 12, 66, 22, 38, 46, 20, 72, 26, 89, 52, 82, 78, 28, 82));
        g.draw(poligono(false, 22, 38, 44, 48, 72, 26));
        g.draw(poligono(false, 44, 48, 50, 81));
    }

    private static void disegnaCarta(Graphics2D g) {
        g.draw(poligono(true, 22, 10, 60, 10, 80, 30, 80, 90, 22, 90));
        g.draw(poligono(false, 60, 10, 60, 30, 80, 30));
        g.draw(new Line2D.Double(36, 48, 66, 48));
        g.draw(new Line2D.Double(36, 62, 66, 62));
        g.draw(new Line2D.Double(36, 76, 54, 76));
    }

    private static void disegnaForbice(Graphics2D g) {
        g.draw(new Ellipse2D.Double(14, 64, 24, 24));
        g.draw(new Ellipse2D.Double(62, 64, 24, 24));
        g.draw(new Line2D.Double(33, 66, 70, 10));
        g.draw(new Line2D.Double(67, 66, 30, 10));
    }

    private static Path2D poligono(boolean chiuso, double... punti) {
        Path2D percorso = new Path2D.Double();
        percorso.moveTo(punti[0], punti[1]);
        for (int i = 2; i < punti.length; i += 2) {
            percorso.lineTo(punti[i], punti[i + 1]);
        }
        if (chiuso) {
            percorso.closePath();
        }
        return percorso;
    }
}

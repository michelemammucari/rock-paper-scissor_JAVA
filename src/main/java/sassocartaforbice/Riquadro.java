package sassocartaforbice;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Riquadro di un giocatore: nome, mossa in grande e punti. */
final class Riquadro extends JPanel {

    private static final long serialVersionUID = 1L;

    private final String giocatore;
    private final transient Tavolozza colori;
    private final Disegno disegno = new Disegno();
    final JLabel mossa = new JLabel(" ", SwingConstants.CENTER);
    final JLabel punti = new JLabel(" ", SwingConstants.CENTER);

    Riquadro(String giocatore, Tavolozza colori) {
        super(new BorderLayout(0, 8));
        this.giocatore = giocatore;
        this.colori = colori;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel nome = new JLabel(giocatore, SwingConstants.CENTER);
        nome.setFont(nome.getFont().deriveFont(Font.BOLD, 14f));
        mossa.setFont(mossa.getFont().deriveFont(Font.BOLD, 18f));
        punti.setFont(punti.getFont().deriveFont(14f));

        JPanel piede = new JPanel(new BorderLayout(0, 4));
        piede.setOpaque(false);
        piede.add(mossa, BorderLayout.NORTH);
        piede.add(punti, BorderLayout.SOUTH);

        add(nome, BorderLayout.NORTH);
        add(disegno, BorderLayout.CENTER);
        add(piede, BorderLayout.SOUTH);
    }

    /** Mostra una mossa, oppure un segnaposto se {@code null}. */
    void mostra(Mossa scelta, String testoPunti) {
        disegno.scelta = scelta;
        disegno.repaint();
        mossa.setText(scelta == null ? "In attesa" : scelta.name());
        punti.setText(testoPunti);
        getAccessibleContext().setAccessibleName(giocatore + ": " + mossa.getText() + ", " + testoPunti);
    }

    @Override
    protected void paintComponent(Graphics grafica) {
        super.paintComponent(grafica);
        Graphics2D g = (Graphics2D) grafica.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(colori.carta());
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
        g.setColor(colori.bordo());
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
        g.dispose();
    }

    /** Icona della mossa che cresce insieme alla finestra. */
    private final class Disegno extends JComponent {

        private static final long serialVersionUID = 1L;
        private static final int LATO_MASSIMO = 180;

        private Mossa scelta;

        Disegno() {
            setPreferredSize(new Dimension(130, 110));
            setMinimumSize(new Dimension(70, 70));
        }

        @Override
        protected void paintComponent(Graphics g) {
            int lato = Math.min(LATO_MASSIMO, Math.min(getWidth(), getHeight()));
            if (scelta != null) {
                new IconaMossa(scelta, lato).paintIcon(this, g, (getWidth() - lato) / 2, (getHeight() - lato) / 2);
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(colori.bordo());
            g2.setFont(getFont().deriveFont(Font.BOLD, lato * 0.6f));
            FontMetrics misure = g2.getFontMetrics();
            g2.drawString("?", (getWidth() - misure.stringWidth("?")) / 2,
                    (getHeight() - misure.getHeight()) / 2 + misure.getAscent());
            g2.dispose();
        }
    }
}

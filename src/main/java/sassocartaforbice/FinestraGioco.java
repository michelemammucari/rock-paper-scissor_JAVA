package sassocartaforbice;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

/** Finestra del gioco: mostra lo stato di una {@link Partita} e le inoltra le azioni dell'utente. */
public final class FinestraGioco extends JFrame {

    private static final long serialVersionUID = 1L;

    static final String ISTRUZIONI = """
            1. Scegli la tua mossa: SASSO, CARTA o FORBICE.
            2. Premi NPC per far scegliere l'avversario.
            3. Premi VERIFICA per vedere chi ha vinto il turno.
            4. Fai un altro turno, oppure premi PUNTI per chiudere
                la partita e vedere chi ha fatto più punti.

            Chi vince un turno prende 10 punti, chi perde 5.
            In parità, 5 punti a testa.

            Da tastiera usa l'iniziale di ogni pulsante,
            oppure Invio per il pulsante evidenziato.

            BUON DIVERTIMENTO!""";

    private final transient Supplier<Partita> nuovaPartita;
    private final transient Tavolozza colori;
    private transient Partita partita;
    private transient Esito esitoFinale;

    final Riquadro utente;
    final Riquadro computer;
    final JLabel messaggio = new JLabel(" ", SwingConstants.CENTER);
    final JLabel guida = new JLabel(" ", SwingConstants.CENTER);
    final Map<Mossa, JButton> mosse = new EnumMap<>(Mossa.class);
    final JButton npc = pulsante("NPC", 'N', () -> partita.giocaComputer());
    final JButton verifica = pulsante("VERIFICA", 'V', () -> partita.verifica());
    final JButton punti = pulsante("PUNTI", 'P', () -> esitoFinale = partita.concludi());
    final JButton ricomincia = pulsante("NUOVA PARTITA", 'N', this::ricomincia);
    final JButton informazioni = new JButton("INFORMAZIONI");

    /** Crea la finestra con una partita contro il computer. */
    public FinestraGioco(Tema tema) {
        this(tema, Partita::new);
    }

    FinestraGioco(Tema tema, Supplier<Partita> nuovaPartita) {
        super("Sasso Carta Forbice");
        this.nuovaPartita = nuovaPartita;
        this.colori = Tavolozza.di(tema);
        this.partita = nuovaPartita.get();
        this.utente = new Riquadro("TU", colori);
        this.computer = new Riquadro("COMPUTER", colori);

        for (Mossa mossa : Mossa.values()) {
            mosse.put(mossa, pulsanteMossa(mossa));
        }
        informazioni.addActionListener(e -> mostraIstruzioni());
        informazioni.setToolTipText("Come si gioca (tasto I)");
        registraScorciatoie();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setContentPane(componi());
        aggiorna();
        pack();
        setMinimumSize(getSize());
        setSize(new Dimension(getWidth() + 80, getHeight() + 60));
        setLocationRelativeTo(null);
        // Il focus si può assegnare solo a finestra aperta.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                mosse.get(Mossa.SASSO).requestFocusInWindow();
            }
        });
    }

    // ---- Composizione ----

    private JPanel componi() {
        JPanel contenuto = new JPanel(new GridBagLayout());
        contenuto.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.BOTH;

        contenuto.add(intestazione(), c);
        c.insets.top = 14;
        c.weighty = 1;
        contenuto.add(tavolo(), c);
        c.weighty = 0;
        contenuto.add(messaggi(), c);
        contenuto.add(fila(12, mosse.values().toArray(JButton[]::new)), c);
        c.insets.top = 10;
        contenuto.add(fila(12, npc, verifica, punti, ricomincia), c);
        return contenuto;
    }

    private JPanel intestazione() {
        JLabel titolo = new JLabel("SASSO CARTA FORBICE");
        titolo.setForeground(colori.titolo());
        titolo.setFont(titolo.getFont().deriveFont(Font.BOLD, 24f));

        JPanel pannello = new JPanel(new BorderLayout(24, 0));
        pannello.add(titolo, BorderLayout.CENTER);
        pannello.add(informazioni, BorderLayout.EAST);
        return pannello;
    }

    private JPanel tavolo() {
        JLabel contro = new JLabel("VS", SwingConstants.CENTER);
        contro.setFont(contro.getFont().deriveFont(Font.BOLD, 18f));

        // Partenza uguale: i testi più lunghi non devono allargare uno solo dei riquadri.
        Dimension riquadro = new Dimension(210, 220);
        utente.setPreferredSize(riquadro);
        computer.setPreferredSize(riquadro);

        JPanel pannello = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.weightx = 1;
        pannello.add(utente, c);
        c.weightx = 0;
        c.insets.set(0, 14, 0, 14);
        pannello.add(contro, c);
        c.weightx = 1;
        c.insets.set(0, 0, 0, 0);
        pannello.add(computer, c);
        return pannello;
    }

    private JPanel messaggi() {
        messaggio.setFont(messaggio.getFont().deriveFont(Font.BOLD, 20f));
        guida.setFont(guida.getFont().deriveFont(14f));
        JPanel pannello = new JPanel(new BorderLayout(0, 4));
        pannello.add(messaggio, BorderLayout.NORTH);
        pannello.add(guida, BorderLayout.SOUTH);
        return pannello;
    }

    private static JPanel fila(int spazio, JButton... pulsanti) {
        JPanel pannello = new JPanel(new GridLayout(1, 0, spazio, 0));
        for (JButton pulsante : pulsanti) {
            pannello.add(pulsante);
        }
        return pannello;
    }

    private JButton pulsanteMossa(Mossa mossa) {
        JButton pulsante = pulsante(mossa.name(), mossa.name().charAt(0), () -> partita.scegli(mossa));
        pulsante.setIcon(new IconaMossa(mossa, 40));
        pulsante.setVerticalTextPosition(SwingConstants.BOTTOM);
        pulsante.setHorizontalTextPosition(SwingConstants.CENTER);
        pulsante.setIconTextGap(6);
        pulsante.setFont(pulsante.getFont().deriveFont(Font.BOLD, 15f));
        pulsante.setPreferredSize(new Dimension(150, 88));
        return pulsante;
    }

    private JButton pulsante(String testo, char tasto, Runnable azione) {
        JButton pulsante = new JButton(testo);
        pulsante.setToolTipText("Tasto " + tasto);
        pulsante.setPreferredSize(new Dimension(135, 38));
        pulsante.addActionListener(e -> {
            azione.run();
            aggiorna();
        });
        return pulsante;
    }

    // ---- Tastiera ----

    private void registraScorciatoie() {
        mosse.forEach((mossa, pulsante) -> scorciatoia(mossa.name().charAt(0), pulsante));
        scorciatoia('N', npc, ricomincia);
        scorciatoia('V', verifica);
        scorciatoia('P', punti);
        scorciatoia('I', informazioni);
    }

    /** Collega un tasto al primo pulsante attivo tra quelli indicati. */
    private void scorciatoia(char tasto, JButton... pulsanti) {
        String nome = "tasto-" + tasto;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tasto, 0), nome);
        getRootPane().getActionMap().put(nome, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                for (JButton pulsante : pulsanti) {
                    if (pulsante.isEnabled()) {
                        pulsante.doClick();
                        return;
                    }
                }
            }
        });
    }

    // ---- Stato ----

    private void ricomincia() {
        partita = nuovaPartita.get();
        esitoFinale = null;
    }

    /** Allinea tutta la finestra allo stato della partita. */
    private void aggiorna() {
        Partita.Fase fase = partita.fase();
        boolean conclusa = fase == Partita.Fase.CONCLUSA;

        mosse.values().forEach(pulsante -> pulsante.setEnabled(fase == Partita.Fase.SCELTA_UTENTE));
        npc.setEnabled(fase == Partita.Fase.SCELTA_COMPUTER);
        verifica.setEnabled(fase == Partita.Fase.VERIFICA);
        punti.setEnabled(partita.puoConcludere());
        ricomincia.setEnabled(conclusa);

        utente.mostra(partita.mossaUtente(), testoPunti(conclusa, partita.puntiUtente()));
        computer.mostra(partita.mossaComputer(), testoPunti(conclusa, partita.puntiComputer()));
        aggiornaMessaggi(fase);
        evidenziaProssimoPasso(fase);
    }

    private static String testoPunti(boolean conclusa, int valore) {
        return conclusa ? valore + " punti" : "Punti a fine partita";
    }

    private void aggiornaMessaggi(Partita.Fase fase) {
        switch (fase) {
            case SCELTA_UTENTE -> {
                if (partita.esitoTurno() == null) {
                    scrivi("Fai la tua mossa", "Scegli SASSO, CARTA o FORBICE.", colori.testo());
                } else {
                    scrivi(esitoTurno(), spiegazioneTurno() + " Gioca ancora o premi PUNTI.",
                            colore(partita.esitoTurno()));
                }
            }
            case SCELTA_COMPUTER -> scrivi("Tocca al computer", "Premi NPC per far scegliere l'avversario.",
                    colori.testo());
            case VERIFICA -> scrivi("Mosse fatte!", "Premi VERIFICA per vedere chi ha vinto.", colori.testo());
            case CONCLUSA -> scrivi(esitoPartita(), riepilogo(), colore(esitoFinale));
        }
    }

    private void scrivi(String titolo, String dettaglio, Color colore) {
        messaggio.setText(titolo);
        messaggio.setForeground(colore);
        guida.setText(dettaglio);
    }

    private String esitoTurno() {
        return switch (partita.esitoTurno()) {
            case VITTORIA -> "Hai vinto il turno!";
            case PAREGGIO -> "Turno in parità";
            case SCONFITTA -> "Il computer vince il turno";
        };
    }

    private String spiegazioneTurno() {
        Mossa tua = partita.mossaUtente();
        Mossa sua = partita.mossaComputer();
        return switch (partita.esitoTurno()) {
            case VITTORIA -> tua + " batte " + sua + ".";
            case PAREGGIO -> "Avete scelto entrambi " + tua + ".";
            case SCONFITTA -> sua + " batte " + tua + ".";
        };
    }

    private String esitoPartita() {
        return switch (esitoFinale) {
            case VITTORIA -> "Hai vinto la partita!";
            case PAREGGIO -> "Partita in parità";
            case SCONFITTA -> "Il computer vince la partita";
        };
    }

    private String riepilogo() {
        int turni = partita.turniGiocati();
        return "%d a %d in %d %s.".formatted(partita.puntiUtente(), partita.puntiComputer(), turni,
                turni == 1 ? "turno" : "turni");
    }

    private Color colore(Esito esito) {
        return switch (esito) {
            case VITTORIA -> colori.vittoria();
            case PAREGGIO -> colori.testo();
            case SCONFITTA -> colori.sconfitta();
        };
    }

    /** Evidenzia il pulsante che fa proseguire il gioco e gli dà il focus, così basta la tastiera. */
    private void evidenziaProssimoPasso(Partita.Fase fase) {
        JButton prossimo = switch (fase) {
            case SCELTA_UTENTE -> null;
            case SCELTA_COMPUTER -> npc;
            case VERIFICA -> verifica;
            case CONCLUSA -> ricomincia;
        };
        getRootPane().setDefaultButton(prossimo);
        Mossa ultima = partita.mossaUtente();
        JButton focus = prossimo != null ? prossimo : mosse.get(ultima == null ? Mossa.SASSO : ultima);
        focus.requestFocusInWindow();
    }

    private void mostraIstruzioni() {
        JOptionPane.showMessageDialog(this, ISTRUZIONI, "Come si gioca", JOptionPane.PLAIN_MESSAGE);
    }
}

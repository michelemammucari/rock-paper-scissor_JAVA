package sassocartaforbice;

import java.awt.*;
import java.util.function.Supplier;
import javax.swing.*;

public class GUI {
    JFrame frame = new JFrame();    //JFrame non deve essere privato
    JButton SASSOButton = new JButton("SASSO");
    JButton FORBICEButton = new JButton("FORBICE");
    JTextField scelta_avversario = new JTextField(12);
    JButton CARTAButton = new JButton("CARTA");
    private JPanel Rootpanel = new JPanel(new GridBagLayout());
    JTextField punteggio_NPC = new JTextField(12);
    JTextField punteggio_utente = new JTextField(12);
    private JLabel TITOLO = new JLabel("SASSO CARTA FORBICE");
    JButton informations = new JButton("INFORMAZIONI");
    JTextField scelta_utente = new JTextField(12);
    JButton NPCButton = new JButton("NPC");
    JButton VERIFICAButton = new JButton("VERIFICA");
    JTextField Vincitore = new JTextField(12);
    JButton PUNTIButton = new JButton("PUNTI");
    JButton nuovaPartita = new JButton("NUOVA PARTITA");
    private JLabel titoloVincitore = new JLabel();
    private final Supplier<Partita> nuova;
    private Partita partita;
    private Esito esitoFinale;

    private static final String ISTRUZIONI = """
            1. Scegli la tua mossa cliccando uno dei tasti (SASSO, CARTA, FORBICE).
            2. Clicca il pulsante NPC per far partire la scelta dell'avversario.
            3. Clicca VERIFICA per vedere chi ha vinto il turno.
            4. Puoi fare un altro turno oppure cliccare PUNTI per vedere chi ha fatto più punti.

            BUON DIVERTIMENTO!""";

    public GUI() {
        this(Partita::new);
    }

    GUI(Supplier<Partita> nuova) {
        this.nuova = nuova;
        partita = nuova.get();
        componi();
        scelta_utente.setEnabled(false);
        scelta_avversario.setEnabled(false);
        punteggio_utente.setEnabled(false);
        punteggio_NPC.setEnabled(false);
        Vincitore.setEnabled(false);

        Vincitore.setHorizontalAlignment(JTextField.CENTER);
        scelta_utente.setHorizontalAlignment(JTextField.CENTER);
        scelta_avversario.setHorizontalAlignment(JTextField.CENTER);
        punteggio_utente.setHorizontalAlignment(JTextField.CENTER);
        punteggio_NPC.setHorizontalAlignment(JTextField.CENTER);

        float f_size = 20;
        frame.setTitle("SASSO,CARTA,FORBICE");
        frame.setSize(550,350);
        TITOLO.setFont(TITOLO.getFont().deriveFont(f_size));        //modificare la grandezza del font
        frame.add(Rootpanel);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        informations.addActionListener(e -> JOptionPane.showMessageDialog(frame, ISTRUZIONI, "Informazioni", JOptionPane.INFORMATION_MESSAGE));
        SASSOButton.addActionListener(e -> { partita.scegli(Mossa.SASSO); aggiorna(); });
        CARTAButton.addActionListener(e -> { partita.scegli(Mossa.CARTA); aggiorna(); });
        FORBICEButton.addActionListener(e -> { partita.scegli(Mossa.FORBICE); aggiorna(); });
        NPCButton.addActionListener(e -> { partita.giocaComputer(); aggiorna(); });
        VERIFICAButton.addActionListener(e -> { partita.verifica(); aggiorna(); });
        PUNTIButton.addActionListener(e -> { esitoFinale = partita.concludi(); aggiorna(); });
        nuovaPartita.addActionListener(e -> { partita = nuova.get(); esitoFinale = null; aggiorna(); });
        aggiorna();
    }

    /** Allinea tutti i componenti allo stato della partita. */
    private void aggiorna() {
        Partita.Fase fase = partita.fase();
        boolean conclusa = fase == Partita.Fase.CONCLUSA;
        SASSOButton.setEnabled(fase == Partita.Fase.SCELTA_UTENTE);
        CARTAButton.setEnabled(fase == Partita.Fase.SCELTA_UTENTE);
        FORBICEButton.setEnabled(fase == Partita.Fase.SCELTA_UTENTE);
        NPCButton.setEnabled(fase == Partita.Fase.SCELTA_COMPUTER);
        VERIFICAButton.setEnabled(fase == Partita.Fase.VERIFICA);
        PUNTIButton.setEnabled(partita.puoConcludere());
        nuovaPartita.setEnabled(conclusa);

        scelta_utente.setText(testo(partita.mossaUtente()));
        scelta_avversario.setText(testo(partita.mossaComputer()));
        punteggio_utente.setText(conclusa ? String.valueOf(partita.puntiUtente()) : "");
        punteggio_NPC.setText(conclusa ? String.valueOf(partita.puntiComputer()) : "");
        titoloVincitore.setText(conclusa ? "VINCITORE DELLA PARTITA E'" : "VINCITORE DEL TURNO E'");
        Vincitore.setText(vincitore(conclusa ? esitoFinale : partita.esitoTurno()));
    }

    private static String testo(Mossa mossa) {
        return mossa == null ? "" : mossa.name();
    }

    private static String vincitore(Esito esito) {
        return switch (esito) {
            case null -> "";
            case VITTORIA -> "L'UTENTE";
            case PAREGGIO -> "PARITA'";
            case SCONFITTA -> "IL COMPUTER";
        };
    }

    /** Layout scritto a mano: sostituisce GUI.form, che solo IntelliJ sapeva compilare. */
    private void componi() {
        Rootpanel.setBackground(new Color(0xE0FFFF));
        TITOLO.setForeground(Color.RED);
        aggiungi(TITOLO, 1, 0);
        aggiungi(informations, 1, 1);
        aggiungi(CARTAButton, 0, 2);
        aggiungi(SASSOButton, 1, 2);
        aggiungi(FORBICEButton, 2, 2);
        aggiungi(new JLabel("SCELTA UTENTE  ->"), 0, 3);
        aggiungi(scelta_utente, 1, 3);
        aggiungi(new JLabel("SCELTA AVVERSARIO ->"), 0, 4);
        aggiungi(scelta_avversario, 1, 4);
        aggiungi(NPCButton, 2, 4);
        aggiungi(new JLabel("PUNTEGGIO UTENTE"), 0, 5);
        aggiungi(VERIFICAButton, 1, 5);
        aggiungi(new JLabel("PUNTEGGIO NPC"), 2, 5);
        aggiungi(punteggio_utente, 0, 6);
        aggiungi(titoloVincitore, 1, 6);
        aggiungi(punteggio_NPC, 2, 6);
        aggiungi(Vincitore, 1, 7);
        aggiungi(PUNTIButton, 1, 8);
        aggiungi(nuovaPartita, 2, 8);
    }

    private void aggiungi(JComponent componente, int colonna, int riga) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = colonna;
        c.gridy = riga;
        c.weightx = 1;
        c.weighty = 1;
        c.fill = componente instanceof JLabel ? GridBagConstraints.NONE : GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(2, 4, 2, 4);
        Rootpanel.add(componente, c);
    }
}

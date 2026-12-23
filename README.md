# Sasso Carta Forbice

Il classico gioco contro il computer, come applicazione desktop in Java e Swing.

| Tema chiaro | Tema scuro |
|---|---|
| ![Inizio della partita, tema chiaro](docs/inizio.png) | ![Turno vinto, tema scuro](docs/tema-scuro.png) |

## Requisiti

- Java 21 o successivo
- Maven 3.9 o successivo, solo per compilare

## Installazione e avvio

```bash
git clone https://github.com/michelemammucari/rock-paper-scissor_JAVA.git
cd rock-paper-scissor_JAVA
mvn package
java -jar target/sasso-carta-forbice.jar
```

Il file `sasso-carta-forbice.jar` contiene tutto il necessario: basta quello per giocare su un altro computer con Java.

## Come si gioca

1. Scegli **SASSO**, **CARTA** o **FORBICE**.
2. Premi **NPC** per far scegliere il computer.
3. Premi **VERIFICA** per scoprire chi ha vinto il turno.
4. Gioca un altro turno, oppure premi **PUNTI** per chiudere la partita e vedere il punteggio.

| Turno | Tu | Computer |
|---|---|---|
| Vinci | 10 | 5 |
| Pareggio | 5 | 5 |
| Perdi | 5 | 10 |

![Fine della partita con il punteggio](docs/fine-partita.png)

### Tastiera

| Tasto | Azione |
|---|---|
| `S` `C` `F` | Sasso, Carta, Forbice |
| `N` | NPC e, a fine partita, Nuova partita |
| `V` | Verifica |
| `P` | Punti |
| `I` | Informazioni |
| `Invio` | Pulsante evidenziato |

### Tema

All'avvio il gioco usa il tema chiaro o scuro del sistema. Per sceglierlo tu:

```bash
java -Dtema=scuro -jar target/sasso-carta-forbice.jar
```

I valori possibili sono `chiaro` e `scuro`.

## Sviluppo

```bash
mvn test
```

I test della finestra richiedono uno schermo e vengono saltati dove non c'è.

| Classe | Compito |
|---|---|
| `Mossa`, `Esito`, `Partita` | Regole, punti e fasi del gioco, senza grafica |
| `FinestraGioco`, `Riquadro`, `IconaMossa` | Interfaccia Swing |
| `Tema`, `Tavolozza` | Tema chiaro o scuro e colori |
| `Main` | Avvio |

Il progetto usa [FlatLaf](https://www.formdev.com/flatlaf/) per l'aspetto e [JUnit](https://junit.org/) per i test.

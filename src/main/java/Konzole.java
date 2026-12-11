import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.reader.impl.completer.StringsCompleter;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Konzole {

    public static final String[] PRIKAZY = {
            "napoveda",
            "mapa",
            "stav",
            "cekej",
            "inventar",
            "akce",
            "sklad",
            "jdi",
            "jdi les",
            "jdi jezero",
            "jdi tabor",
            "jdi jeskyne",
            "jdi zajic",
            "uloz",
            "nacti",
            "pouzij",
            "odhod",
            "odpocinek",
            "spi",
            "konec"
    };


    private static final boolean NAHRADNI_DOPLNOVANI = true;

    private static final int MIN_DELKA_PRO_DOPLNENI = 2;

    private final Terminal terminal;
    private final LineReader reader;
    private final Scanner scanner;
    private final boolean dumbTerminal;

    public Konzole() throws IOException {

        if (Boolean.getBoolean("whiteout.okno")) {
            // Spuštěno přes Okno.java: vstup a výstup jdou přes System.in / System.out
            terminal = null;
            reader = null;
            dumbTerminal = false;
            scanner = new Scanner(System.in);
        } else {
            terminal = TerminalBuilder.builder()
                    .system(true)
                    .build();

            dumbTerminal = Terminal.TYPE_DUMB.equals(terminal.getType())
                    || Terminal.TYPE_DUMB_COLOR.equals(terminal.getType());

            reader = LineReaderBuilder.builder()
                    .terminal(terminal)
                    .completer(new StringsCompleter(PRIKAZY))
                    .build();

            scanner = new Scanner(new VstupniStream());
        }
    }

    public Scanner getScanner() {
        return scanner;
    }

    public void close() throws IOException {
        scanner.close();
        if (terminal != null) {
            terminal.close();
        }
    }

    private String doplnPoEnteru(String vstup) {

        String text = vstup.trim().toLowerCase();

        if (text.length() < MIN_DELKA_PRO_DOPLNENI) {
            return vstup;
        }

        List<String> shody = new ArrayList<>();

        for (String prikaz : PRIKAZY) {
            if (prikaz.equals(text)) {
                return vstup; // přesný příkaz, nic se nedoplňuje
            }
            if (prikaz.startsWith(text)) {
                shody.add(prikaz);
            }
        }

        if (shody.isEmpty()) {
            return vstup;
        }

        if (shody.size() == 1) {
            terminal.writer().println("-> " + shody.get(0));
            terminal.writer().flush();
            return shody.get(0);
        }

        terminal.writer().println("Možnosti: " + String.join(", ", shody));
        terminal.writer().flush();
        return null;
    }

    private class VstupniStream extends InputStream {

        private byte[] radek = new byte[0];
        private int pozice = 0;

        private boolean nactiRadek() {

            try {
                String vstup = reader.readLine();

                if (dumbTerminal && NAHRADNI_DOPLNOVANI) {
                    String doplneno = doplnPoEnteru(vstup);

                    while (doplneno == null) {
                        vstup = reader.readLine();
                        doplneno = doplnPoEnteru(vstup);
                    }

                    vstup = doplneno;
                }

                radek = (vstup + "\n").getBytes(StandardCharsets.UTF_8);
                pozice = 0;
                return true;

            } catch (EndOfFileException e) {
                return false;

            } catch (UserInterruptException e) {
                radek = "\n".getBytes(StandardCharsets.UTF_8);
                pozice = 0;
                return true;
            }
        }

        @Override
        public int read() {

            if (pozice >= radek.length) {
                if (!nactiRadek()) {
                    return -1;
                }
            }

            return radek[pozice++] & 0xFF;
        }

        @Override
        public int read(byte[] data, int offset, int delka) {

            if (delka == 0) {
                return 0;
            }

            if (pozice >= radek.length) {
                if (!nactiRadek()) {
                    return -1;
                }
            }

            int pocet = Math.min(delka, radek.length - pozice);

            System.arraycopy(radek, pozice, data, offset, pocet);

            pozice += pocet;

            return pocet;
        }

        @Override
        public void close() {
        }
    }
}
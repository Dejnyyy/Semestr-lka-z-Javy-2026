import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

// Grafické okno hry: vlevo obrázek (HerniPanel), vpravo konzole.
// Hra samotná se nemění – jen přesměrujeme System.out a System.in do okna.
public class Okno {

    private static JTextArea vypis;
    private static PipedOutputStream doHry;
    private static HerniPanel herniPanel;

    // Spuštění hry v okně (místo Main spusť tuhle třídu)
    public static void main(String[] args) throws IOException {

        // roura: co hráč napíše do políčka, to si hra přečte přes Scanner(System.in)
        PipedInputStream vstupHry = new PipedInputStream();
        doHry = new PipedOutputStream(vstupHry);

        SwingUtilities.invokeLater(Okno::vytvorOkno);

        System.setIn(vstupHry);
        System.setOut(new PrintStream(new VypisDoOkna(), true, StandardCharsets.UTF_8));

        // spustíme normální hru
        Main.main(args);

        // po příkazu konec zavřeme okno
        System.exit(0);
    }

    // Main nám po vytvoření hry pošle objekty, ze kterých se kreslí levý panel
    public static void nastavHru(Mapa mapa, Cas cas, Statistiky statistiky, Klima klima) {
        if (herniPanel != null) {
            herniPanel.nastavHru(mapa, cas, statistiky, klima);
        }
    }

    private static void vytvorOkno() {
        JFrame okno = new JFrame("WHITEOUT");
        okno.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        okno.setSize(1300, 800);
        okno.setLayout(new BorderLayout());

        // LEVÁ ČÁST – grafika
        herniPanel = new HerniPanel();
        herniPanel.setPreferredSize(new Dimension(420, 800));
        okno.add(herniPanel, BorderLayout.WEST);

        // PRAVÁ ČÁST – konzole
        vypis = new JTextArea();
        vypis.setEditable(false);
        vypis.setLineWrap(true);
        vypis.setWrapStyleWord(true);
        vypis.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        vypis.setBackground(new Color(20, 24, 30));
        vypis.setForeground(new Color(220, 225, 230));
        vypis.setMargin(new Insets(10, 10, 10, 10));

        JTextField policko = new JTextField();
        policko.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        policko.setBackground(new Color(35, 40, 48));
        policko.setForeground(Color.WHITE);
        policko.setCaretColor(Color.WHITE);

        // Enter = pošleme řádek do hry
        policko.addActionListener(e -> {
            String radek = policko.getText();
            policko.setText("");
            vypis.append(radek + "\n");
            try {
                doHry.write((radek + "\n").getBytes(StandardCharsets.UTF_8));
                doHry.flush();
            } catch (IOException chyba) {
                vypis.append("Chyba vstupu: " + chyba.getMessage() + "\n");
            }
        });

        JPanel konzole = new JPanel(new BorderLayout());
        konzole.add(new JScrollPane(vypis), BorderLayout.CENTER);
        konzole.add(policko, BorderLayout.SOUTH);
        okno.add(konzole, BorderLayout.CENTER);

        okno.setLocationRelativeTo(null);
        okno.setVisible(true);
        policko.requestFocusInWindow();
    }

    // Všechno, co hra vypíše přes System.out, přidáme do textového pole
    private static class VypisDoOkna extends OutputStream {

        @Override
        public void write(int b) {
            write(new byte[]{(byte) b}, 0, 1);
        }

        @Override
        public void write(byte[] b, int off, int len) {
            String text = new String(b, off, len, StandardCharsets.UTF_8);

            // barvy z třídy Barvy fungují jen v konzoli, v okně je smažeme
            text = text.replaceAll("\u001B\\[[0-9;]*m", "");

            String hotovyText = text;
            SwingUtilities.invokeLater(() -> {
                if (vypis != null) {
                    vypis.append(hotovyText);
                    vypis.setCaretPosition(vypis.getDocument().getLength());
                }
            });
        }
    }
}

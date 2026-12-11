import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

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

    private static final List<String> historie = new ArrayList<>();
    private static int historiePozice = 0;

    // Spuštění hry v okně (místo Main spusť tuhle třídu)
    public static void main(String[] args) throws IOException {
        System.err.println("DIAGNOSTIKA: Okno.main spuštěno");
        System.setProperty("whiteout.okno", "true");

        // roura: co hráč napíše do políčka, to si hra přečte přes Scanner(System.in)
        PipedInputStream vstupHry = new PipedInputStream();
        doHry = new PipedOutputStream(vstupHry);

        SwingUtilities.invokeLater(Okno::vytvorOkno);

        System.setIn(vstupHry);
        System.setOut(new PrintStream(new VypisDoOkna(), true, StandardCharsets.UTF_8));

        // spustíme normální hru
        // spustíme normální hru
        try {
            Main.main(args);
        } catch (Throwable chyba) {
            chyba.printStackTrace();
        }
        System.err.println("DIAGNOSTIKA: Main.main skončil");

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

        herniPanel = new HerniPanel();
        herniPanel.setPreferredSize(new Dimension(420, 800));
        okno.add(herniPanel, BorderLayout.WEST);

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

        policko.setFocusTraversalKeysEnabled(false);

        // Enter = pošleme řádek do hry
        policko.addActionListener(e -> {
            String radek = policko.getText();
            policko.setText("");
            vypis.append(radek + "\n");

            if (!radek.isBlank()) {
                historie.add(radek);
            }
            historiePozice = historie.size();

            try {
                doHry.write((radek + "\n").getBytes(StandardCharsets.UTF_8));
                doHry.flush();
            } catch (IOException chyba) {
                vypis.append("Chyba vstupu: " + chyba.getMessage() + "\n");
            }
        });

        policko.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_TAB, 0), "doplnit");
        policko.getActionMap().put("doplnit", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doplnPolicko(policko);
            }
        });

        policko.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "historieNahoru");
        policko.getActionMap().put("historieNahoru", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!historie.isEmpty() && historiePozice > 0) {
                    historiePozice--;
                    policko.setText(historie.get(historiePozice));
                }
            }
        });

        policko.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "historieDolu");
        policko.getActionMap().put("historieDolu", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (historiePozice < historie.size() - 1) {
                    historiePozice++;
                    policko.setText(historie.get(historiePozice));
                } else {
                    historiePozice = historie.size();
                    policko.setText("");
                }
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


    // Doplnění příkazu klávesou TAB
    private static void doplnPolicko(JTextField policko) {
        String text = policko.getText().toLowerCase();

        if (text.isBlank()) {
            return;
        }

        List<String> shody = new ArrayList<>();
        for (String prikaz : Konzole.PRIKAZY) {
            if (prikaz.startsWith(text)) {
                shody.add(prikaz);
            }
        }

        if (shody.isEmpty()) {
            return;
        }

        if (shody.size() == 1) {
            policko.setText(shody.get(0));
            return;
        }

        // víc možností: doplníme společný začátek
        String spolecny = shody.get(0);
        for (String shoda : shody) {
            while (!shoda.startsWith(spolecny)) {
                spolecny = spolecny.substring(0, spolecny.length() - 1);
            }
        }

        if (spolecny.length() > text.length()) {
            policko.setText(spolecny);
        } else {
            vypis.append("Možnosti: " + String.join(", ", shody) + "\n");
            vypis.setCaretPosition(vypis.getDocument().getLength());
        }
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

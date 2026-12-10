import javax.swing.*;
import java.awt.*;
import java.util.Random;

// Levá část okna: obrázek lokace, den a čas, počasí a ukazatele hráče.
public class HerniPanel extends JPanel {

    private Mapa mapa;
    private Cas cas;
    private Statistiky statistiky;
    private Klima klima;

    // vločky sněhu: pozice x a y
    private final int[] vlockyX = new int[80];
    private final int[] vlockyY = new int[80];

    public HerniPanel() {
        setBackground(new Color(15, 18, 24));

        Random random = new Random();
        for (int i = 0; i < vlockyX.length; i++) {
            vlockyX[i] = random.nextInt(380);
            vlockyY[i] = random.nextInt(260);
        }

        // každých 50 ms posuneme sníh a překreslíme panel
        Timer casovac = new Timer(50, e -> {
            for (int i = 0; i < vlockyY.length; i++) {
                vlockyY[i] = (vlockyY[i] + 1 + i % 3) % 260;
            }
            repaint();
        });
        casovac.start();
    }

    public void nastavHru(Mapa mapa, Cas cas, Statistiky statistiky, Klima klima) {
        this.mapa = mapa;
        this.cas = cas;
        this.statistiky = statistiky;
        this.klima = klima;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
        g2.drawString("WHITEOUT", 20, 45);

        // hra ještě nezačala (hráč vybírá předměty)
        if (mapa == null) {
            nakresliScenu(g2, ' ');
            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
            g2.drawString("Vyber si 4 předměty z trosek...", 20, 370);
            return;
        }

        // písmeno lokace (A–E) je na začátku názvu, např. "A Základní tábor"
        String nazev = mapa.getPozice().getNazev();
        nakresliScenu(g2, nazev.charAt(0));

        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        g2.drawString(nazev, 20, 370);

        g2.setColor(Color.LIGHT_GRAY);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        String hodina = String.format("%02d:00", cas.getHodina());
        g2.drawString("Den " + cas.getDen() + "/10   " + hodina + "   " + klima.getPocasi(), 20, 400);

        // ukazatele hráče
        int y = 440;
        for (Statistiky.Ukazatel ukazatel : Statistiky.Ukazatel.values()) {
            nakresliUkazatel(g2, ukazatel.toString(), statistiky.get(ukazatel), y);
            y += 45;
        }
    }

    // jeden ukazatel: název, pruh a číslo
    private void nakresliUkazatel(Graphics2D g2, String nazev, int hodnota, int y) {
        g2.setColor(Color.LIGHT_GRAY);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        g2.drawString(nazev, 20, y);
        g2.drawString(hodnota + "", 360, y);

        // pozadí pruhu
        g2.setColor(new Color(45, 50, 60));
        g2.fillRect(20, y + 6, 370, 14);

        // barva podle hodnoty: zelená / žlutá / červená
        if (hodnota > 50) {
            g2.setColor(new Color(80, 190, 110));
        } else if (hodnota > 25) {
            g2.setColor(new Color(230, 190, 60));
        } else {
            g2.setColor(new Color(220, 70, 70));
        }
        g2.fillRect(20, y + 6, 370 * Math.max(0, hodnota) / 100, 14);
    }

    // obrázek lokace v rámečku 380 x 260
    private void nakresliScenu(Graphics2D g2, char lokace) {
        int x = 20;
        int y = 70;

        // obloha
        if (lokace == 'D') {
            g2.setColor(new Color(40, 40, 45));
        } else {
            g2.setColor(new Color(60, 80, 110));
        }
        g2.fillRect(x, y, 380, 260);

        // sníh na zemi
        g2.setColor(new Color(225, 232, 240));
        g2.fillRect(x, y + 190, 380, 70);

        if (lokace == 'A') {
            nakresliTabor(g2, x, y);
        } else if (lokace == 'B') {
            nakresliLes(g2, x, y);
        } else if (lokace == 'C') {
            nakresliJezero(g2, x, y);
        } else if (lokace == 'D') {
            nakresliJeskyni(g2, x, y);
        } else if (lokace == 'E') {
            nakresliZajice(g2, x, y);
        }

        // padající sníh, při sněžení a bouři víc vloček
        int pocetVlocek = 30;
        if (klima != null && (klima.getPocasi() == Klima.pocasi.SNĚŽENÍ || klima.getPocasi() == Klima.pocasi.BOUŘE)) {
            pocetVlocek = vlockyX.length;
        }
        g2.setColor(Color.WHITE);
        for (int i = 0; i < pocetVlocek; i++) {
            g2.fillOval(x + vlockyX[i], y + vlockyY[i], 3, 3);
        }

        g2.setColor(Color.GRAY);
        g2.drawRect(x, y, 380, 260);
    }

    private void nakresliTabor(Graphics2D g2, int x, int y) {
        // stan
        g2.setColor(new Color(150, 90, 50));
        g2.fillPolygon(new int[]{x + 60, x + 140, x + 220}, new int[]{y + 200, y + 110, y + 200}, 3);
        // vrak vrtulníku
        g2.setColor(new Color(90, 95, 100));
        g2.fillRoundRect(x + 240, y + 150, 110, 50, 30, 30);
        // oheň
        g2.setColor(new Color(240, 130, 30));
        g2.fillPolygon(new int[]{x + 180, x + 195, x + 210}, new int[]{y + 215, y + 180, y + 215}, 3);
        g2.setColor(new Color(110, 70, 40));
        g2.fillRect(x + 175, y + 213, 40, 6);
    }

    private void nakresliLes(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(30, 80, 50));
        for (int i = 0; i < 6; i++) {
            int stromX = x + 20 + i * 60;
            g2.fillPolygon(new int[]{stromX, stromX + 25, stromX + 50}, new int[]{y + 200, y + 80, y + 200}, 3);
        }
    }

    private void nakresliJezero(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(150, 200, 230));
        g2.fillOval(x + 50, y + 185, 280, 55);
        g2.setColor(new Color(90, 100, 120));
        g2.fillPolygon(new int[]{x, x + 120, x + 240}, new int[]{y + 190, y + 70, y + 190}, 3);
    }

    private void nakresliJeskyni(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(100, 100, 105));
        g2.fillRect(x, y + 40, 380, 150);
        g2.setColor(Color.BLACK);
        g2.fillArc(x + 110, y + 90, 160, 200, 0, 180);
    }

    private void nakresliZajice(Graphics2D g2, int x, int y) {
        g2.setColor(Color.WHITE);
        g2.fillOval(x + 160, y + 160, 70, 50);   // tělo
        g2.fillOval(x + 210, y + 140, 40, 35);   // hlava
        g2.fillOval(x + 215, y + 100, 10, 45);   // ucho
        g2.fillOval(x + 230, y + 100, 10, 45);   // ucho
        g2.setColor(Color.BLACK);
        g2.fillOval(x + 235, y + 152, 5, 5);     // oko
    }
}

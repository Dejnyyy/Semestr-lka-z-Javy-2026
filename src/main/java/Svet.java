import java.util.Random;

// věci, které potřebují všechny akce s předměty
public class Svet {

    final Cas cas;
    final Statistiky statistiky;
    final Klima klima;
    final Mapa mapa;
    final Inventar inventar;
    final Ohen ohen;
    final Random random;

    public Svet(Cas cas, Statistiky statistiky, Klima klima, Mapa mapa, Inventar inventar, Ohen ohen, Random random) {
        this.cas = cas;
        this.statistiky = statistiky;
        this.klima = klima;
        this.mapa = mapa;
        this.inventar = inventar;
        this.ohen = ohen;
        this.random = random;
    }

    // volá Statistiky každou hodinu: u ohně v táboře se ohřeju, deka nebo vložka ubere úbytek o 1
    public void teplo(Statistiky staty, Lokace pozice) {
        int ubytek = switch (klima.getPocasi()) {
            case JASNO -> 3;
            case SNĚŽENÍ -> 4;
            case MRÁZ -> 5;
            case BOUŘE -> 6;
        };
        if (pozice.getNazev().equals("A Základní tábor") && ohen.hori()) {
            staty.zmen(Statistiky.Ukazatel.TEPLOTA, ubytek + 10);
        } else if (inventar.obsahujePredmet(Inventar.TypPredmetu.TERMODEKA)
                || inventar.obsahujePredmet(Inventar.TypPredmetu.IZOLACNI_VLOZKA)) {
            staty.zmen(Statistiky.Ukazatel.TEPLOTA, 1);
        }
    }

    public int pocet(Inventar.TypPredmetu predmet) {
        return (int) inventar.getPredmety().stream().filter(p -> p == predmet).count();
    }

    public void pridej(Inventar.TypPredmetu predmet, int kolik) {
        for (int i = 0; i < kolik; i++) {
            inventar.pridejPredmet(predmet);
        }
    }

    public void odeber(Inventar.TypPredmetu predmet, int kolik) {
        for (int i = 0; i < kolik; i++) {
            inventar.getPredmety().remove(predmet);
        }
    }

    // inventář má 16 slotů
    public boolean maMisto(int kolik) {
        if (inventar.getPocetPredmetu() + kolik > 16) {
            System.out.println(Barvy.cervena + "Nemáš místo, potřebuješ " + kolik + " volné sloty." + Barvy.reset);
            return false;
        }
        return true;
    }
}

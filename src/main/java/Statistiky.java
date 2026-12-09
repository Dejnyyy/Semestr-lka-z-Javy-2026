import java.util.EnumMap;
import java.util.Map;

public class Statistiky {
    public enum Ukazatel {
        ZDRAVI,
        SYTOST,
        VODA,
        TEPLOTA,
        ENERGIE,
        PSYCHIKA
    }

    private final Map<Ukazatel, Integer> hodnoty = new EnumMap<>(Ukazatel.class);

    // teplo od ohně a deky (třída Svet)
    private Svet svet;

    public void setSvet(Svet svet) {
        this.svet = svet;
    }

    public Statistiky() {
        hodnoty.put(Ukazatel.ZDRAVI, 100);
        hodnoty.put(Ukazatel.SYTOST, 85);
        hodnoty.put(Ukazatel.VODA, 85);
        hodnoty.put(Ukazatel.TEPLOTA, 75);
        hodnoty.put(Ukazatel.ENERGIE, 90);
        hodnoty.put(Ukazatel.PSYCHIKA, 80);
    }

    public int get(Ukazatel ukazatel) {
        return hodnoty.get(ukazatel);
    }

    public void zmen(Ukazatel ukazatel, int zmena) {
        int novaHodnota = get(ukazatel) + zmena;

        novaHodnota = Math.clamp(novaHodnota, 0, 100);

        hodnoty.put(ukazatel, novaHodnota);
    }
    public boolean jeNaNule(Ukazatel ukazatel) {
        return get(ukazatel) == 0;
    }

    public void vypisStatistiky() {
        for (Ukazatel ukazatel : Ukazatel.values()) {

            int hodnota = get(ukazatel);

            boolean kritickyStav = switch (ukazatel) {
                case ZDRAVI, VODA -> hodnota == 0;
                case SYTOST, TEPLOTA, ENERGIE, PSYCHIKA -> hodnota <= 20;
            };

            String barva;

            if (ukazatel == Ukazatel.TEPLOTA) {
                barva = Barvy.barvaTeploty(hodnota);
            } else {
                barva = Barvy.barvaPodleHodnoty(hodnota);
            }

            String efekt = "";

            if (kritickyStav) {
                efekt = Barvy.inverzni_blikani + Barvy.cervena;
            }

            System.out.println(
                    efekt + Barvy.cervena
                            + ukazatel + ": "
                            + Barvy.reset
                            + Barvy.progressBar(hodnota, barva)
                            + " "
                            + efekt + Barvy.cervena
                            + hodnota + "/100"
                            + Barvy.reset
            );
        }
    }
    public boolean posunHodinu(
            int posuncasu,
            Lokace pozice,
            Klima klima) {
        for (int i = 0; i < posuncasu; i++) {

            // ještě je potřeba vytvořit aktivity podle kterých se budou měnit statistiky

            // 1. Pasivní úbytek
            zmen(Ukazatel.SYTOST, -2);
            zmen(Ukazatel.VODA, -2);


            if (!pozice.getNazev().equals("A Základní tábor")) {
                zmen(Ukazatel.PSYCHIKA, -1);
            }

            //čím nižší klima tím více nám to za každou hodinu bere teplotu a energie
            //TODO potřeba toto vynechat pokud člověk spí
            if (klima.getPocasi() == Klima.pocasi.JASNO) {
                zmen(Ukazatel.TEPLOTA, -3);
            } else if (klima.getPocasi() == Klima.pocasi.SNĚŽENÍ) {
                zmen(Ukazatel.TEPLOTA, -4);
            } else if (klima.getPocasi() == Klima.pocasi.MRÁZ) {
                zmen(Ukazatel.TEPLOTA, -5);
            } else if (klima.getPocasi() == Klima.pocasi.BOUŘE) {
                zmen(Ukazatel.TEPLOTA, -6);
            }
            if (klima.getPocasi() == Klima.pocasi.SNĚŽENÍ) {
                zmen(Ukazatel.ENERGIE, -1);
            } else if (klima.getPocasi() == Klima.pocasi.MRÁZ) {
                zmen(Ukazatel.ENERGIE, -2);
            } else if (klima.getPocasi() == Klima.pocasi.BOUŘE) {
                zmen(Ukazatel.ENERGIE, -3);
            }

            if (svet != null) {
                svet.teplo(this, pozice);
            }

            // 2. Penalizace psychiky
            if (get(Ukazatel.SYTOST) <= 20) {
                zmen(Ukazatel.PSYCHIKA, -1);
            }

            if (get(Ukazatel.TEPLOTA) <= 20) {
                zmen(Ukazatel.PSYCHIKA, -1);
            }

            if (get(Ukazatel.ENERGIE) <= 20) {
                zmen(Ukazatel.PSYCHIKA, -1);
            }

            // 3. Poškození zdraví
            int poskozeni = 0;

            if (jeNaNule(Ukazatel.SYTOST)) {
                poskozeni += 3;
            }

            if (jeNaNule(Ukazatel.VODA)) {
                poskozeni += 4;
            }

            if (jeNaNule(Ukazatel.TEPLOTA)) {
                poskozeni += 4;
            }

            if (jeNaNule(Ukazatel.ENERGIE)) {
                poskozeni += 2;
            }

            if (jeNaNule(Ukazatel.PSYCHIKA)) {
                poskozeni += 1;
            }

            // Potřeba dodat až bude přidán spánek = Regenerace během spánku


            // 5. Vyhodnocení zdraví
            if (poskozeni > 0) {
                zmen(Ukazatel.ZDRAVI, -poskozeni);

                if (jeNaNule(Ukazatel.ZDRAVI)) {
                    return false;
                }
            }
        }
        return true;
    }
}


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

}


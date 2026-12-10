import java.util.Scanner;

// jeskyně: jednou denně najdeš 2 náhodné předměty
public class ProhledaniJeskyne extends CasovaAkce {

    // co se dá v jeskyni najít
    private final Inventar.TypPredmetu[] nalezy = {
            Inventar.TypPredmetu.DREVO,
            Inventar.TypPredmetu.SYROVA_POTRAVA,
            Inventar.TypPredmetu.NEZPRACOVANA_VODA,
            Inventar.TypPredmetu.OBVAZ,
            Inventar.TypPredmetu.TALISMAN,
            Inventar.TypPredmetu.IZOLACNI_VLOZKA
    };

    // den, kdy hráč jeskyni naposledy prohledal (-1 = ještě nikdy)
    private int denProhledani = -1;

    public ProhledaniJeskyne(Svet svet) {
        super(svet, "Prohledat jeskyni", 2, 3);
    }

    @Override
    protected boolean priprav(Scanner ctecka) {
        if (denProhledani == svet.cas.getDen()) {
            System.out.println("Dnes už jsi jeskyni prohledal. Přijď zítra.");
            return false;
        }
        return svet.maMisto(2);
    }

    @Override
    protected void dokonci() {
        denProhledani = svet.cas.getDen();

        for (int i = 0; i < 2; i++) {
            Inventar.TypPredmetu nalez = nalezy[svet.random.nextInt(nalezy.length)];
            svet.pridej(nalez, 1);
            System.out.println(Barvy.zelena + "Našel jsi: " + nalez + Barvy.reset);
        }
    }
}

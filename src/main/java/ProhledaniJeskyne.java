import java.util.ArrayList;
import java.util.Scanner;

// jeskyně: jednou denně si vybereš 2 startovní předměty, které nemáš
public class ProhledaniJeskyne extends CasovaAkce {

    // stejné předměty jako na začátku hry
    private final Inventar.TypPredmetu[] starterPredmety = {
            Inventar.TypPredmetu.SEKERA,
            Inventar.TypPredmetu.NUZ,
            Inventar.TypPredmetu.ZAPALOVAC,
            Inventar.TypPredmetu.KRESADLO,
            Inventar.TypPredmetu.LEKARNICKA,
            Inventar.TypPredmetu.TERMODEKA,
            Inventar.TypPredmetu.SPACI_PYTEL,
            Inventar.TypPredmetu.KOVOVA_NADOBA,
            Inventar.TypPredmetu.RYBARSKA_VYBAVA,
            Inventar.TypPredmetu.NOUZOVE_POTRAVINY,
            Inventar.TypPredmetu.SVITILNA,
            Inventar.TypPredmetu.PITNA_VODA
    };

    // den, kdy hráč jeskyni naposledy prohledal (-1 = ještě nikdy)
    private int denProhledani = -1;

    // co si hráč vybral, přidá se v dokonci()
    private final ArrayList<Inventar.TypPredmetu> vybrane = new ArrayList<>();

    public ProhledaniJeskyne(Svet svet) {
        super(svet, "Prohledat jeskyni", 2, 3);
    }

    @Override
    protected boolean priprav(Scanner ctecka) {
        if (denProhledani == svet.cas.getDen()) {
            System.out.println("Dnes už jsi jeskyni prohledal. Přijď zítra.");
            return false;
        }

        if (!svet.maMisto(2)) {
            return false;
        }

        // nabídka = startovní předměty, které hráč nemá
        ArrayList<Inventar.TypPredmetu> nabidka = new ArrayList<>();
        for (Inventar.TypPredmetu predmet : starterPredmety) {
            if (!svet.inventar.obsahujePredmet(predmet)) {
                nabidka.add(predmet);
            }
        }

        vybrane.clear();

        // vybíráme 2x, vybraný předmět z nabídky zmizí
        for (int kolo = 1; kolo <= 2 && !nabidka.isEmpty(); kolo++) {
            System.out.println("\nV jeskyni leží zásoby z trosek:");
            for (int i = 0; i < nabidka.size(); i++) {
                System.out.println((i + 1) + ". " + nabidka.get(i));
            }

            int cislo = zeptejSe(ctecka, "Vyber " + kolo + ". předmět", nabidka.size());
            if (cislo == 0) {
                return false;
            }

            vybrane.add(nabidka.remove(cislo - 1));
        }

        return !vybrane.isEmpty();
    }

    @Override
    protected void dokonci() {
        denProhledani = svet.cas.getDen();

        for (Inventar.TypPredmetu predmet : vybrane) {
            svet.pridej(predmet, 1);
            System.out.println(Barvy.zelena + "Vzal sis: " + predmet + Barvy.reset);
        }
    }
}

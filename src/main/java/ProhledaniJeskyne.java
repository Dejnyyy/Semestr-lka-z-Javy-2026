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

        // ptáme se, dokud hráč nevybere 2 předměty (jde napsat "1 2" najednou nebo po jednom)
        while (vybrane.size() < 2 && !nabidka.isEmpty()) {
            System.out.println("\nV jeskyni leží zásoby z trosek:");
            for (int i = 0; i < nabidka.size(); i++) {
                System.out.println((i + 1) + ". " + nabidka.get(i));
            }

            System.out.print("Vyber ještě " + (2 - vybrane.size()) + " (čísla odděl mezerou, 0 = odejít): ");
            String[] cisla = ctecka.nextLine().trim().split("\\s+");

            // předměty z tohohle řádku, z nabídky je odebereme až potom (ať nesedí čísla vedle)
            ArrayList<Inventar.TypPredmetu> zRadku = new ArrayList<>();

            for (String text : cisla) {
                int cislo;
                try {
                    cislo = Integer.parseInt(text);
                } catch (NumberFormatException e) {
                    System.out.println("Neplatná volba: " + text);
                    continue;
                }

                if (cislo == 0) {
                    return false;
                }

                if (cislo < 1 || cislo > nabidka.size()) {
                    System.out.println("Neplatná volba: " + text);
                    continue;
                }

                Inventar.TypPredmetu predmet = nabidka.get(cislo - 1);
                if (!zRadku.contains(predmet) && vybrane.size() + zRadku.size() < 2) {
                    zRadku.add(predmet);
                }
            }

            for (Inventar.TypPredmetu predmet : zRadku) {
                vybrane.add(predmet);
                nabidka.remove(predmet);
            }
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

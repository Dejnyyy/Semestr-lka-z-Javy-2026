import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class AkceHrace {

    private final Mapa mapa;
    private final Lokace tabor;
    private final Cas cas;
    private final Statistiky statistiky;
    private final Klima klima;
    private final Inventar inventar;
    private final Random random = new Random();
    private Ohen ohen;

    public AkceHrace(Mapa mapa, Lokace tabor, Cas cas, Statistiky statistiky, Klima klima, Inventar inventar) {
        this.mapa = mapa;
        this.tabor = tabor;
        this.cas = cas;
        this.statistiky = statistiky;
        this.klima = klima;
        this.inventar = inventar;
    }

    // oheň dostanu z Main, kvůli spánku u ohně
    public void setOhen(Ohen ohen) {
        this.ohen = ohen;
    }

    // Příkaz pouzij - hráč vybere předmět číslem
    public boolean pouzijPredmet(Scanner ctecka) {
        Inventar.TypPredmetu predmet = vyberPredmet(ctecka);

        if (predmet != null && pouzij(predmet)) {
            cas.vypisCas();
        }
        // umřel jsem (hlad, zima, nebo syrové maso)
        if (statistiky.get(Statistiky.Ukazatel.ZDRAVI) <= 0) {
            System.out.println(Barvy.cervena + Barvy.thicc + "\nZEMŘEL JSI." + Barvy.reset);
            return false;
        }
        return true;
    }


    // Příkaz odhod - hráč vybere předmět číslem
    public void odhodPredmet(Scanner ctecka) {
        Inventar.TypPredmetu predmet = vyberPredmet(ctecka);
        if (predmet != null) {
            odhod(predmet);
        }
    }

    // Ptá se kolik hodin by si chtěl spinkat :)
    public boolean spi(Scanner ctecka) {
        System.out.print("Kolik hodin chceš spát? (1-8): ");

        spi(nactiCislo(ctecka));

        if (statistiky.get(Statistiky.Ukazatel.ZDRAVI) <= 0) {
            System.out.println(
                    Barvy.cervena + Barvy.thicc
                            + "\nZEMŘEL JSI."
                            + Barvy.reset
            );
            return false;
        }

        cas.vypisCas();
        return true;
    }


    public boolean pouzij(Inventar.TypPredmetu predmet) {
        Statistiky.Ukazatel ukazatel;
        int kolik;

        switch (predmet) {
            case NOUZOVE_POTRAVINY, PRIPRAVENA_POTRAVA -> { ukazatel = Statistiky.Ukazatel.SYTOST; kolik = 25; }
            case SYROVA_POTRAVA -> { ukazatel = Statistiky.Ukazatel.SYTOST; kolik = 15; }
            case PITNA_VODA -> { ukazatel = Statistiky.Ukazatel.VODA; kolik = 30; }
            case LEKARNICKA -> { ukazatel = Statistiky.Ukazatel.ZDRAVI; kolik = 30; }
            case OBVAZ -> { ukazatel = Statistiky.Ukazatel.ZDRAVI; kolik = 15; }
            case TALISMAN -> { ukazatel = Statistiky.Ukazatel.PSYCHIKA; kolik = 20; }
            default -> {
                // nástroje fungují samy, sníh se musí převařit, dřevo je na oheň
                System.out.println(Barvy.zluta + predmet + " se takhle použít nedá." + Barvy.reset);
                return false;
            }
        }

        if (!inventar.getPredmety().remove(predmet)) {
            System.out.println(Barvy.cervena + "Tento předmět nemáš." + Barvy.reset);
            return false;
        }

        // předmět zmizí hned, účinek je až po hodině
        if (!cas.pridejHodiny(1, mapa.getPozice(), statistiky, klima)) {
            return false;
        }

        statistiky.zmen(ukazatel, kolik);
        System.out.println(Barvy.zelena + "Použil jsi " + predmet + ": " + ukazatel + " +" + kolik + Barvy.reset);

        // syrové maso: 25 % že mi bude zle
        if (predmet == Inventar.TypPredmetu.SYROVA_POTRAVA && random.nextInt(100) < 25) {
            statistiky.zmen(Statistiky.Ukazatel.ZDRAVI, -8);
            System.out.println(Barvy.cervena + "Je ti zle ze syrového masa. ZDRAVI -8" + Barvy.reset);
        }
        return true;
    }

    // Odhození jednoho kusu, nestojí čas. Lano se odhodit nedá
    public boolean odhod(Inventar.TypPredmetu predmet) {
        if (predmet == Inventar.TypPredmetu.LANO || !inventar.getPredmety().remove(predmet)) {
            System.out.println(Barvy.cervena + "Tohle odhodit nejde." + Barvy.reset);
            return false;
        }
        System.out.println("Odhodil jsi " + predmet + ".");
        return true;
    }

    // Odpočinek 1 hodinu, v táboře se navíc zlepší psychika

    public boolean odpocivej() {
        if (!cas.pridejHodiny(1, mapa.getPozice(), statistiky, klima)) {
            // umřel jsem během odpočinku
            System.out.println(Barvy.cervena + Barvy.thicc + "\nZEMŘEL JSI." + Barvy.reset);
            return false;
        }

        statistiky.zmen(Statistiky.Ukazatel.ENERGIE, 5);

        if (mapa.getPozice() == tabor) {
            statistiky.zmen(Statistiky.Ukazatel.PSYCHIKA, 3);
        }

        System.out.println(Barvy.zelena + "Odpočinul sis." + Barvy.reset);
        cas.vypisCas();

        return true;
    }


    // Spánek jen v táboře, 1 až 8 hodin, počítá se po hodinách
    public boolean spi(int hodiny) {
        if (mapa.getPozice() != tabor || hodiny < 1 || hodiny > 8) {
            System.out.println(Barvy.cervena + "Spát můžeš jen v táboře a 1 až 8 hodin." + Barvy.reset);
            return false;
        }

        boolean spacak = inventar.obsahujePredmet(Inventar.TypPredmetu.SPACI_PYTEL);

        for (int i = 0; i < hodiny; i++) {
            if (!cas.pridejHodiny(1, tabor, statistiky, klima)) {
                return false;
            }
            // dobrý spánek u ohně nebo ve spacáku, v teple a s dobrou psychikou, spacák dá +2 navíc
            boolean uOhne = ohen != null && ohen.hori();
            boolean dobry = (spacak || uOhne) && statistiky.get(Statistiky.Ukazatel.TEPLOTA) >= 40
                    && statistiky.get(Statistiky.Ukazatel.PSYCHIKA) >= 30;
            statistiky.zmen(Statistiky.Ukazatel.ENERGIE, (dobry ? 12 : 8) + (spacak ? 4 : 2));
            statistiky.zmen(Statistiky.Ukazatel.PSYCHIKA, dobry ? 2 : -1);
        }

        System.out.println(Barvy.zelena + "Spal jsi " + hodiny + " h." + Barvy.reset);
        return true;
    }

    // Kolik kusů předmětu hráč má
    public int pocet(Inventar.TypPredmetu predmet) {
        return (int) inventar.getPredmety().stream().filter(p -> p == predmet).count();
    }

    // Vypíše předměty s čísly (každý jen jednou i s počtem kusů) a hráč jeden vybere
    private Inventar.TypPredmetu vyberPredmet(Scanner ctecka) {
        ArrayList<Inventar.TypPredmetu> druhy = new ArrayList<>();
        for (Inventar.TypPredmetu predmet : inventar.getPredmety()) {
            if (!druhy.contains(predmet)) {
                druhy.add(predmet);
            }
        }

        for (int i = 0; i < druhy.size(); i++) {
            System.out.println((i + 1) + ". " + druhy.get(i) + " ×" + pocet(druhy.get(i)));
        }
        System.out.print("Číslo předmětu (0 = zpět): ");

        int cislo = nactiCislo(ctecka);
        if (cislo < 1 || cislo > druhy.size()) {
            return null;
        }
        return druhy.get(cislo - 1);
    }

    // Přečte číslo z klávesnice, když to není číslo, vrátí 0
    private int nactiCislo(Scanner ctecka) {
        try {
            return Integer.parseInt(ctecka.nextLine().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}

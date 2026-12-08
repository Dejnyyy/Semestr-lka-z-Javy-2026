
import java.util.ArrayList;

public class Inventar {

    public enum TypPredmetu {

        // Počáteční předměty
        SEKERA,
        NUZ,
        ZAPALOVAC,
        KRESADLO,
        LEKARNICKA,
        TERMODEKA,
        SPACI_PYTEL,
        KOVOVA_NADOBA,
        RYBARSKA_VYBAVA,
        NOUZOVE_POTRAVINY,
        SVITILNA,
        PITNA_VODA,

        // Běžné a vzácné itemy
        DREVO,
        NEZPRACOVANA_VODA,
        SYROVA_POTRAVA,
        PRIPRAVENA_POTRAVA,
        OBVAZ,
        TALISMAN,
        IZOLACNI_VLOZKA,
        LANO
    }

    // Maximální kapacita inventáře
    private final int MAX_SLOTU = 16;

    // Seznam předmětů hráče
    private final ArrayList<TypPredmetu> predmety = new ArrayList<>();

    // Přidání předmětu do inventáře
    public void pridejPredmet(TypPredmetu predmet) {

        if (predmety.size() < MAX_SLOTU) {
            predmety.add(predmet);
        }
    }

    // Vrátí počet předmětů v inventáři
    public int getPocetPredmetu() {
        return predmety.size();
    }

    // Zkontroluje, jestli hráč předmět už vlastní
    public boolean obsahujePredmet(TypPredmetu predmet) {
        return predmety.contains(predmet);
    }

    public ArrayList<TypPredmetu> getPredmety() {
        return predmety;
    }

    // Při načtení hry se inventář přepíše
    public void nahradPredmety(ArrayList<TypPredmetu> novePredmety) {
        predmety.clear();
        predmety.addAll(novePredmety);
    }

    // Odebere jeden kus, false když ho hráč nemá
    public boolean odeberPredmet(TypPredmetu predmet) {
        return predmety.remove(predmet);
    }

    // Kolik kusů od předmětu hráč má
    public int pocet(TypPredmetu predmet) {
        return (int) predmety.stream().filter(p -> p == predmet).count();
    }

    // Každý předmět jen jednou, aby šly očíslovat, i když jich je víc kusů
    private ArrayList<TypPredmetu> getDruhyPredmetu() {
        ArrayList<TypPredmetu> druhy = new ArrayList<>();
        for (TypPredmetu predmet : predmety) {
            if (!druhy.contains(predmet)) {
                druhy.add(predmet);
            }
        }
        return druhy;
    }

    // Předmět podle čísla z výpisu inventáře (od 1), když takové číslo není, vrátí null
    public TypPredmetu podleCisla(int cislo) {
        ArrayList<TypPredmetu> druhy = getDruhyPredmetu();
        if (cislo < 1 || cislo > druhy.size()) {
            return null;
        }
        return druhy.get(cislo - 1);
    }

    // Výpis z inventáře, očíslovaný a s počtem kusů
    public void vypisInventar() {

        System.out.println("\n INVENTÁŘ HRÁČE ");

        ArrayList<TypPredmetu> druhy = getDruhyPredmetu();
        for (int i = 0; i < druhy.size(); i++) {
            System.out.println((i + 1) + ". " + druhy.get(i) + " ×" + pocet(druhy.get(i)));
        }

        System.out.println("Sloty: " + predmety.size() + "/" + MAX_SLOTU);
    }
}

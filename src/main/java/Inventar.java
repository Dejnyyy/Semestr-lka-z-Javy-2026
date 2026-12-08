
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

    // Seznam předmětů (potřeba pro uložení hry a použití předmětů)
    public ArrayList<TypPredmetu> getPredmety() {
        return predmety;
    }

    // Výpis z inventáře
    public void vypisInventar() {

        System.out.println("\n INVENTÁŘ HRÁČE ");

        for (TypPredmetu predmet : predmety) {
            System.out.println("- " + predmet);
        }

        System.out.println("Sloty: " + predmety.size() + "/" + MAX_SLOTU);
    }
}

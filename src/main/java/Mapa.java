import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class Mapa {

    private HashSet<Lokace> mapa;
    private HashMap<Lokace, ArrayList<Lokace>> spojeni;
    private Lokace pozice;

    public Mapa() {
        this.mapa = new HashSet<>();
        this.spojeni = new HashMap<>();
    }

    // Tohle přidá lokaci, prostě to delam takhle
    public void pridejLokaci(Lokace novaLokace) {

        mapa.add(novaLokace);
        spojeni.put(novaLokace, new ArrayList<>());

        if (pozice == null) {
            pozice = novaLokace;
        }
    }

    // Propojení dvou lokací ve obou směrech
    public void propojLokace(Lokace lokace1, Lokace lokace2) {

        spojeni.get(lokace1).add(lokace2);
        spojeni.get(lokace2).add(lokace1);
    }

    public ArrayList<Lokace> getDostupneLokace() {
        return spojeni.get(pozice);
    }


    // Přezsouvání hráče do různých lokací
    public boolean jdiNaLokaci(Lokace cil, Inventar inventar) {

        if (cil == pozice) {
            System.out.println("Už se nacházíš v této lokaci.");
            return false;
        }

        if (cil == null) {
            System.out.println("Taková lokace neexistuje.");
            return false;
        }

        if (!spojeni.get(pozice).contains(cil)) {
            System.out.println("Do této lokace se odsud nemůžeš dostat.");
            vypisDostupneLokace();
            return false;
        }

        if (cil.isPotrebujeLano()
                && !inventar.obsahujePredmet(Inventar.TypPredmetu.LANO)) {

            System.out.println("Pro vstup do jeskyně potřebuješ lano.");
            return false;
        }

        pozice = cil;

        System.out.println("Přesunul ses do lokace: " + pozice.getNazev());
        System.out.println(pozice.vypis());

        return true;
    }

    // Výpis všech lokací
    // Výpis mapy a propojení lokací
    public void vypisMapu() {

        System.out.println("\n========== MAPA ==========");

        for (Lokace lokace : mapa) {

            System.out.println("\n" + lokace.getNazev());

            if (lokace.isPotrebujeLano()) {
                System.out.println("  (Hmmm, chtělo by to lano...)");
            }

            System.out.println("  Dostupné cesty:");

            for (Lokace soused : spojeni.get(lokace)) {
                System.out.println("  - " + soused.getNazev());
            }
        }

        System.out.println("\n==========================");
    }

    // Výpis dostupných cest z aktuální pozice
    public void vypisDostupneLokace() {

        System.out.println("\nDostupné lokace:");

        for (Lokace lokace : getDostupneLokace()) {
            System.out.println("- " + lokace.getNazev());
        }
    }

    // Najde lokaci podle názvu, když neexistuje vrátí null (potřeba při načtení hry)
    public Lokace najdiLokaci(String nazev) {
        for (Lokace lokace : mapa) {
            if (lokace.getNazev().equals(nazev)) {
                return lokace;
            }
        }
        return null;
    }

    public void vypisPozici() {
        System.out.println("Tvoje aktuální pozice: " + pozice.getNazev());
    }

    public HashSet<Lokace> getMapa() {
        return mapa;
    }

    public Lokace getPozice() {
        return pozice;
    }

    public void setPozice(Lokace pozice) {
        this.pozice = pozice;
    }

    public void setMapa(HashSet<Lokace> mapa) {
        this.mapa = mapa;
    }
}

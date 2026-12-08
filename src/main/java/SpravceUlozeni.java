import java.io.*;
import java.util.*;

public class SpravceUlozeni {

    // soubor, kam se hra ukládá
    private final String soubor;

    private final Cas cas;
    private final Klima klima;
    private final Mapa mapa;
    private final Statistiky statistiky;
    private final Inventar inventar;

    public SpravceUlozeni(String soubor, Cas cas, Klima klima, Mapa mapa, Statistiky statistiky, Inventar inventar) {
        this.soubor = soubor;
        this.cas = cas;
        this.klima = klima;
        this.mapa = mapa;
        this.statistiky = statistiky;
        this.inventar = inventar;
    }

    // Příkaz uloz, starou uloženou hru přepíše až po potvrzení
    public void ulozHru(Scanner ctecka) {
        if (new File(soubor).exists()) {
            System.out.print("Uložená hra už existuje. Přepsat? (ano/ne): ");
            if (!ctecka.nextLine().trim().equalsIgnoreCase("ano")) {
                System.out.println("Hra nebyla uložena.");
                return;
            }
        }
        try {
            uloz();
            System.out.println(Barvy.zelena + "Hra uložena." + Barvy.reset);
        } catch (IOException e) {
            System.out.println(Barvy.cervena + "Hru se nepodařilo uložit: " + e.getMessage() + Barvy.reset);
        }
    }

    // Příkaz nacti, když je soubor špatně, hra zůstane jak byla
    public void nactiHru() {
        if (!new File(soubor).exists()) {
            System.out.println("Žádná uložená hra není.");
            return;
        }
        try {
            nacti();
            System.out.println(Barvy.zelena + "Hra načtena." + Barvy.reset);
            cas.vypisCas();
            mapa.vypisPozici();
        } catch (IOException | NeplatneUlozeniException e) {
            System.out.println(Barvy.cervena + "Hru nejde načíst: " + e.getMessage() + Barvy.reset);
        }
    }

    // Uloží hru, každá hodnota na jeden řádek
    public void uloz() throws IOException {
        try (PrintWriter zapis = new PrintWriter(new FileWriter(soubor))) {
            zapis.println(cas.getDen());
            zapis.println(cas.getHodina());
            zapis.println(klima.getPocasi());
            zapis.println(mapa.getPozice().getNazev());

            for (Statistiky.Ukazatel ukazatel : Statistiky.Ukazatel.values()) {
                zapis.println(statistiky.get(ukazatel));
            }

            // na konec předměty, každý na svůj řádek
            for (Inventar.TypPredmetu predmet : inventar.getPredmety()) {
                zapis.println(predmet);
            }
        }
    }

    // Načte hru ve stejném pořadí, jak se ukládala
    public void nacti() throws IOException, NeplatneUlozeniException {
        try (Scanner cteni = new Scanner(new File(soubor))) {
            int den = Integer.parseInt(cteni.nextLine());
            int hodina = Integer.parseInt(cteni.nextLine());
            Klima.pocasi pocasi = Klima.pocasi.valueOf(cteni.nextLine());

            String nazevLokace = cteni.nextLine();
            Lokace pozice = null;
            for (Lokace lokace : mapa.getMapa()) {
                if (lokace.getNazev().equals(nazevLokace)) {
                    pozice = lokace;
                }
            }

            Statistiky.Ukazatel[] ukazatele = Statistiky.Ukazatel.values();
            int[] hodnoty = new int[ukazatele.length];
            for (int i = 0; i < hodnoty.length; i++) {
                hodnoty[i] = Integer.parseInt(cteni.nextLine());
                if (hodnoty[i] < 0 || hodnoty[i] > 100) {
                    throw new NeplatneUlozeniException("Statistika musí být 0 až 100, je tam " + hodnoty[i]);
                }
            }

            ArrayList<Inventar.TypPredmetu> predmety = new ArrayList<>();
            while (cteni.hasNextLine()) {
                predmety.add(Inventar.TypPredmetu.valueOf(cteni.nextLine()));
            }

            if (pozice == null || hodina < 0 || hodina > 23 || predmety.size() > 16) {
                throw new NeplatneUlozeniException("Špatná lokace, hodina nebo moc předmětů.");
            }

            // všechno sedí, teď se přepíše hra
            cas.nastav(den, hodina);
            klima.setPocasi(pocasi);
            mapa.setPozice(pozice);
            for (int i = 0; i < hodnoty.length; i++) {
                // zmen přičítá, takže přičteme rozdíl mezi uloženou a aktuální hodnotou
                statistiky.zmen(ukazatele[i], hodnoty[i] - statistiky.get(ukazatele[i]));
            }
            inventar.getPredmety().clear();
            inventar.getPredmety().addAll(predmety);

        } catch (IllegalArgumentException | NoSuchElementException e) {
            // není to číslo, neznámé počasí nebo předmět, nebo chybí řádek
            throw new NeplatneUlozeniException("Soubor je poškozený.");
        }
    }
}

import java.io.*;
import java.util.*;

public class SpravceUlozeni {

    // soubor, kam se hra ukládá
    private final String soubor;

    public SpravceUlozeni(String soubor) {
        this.soubor = soubor;
    }

    public boolean existujeUlozeni() {
        return new File(soubor).exists();
    }

    // Uloží hru, každá hodnota na jeden řádek
    public void uloz(Cas cas, Klima klima, Mapa mapa, Statistiky statistiky, Inventar inventar)
            throws IOException {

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

    // Načte hru ve stejném pořadí, jak se ukládala. Když je soubor špatně, hra se nezmění
    public void nacti(Cas cas, Klima klima, Mapa mapa, Statistiky statistiky, Inventar inventar)
            throws IOException, NeplatneUlozeniException {

        try (Scanner cteni = new Scanner(new File(soubor))) {
            int den = Integer.parseInt(cteni.nextLine());
            int hodina = Integer.parseInt(cteni.nextLine());
            Klima.pocasi pocasi = Klima.pocasi.valueOf(cteni.nextLine());
            Lokace pozice = mapa.najdiLokaci(cteni.nextLine());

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

            // všechno sedí, teprve teď přepíšeme hru
            cas.nastav(den, hodina);
            klima.setPocasi(pocasi);
            mapa.setPozice(pozice);
            for (int i = 0; i < hodnoty.length; i++) {
                statistiky.nastav(ukazatele[i], hodnoty[i]);
            }
            inventar.nahradPredmety(predmety);

        } catch (IllegalArgumentException | NoSuchElementException e) {
            // není to číslo, neznámé počasí nebo předmět, nebo chybí řádek
            throw new NeplatneUlozeniException("Soubor je poškozený.");
        }
    }
}

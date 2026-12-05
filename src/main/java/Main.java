
import java.util.Scanner;
import java.util.HashSet;
import java.util.Set;
public class Main {

    public static void main(String[] args) {
        Mapa mapa = new Mapa();

        mapa.pridejLokaci(new Lokace("A Základní tábor", "Oheň, sklad, spánek", false));
        mapa.pridejLokaci(new Lokace("B Zasněžený les", "Dřevo, lov", false));
        mapa.pridejLokaci(new Lokace("C Zamrzlé jezero", "Voda, ryby", false));
        mapa.pridejLokaci(new Lokace("D Jeskyně", "2 náhodné předměty denně", true));
        mapa.pridejLokaci(new Lokace("E Zajíc", "Rozhovor, otázka o lano", false));

        Scanner ctecka = new Scanner(System.in);

        Inventar inventar = new Inventar();

        Inventar.TypPredmetu[] nabidka = {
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

        System.out.println("==============================");
        System.out.println("           WHITEOUT");
        System.out.println("==============================");

        // Úvod příběhu
        Pribeh.vypisUvod();

        System.out.println("\nVyber si 4 předměty pro přežití.");
        System.out.println("\nČísla odděl mezerou.");

        for (int i = 0; i < nabidka.length; i++) {
            System.out.println((i + 1) + ". " + nabidka[i]);
        }

        // Výběr čtyř předmětů
        while (inventar.getPocetPredmetu() < 4) {

            System.out.print("\nZadej čísla předmětů: ");

            String[] vybery = ctecka.nextLine().trim().split("\\s+");

            boolean platnyVyber = true;

            for (String cislo : vybery) {

                try {

                    int vyber = Integer.parseInt(cislo);

                    if (vyber < 1 || vyber > nabidka.length) {
                        System.out.println("Neplatná volba: " + cislo);
                        platnyVyber = false;
                        break;
                    }

                    Inventar.TypPredmetu vybranyPredmet = nabidka[vyber - 1];

                    if (inventar.obsahujePredmet(vybranyPredmet)) {
                        System.out.println("Tento předmět už máš vybraný: " + vybranyPredmet);
                        platnyVyber = false;
                        break;
                    }

                    if (inventar.getPocetPredmetu() >= 4) {
                        System.out.println("Můžeš vybrat maximálně 4 předměty.");
                        platnyVyber = false;
                        break;
                    }

                    inventar.pridejPredmet(vybranyPredmet);

                    System.out.println("Vybral sis: " + vybranyPredmet);

                } catch (NumberFormatException e) {
                    System.out.println("Neplatný vstup: " + cislo);
                    platnyVyber = false;
                    break;
                }
            }

            if (inventar.getPocetPredmetu() < 4) {
                System.out.println("Aktuálně vybráno: "
                        + inventar.getPocetPredmetu() + "/4");
            }
        }

        System.out.println("\nVybavení bylo potvrzeno!");

        // Výpis hráčova inventáře
        inventar.vypisInventar();

        // Pokračování příběhu
        Pribeh.vypisProbuzeni();

        // Nápověda a herní příkazy
        Napoveda napoveda = new Napoveda();

        String prikaz = "";

        while (!prikaz.equals("konec")) {

            prikaz = ctecka.nextLine();

            if (prikaz.equals("napoveda")) {
                napoveda.vypisNapovedu();
            }
            if (prikaz.equals("mapa")) {
                mapa.vypisMapu();
            }
        }

        ctecka.close();
    }
}

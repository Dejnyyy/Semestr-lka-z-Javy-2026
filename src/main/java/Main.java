
import java.util.Scanner;
import java.util.HashSet;
import java.util.Set;
public class Main {

    public static void main(String[] args) {
         Mapa mapa = new Mapa();

         // Vytvoření statistik
        Statistiky statistiky = new Statistiky();

        //Vytvoření počasí = první den je JASNO
        Klima klima = new Klima();
        klima.setPocasi(Klima.pocasi.JASNO);


        // Vytvoření lokací
        Lokace tabor = new Lokace("A Základní tábor", "Oheň, sklad, spánek", false);
        Lokace les = new Lokace("B Zasněžený les", "Dřevo, lov", false);
        Lokace jezero = new Lokace("C Zamrzlé jezero", "Voda, ryby", false);
        Lokace jeskyne = new Lokace("D Jeskyně", "2 náhodné předměty denně", true);
        Lokace zajic = new Lokace("E Zajíc", "Rozhovor, otázka o lano", false);

// Přidá to lokace do mapy
        mapa.pridejLokaci(tabor);
        mapa.pridejLokaci(les);
        mapa.pridejLokaci(jezero);
        mapa.pridejLokaci(jeskyne);
        mapa.pridejLokaci(zajic);

// Propojí lokace
        mapa.propojLokace(tabor, les);
        mapa.propojLokace(tabor, jezero);
        mapa.propojLokace(les, jeskyne);
        mapa.propojLokace(les, zajic);
        mapa.propojLokace(jezero, jeskyne);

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

        System.out.println(Barvy.zelena + "\nVyber si 4 předměty pro přežití." + Barvy.reset);
        System.out.println("\nČísla odděl mezerou.");

        for (int i = 0; i < nabidka.length; i++) {
            System.out.println(Barvy.thicc + (i + 1) + ". " + nabidka[i] + Barvy.reset);
        }

        // Výběr čtyř předmětů
        while (inventar.getPocetPredmetu() < 4) {

            System.out.print(Barvy.zelena + "\nZadej čísla předmětů: " + Barvy.reset);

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

        // Herní čas, začíná 1. den v 00:00
        Cas cas = new Cas();

        // ukládání hry a akce hráče (použití předmětů, odpočinek, spánek)
        SpravceUlozeni ulozeni = new SpravceUlozeni("whiteout_save.txt", cas, klima, mapa, statistiky, inventar);
        AkceHrace akce = new AkceHrace(mapa, tabor, cas, statistiky, klima, inventar);

        String prikaz = "";

        while (!prikaz.equals("konec")) {

            System.out.print("\nZadej příkaz: ");
            prikaz = ctecka.nextLine().trim().toLowerCase();

            switch (prikaz) {

                case "napoveda" -> napoveda.vypisNapovedu();

                case "mapa" -> mapa.vypisMapu();

                case "stav" -> {
                    cas.vypisCas();
                    klima.vypisKlima();
                    mapa.vypisPozici();
                    statistiky.vypisStatistiky();
                }

                case "cekej" -> {
                    System.out.println("Čekáš jednu hodinu...");
                    cas.pridejHodiny(1, mapa.getPozice(), statistiky, klima);
                    cas.vypisCas();
                }

                case "inventar" -> inventar.vypisInventar();

                case "jdi les" -> {
                    if (mapa.jdiNaLokaci(les, inventar)) {
                        cas.pridejHodiny(1, mapa.getPozice(), statistiky, klima);
                        cas.vypisCas();
                    }
                }

                case "jdi jezero" -> {
                    if (mapa.jdiNaLokaci(jezero, inventar)) {
                        cas.pridejHodiny(1, mapa.getPozice(), statistiky, klima);
                        cas.vypisCas();
                    }
                }

                case "jdi tabor" -> {
                    if (mapa.jdiNaLokaci(tabor, inventar)) {
                        cas.pridejHodiny(1, mapa.getPozice(), statistiky, klima);
                        cas.vypisCas();
                    }
                }

                case "jdi jeskyne" -> {
                    if (mapa.jdiNaLokaci(jeskyne, inventar)) {
                        cas.pridejHodiny(1, mapa.getPozice(), statistiky, klima);
                        cas.vypisCas();
                    }
                }

                case "jdi zajic" -> {
                    if (mapa.jdiNaLokaci(zajic, inventar)) {
                        cas.pridejHodiny(1, mapa.getPozice(), statistiky, klima);
                        cas.vypisCas();
                    }
                }

                case "uloz" -> ulozeni.ulozHru(ctecka);

                case "nacti" -> ulozeni.nactiHru();

                case "pouzij" -> akce.pouzijPredmet(ctecka);

                case "odhod" -> akce.odhodPredmet(ctecka);

                case "odpocinek" -> akce.odpocivej();

                case "spi" -> akce.spi(ctecka);

                case "konec" -> System.out.println("Končím hru...");

                default -> System.out.println("Neznámý příkaz. Zadej ''napoveda''.");
            }
        }

        ctecka.close();
    }
}

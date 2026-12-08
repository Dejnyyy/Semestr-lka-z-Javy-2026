
import java.io.IOException;
import java.util.Scanner;
import java.util.HashSet;
import java.util.Set;
public class Main {

    // sem se ukládá hra
    private static final String SOUBOR_ULOZENI = "whiteout_save.txt";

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
        int vybrano = 0;
        while (vybrano < 4) {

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

                    if (vybrano >= 4) {
                        System.out.println("Můžeš vybrat maximálně 4 předměty.");
                        platnyVyber = false;
                        break;
                    }

                    inventar.pridejPredmet(vybranyPredmet);
                    vybrano++;

                    // jídlo a voda jsou po 3 kusech
                    if (vybranyPredmet == Inventar.TypPredmetu.NOUZOVE_POTRAVINY
                            || vybranyPredmet == Inventar.TypPredmetu.PITNA_VODA) {
                        inventar.pridejPredmet(vybranyPredmet);
                        inventar.pridejPredmet(vybranyPredmet);
                    }

                    System.out.println("Vybral sis: " + vybranyPredmet);

                } catch (NumberFormatException e) {
                    System.out.println("Neplatný vstup: " + cislo);
                    platnyVyber = false;
                    break;
                }
            }

            if (vybrano < 4) {
                System.out.println("Aktuálně vybráno: "
                        + vybrano + "/4");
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

        SpravceUlozeni spravceUlozeni = new SpravceUlozeni(SOUBOR_ULOZENI);

        // použití předmětů, odpočinek, spánek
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

                case "inventar" -> {
                    inventar.vypisInventar();
                    System.out.print("Vyber předmět (0 = zpět): ");
                    Inventar.TypPredmetu predmet = inventar.podleCisla(nactiCislo(ctecka));

                    if (predmet != null) {
                        System.out.print(predmet + ": 1 použít  2 odhodit  0 zpět: ");
                        int volba = nactiCislo(ctecka);
                        if (volba == 1 && akce.pouzij(predmet)) {
                            cas.vypisCas();
                        } else if (volba == 2) {
                            akce.odhod(predmet);
                        }
                    }
                }

                case "odpocinek" -> {
                    akce.odpocivej();
                    cas.vypisCas();
                }

                case "spi" -> {
                    System.out.print("Kolik hodin chceš spát? (1-8): ");
                    if (akce.spi(nactiCislo(ctecka))) {
                        cas.vypisCas();
                    }
                }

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

                case "uloz" -> ulozHru(spravceUlozeni, ctecka, cas, klima, mapa, statistiky, inventar);

                case "nacti" -> nactiHru(spravceUlozeni, cas, klima, mapa, statistiky, inventar);

                case "konec" -> System.out.println("Končím hru...");

                default -> System.out.println("Neznámý příkaz. Zadej ''napoveda''.");
            }
        }

        ctecka.close();
    }
    // Uložení hry, starou uloženou hru přepíše až po potvrzení
    private static void ulozHru(SpravceUlozeni spravce, Scanner ctecka, Cas cas, Klima klima,
                                Mapa mapa, Statistiky statistiky, Inventar inventar) {
        if (spravce.existujeUlozeni()) {
            System.out.print("Uložená hra už existuje. Přepsat? (ano/ne): ");
            if (!ctecka.nextLine().trim().equalsIgnoreCase("ano")) {
                System.out.println("Hra nebyla uložena.");
                return;
            }
        }
        try {
            spravce.uloz(cas, klima, mapa, statistiky, inventar);
            System.out.println(Barvy.zelena + "Hra uložena." + Barvy.reset);
        } catch (IOException e) {
            System.out.println(Barvy.cervena + "Hru se nepodařilo uložit: " + e.getMessage() + Barvy.reset);
        }
    }

    // Načtení hry, když je soubor špatně, hra zůstane jak byla
    private static void nactiHru(SpravceUlozeni spravce, Cas cas, Klima klima,
                                 Mapa mapa, Statistiky statistiky, Inventar inventar) {
        if (!spravce.existujeUlozeni()) {
            System.out.println("Žádná uložená hra neexistuje.");
            return;
        }
        try {
            spravce.nacti(cas, klima, mapa, statistiky, inventar);
            System.out.println(Barvy.zelena + "Hra načtena." + Barvy.reset);
            cas.vypisCas();
            mapa.vypisPozici();
        } catch (IOException | NeplatneUlozeniException e) {
            System.out.println(Barvy.cervena + "Hru nejde načíst: " + e.getMessage() + Barvy.reset);
        }
    }
    // Přečte číslo z klávesnice, když to není číslo, vrátí 0 (= zpět)
    private static int nactiCislo(Scanner ctecka) {
        try {
            return Integer.parseInt(ctecka.nextLine().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}


import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;
public class Main {

    public static void main(String[] args) {
         Mapa mapa = new Mapa();

         // Vytvoření statistik
        Statistiky statistiky = new Statistiky();

        //Vytvoření počasí = první den je JASNO
        Klima klima = new Klima();
        klima.setPocasi(Klima.pocasi.JASNO);


        // Vytvoření lokací
        Lokace tabor = new Lokace("A Základní tábor", "Oheň, přiložit, převařit vodu, uvařit jidlo", false);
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

        // Výběr čtyř předmětů
        while (inventar.getPocetPredmetu() < 4) {

            // při každém pokusu se znovu vypíše nabídka, co už máš a kolik
            System.out.println("\n------------------------------");
            System.out.println("Vybráno: " + inventar.getPocetPredmetu() + "/4");
            System.out.println("------------------------------");

            for (int i = 0; i < nabidka.length; i++) {
                if (inventar.obsahujePredmet(nabidka[i])) {
                    System.out.println(Barvy.zelena + "[x] " + (i + 1) + ". " + nabidka[i] + " (vybráno)" + Barvy.reset);
                } else {
                    System.out.println(Barvy.thicc + "[ ] " + (i + 1) + ". " + nabidka[i] + Barvy.reset);
                }
            }

            System.out.print(Barvy.zelena + "\nZadej čísla předmětů: " + Barvy.reset);

            String[] vybery = ctecka.nextLine().trim().split("\\s+");

            boolean platnyVyber = true;

            // 1. krok: nejdřív zkontrolujeme celý vstup, nic se zatím nepřidává
            ArrayList<Inventar.TypPredmetu> noveVybery = new ArrayList<>();

            for (String cislo : vybery) {

                int vyber;

                try {
                    vyber = Integer.parseInt(cislo);
                } catch (NumberFormatException e) {
                    System.out.println("Neplatný vstup: " + cislo);
                    platnyVyber = false;
                    break;
                }

                if (vyber < 1 || vyber > nabidka.length) {
                    System.out.println("Neplatná volba: " + cislo);
                    platnyVyber = false;
                    break;
                }

                Inventar.TypPredmetu vybranyPredmet = nabidka[vyber - 1];

                // předmět už je v inventáři, nebo je v tomhle vstupu dvakrát
                if (inventar.obsahujePredmet(vybranyPredmet) || noveVybery.contains(vybranyPredmet)) {
                    System.out.println("Tento předmět už máš vybraný: " + vybranyPredmet);
                    platnyVyber = false;
                    break;
                }

                noveVybery.add(vybranyPredmet);
            }

            if (platnyVyber && inventar.getPocetPredmetu() + noveVybery.size() > 4) {
                System.out.println("Můžeš vybrat maximálně 4 předměty.");
                platnyVyber = false;
            }

            // 2. krok: předměty přidáme jen když byl celý vstup v pořádku
            if (platnyVyber) {
                for (Inventar.TypPredmetu predmet : noveVybery) {
                    inventar.pridejPredmet(predmet);
                    System.out.println("Vybral sis: " + predmet);
                }
            } else {
                System.out.println(Barvy.cervena + "Nic se nepřidalo, zkus to znovu." + Barvy.reset);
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

        // akce s předměty (oheň, dřevo, voda, lov, jídlo)
        Ohen ohen = new Ohen(cas, klima);
        Svet svet = new Svet(cas, statistiky, klima, mapa, inventar, ohen, new Random());
        MenuAkci menuAkci = new MenuAkci(svet, tabor, les, jezero);
        statistiky.setSvet(svet);
        akce.setOhen(ohen);
        ulozeni.setOhen(ohen);

        String prikaz = "";

        while (!prikaz.equals("konec")) {

            if (cas.jeVyhra()) {

                System.out.println("\n================================");
                System.out.println("          VYHRÁL JSI!");
                System.out.println("================================");
                System.out.println("Přežil jsi 10 dní v divočině.");
                System.out.println("\n1. Ukončit hru");
                System.out.println("2. Pokračovat ve volném režimu");

                System.out.print("\nVyber možnost: ");

                String volba = ctecka.nextLine().trim();

                if (volba.equals("1")) {
                    prikaz = "konec";
                    continue;
                } else if (volba.equals("2")) {
                    cas.pokracujPoVyhre();

                    System.out.println(
                            Barvy.zelena
                                    + "\nPokračuješ ve volném režimu."
                                    + Barvy.reset
                    );

                } else {
                    System.out.println("Neplatná volba.");
                    continue;
                }
            }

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

                    if (!posunCas(cas, mapa, statistiky, klima)) {
                        prikaz = "konec";
                    }
                }

                case "inventar" -> inventar.vypisInventar();

                case "akce" -> menuAkci.vypis();

                case "jdi les" -> {
                    if (mapa.jdiNaLokaci(les, inventar)) {
                        if (!posunCas(cas, mapa, statistiky, klima)) {
                            prikaz = "konec";
                        }
                    }
                }

                case "jdi jezero" -> {
                    if (mapa.jdiNaLokaci(jezero, inventar)) {
                        if (!posunCas(cas, mapa, statistiky, klima)) {
                            prikaz = "konec";
                        }
                    }
                }

                case "jdi tabor" -> {
                    if (mapa.jdiNaLokaci(tabor, inventar)) {
                        if (!posunCas(cas, mapa, statistiky, klima)) {
                            prikaz = "konec";
                        }
                    }
                }

                case "jdi jeskyne" -> {
                    if (mapa.jdiNaLokaci(jeskyne, inventar)) {
                        if (!posunCas(cas, mapa, statistiky, klima)) {
                            prikaz = "konec";
                        }
                    }
                }

                case "jdi zajic" -> {
                    if (mapa.jdiNaLokaci(zajic, inventar)) {
                        if (!posunCas(cas, mapa, statistiky, klima)) {
                            prikaz = "konec";
                        }
                    }
                }

                case "uloz" -> ulozeni.ulozHru(ctecka);

                case "nacti" -> ulozeni.nactiHru();

                case "pouzij" -> {
                    if (!akce.pouzijPredmet(ctecka)) {
                        prikaz = "konec";
                    }
                }

                case "odhod" -> akce.odhodPredmet(ctecka);

                case "odpocinek" -> {
                    if (!akce.odpocivej()) {
                        prikaz = "konec";
                    }
                }

                case "spi" -> {
                    if (!akce.spi(ctecka)) {
                        prikaz = "konec";
                    }
                }

                case "konec" -> System.out.println("Končím hru...");

                default -> {
                    // číslo = akce v lokaci
                    if (prikaz.matches("\\d+")) {
                        if (!menuAkci.proved(Integer.parseInt(prikaz), ctecka)) {
                            prikaz = "konec";
                        }
                    } else {
                        System.out.println("Neznámý příkaz. Zadej 'napoveda'.");
                    }
                }
            }

        }

        ctecka.close();
    }

    private static boolean posunCas(
            Cas cas,
            Mapa mapa,
            Statistiky statistiky,
            Klima klima) {

        boolean prezil = cas.pridejHodiny(
                1,
                mapa.getPozice(),
                statistiky,
                klima
        );

        if (!prezil) {
            System.out.println(
                    Barvy.cervena + Barvy.thicc
                            + "\nZEMŘEL JSI."
                            + Barvy.reset
            );
        } else {
            cas.vypisCas();
        }

        return prezil;
    }

}

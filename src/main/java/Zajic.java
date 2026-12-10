
import java.util.Scanner;

public class Zajic implements Interakce {

    private final Svet svet;

    private int denOtazky = -1;
    private int denPsychiky = -1;

    public Zajic(Svet svet) {
        this.svet = svet;
    }

    @Override
    public String getNazev() {
        return "Promluvit se zajícem";
    }

    @Override
    public boolean proved(Scanner ctecka) {

        int den = svet.cas.getDen();

        System.out.println("\n== ZAJÍC ==");
        System.out.println("1. Odpovědět na otázku za lano");
        System.out.println("2. Promluvit si (+5 psychiky)");
        System.out.println("0. Odejít");

        System.out.print("Volba: ");

        int volba;

        try {
            volba = Integer.parseInt(ctecka.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Neplatná volba.");
            return true;
        }

        if (volba == 0) {
            return true;
        }

        if (volba != 1 && volba != 2) {
            System.out.println("Neplatná volba.");
            return true;
        }

        if (volba == 1) {

            if (denOtazky == den) {
                System.out.println("Dnes už jsi na otázku odpovídal.");
                return true;
            }

            if (svet.inventar.obsahujePredmet(Inventar.TypPredmetu.LANO)) {
                System.out.println("Lano už máš.");
                return true;
            }

            if (svet.inventar.getPocetPredmetu() >= 16) {
                System.out.println("Nemáš místo v inventáři.");
                return true;
            }

        }

        if (volba == 2 && denPsychiky == den) {
            System.out.println("Dnes už sis se zajícem povídal.");
            return true;
        }

        if (svet.statistiky.get(Statistiky.Ukazatel.ENERGIE) < 1) {
            System.out.println("Nemáš dostatek energie.");
            return true;
        }

        boolean uspesnaAkce;

        if (volba == 1) {
            uspesnaAkce = polozOtazku(ctecka);

            if (!uspesnaAkce) {
                return true;
            }

            denOtazky = den;

        } else {
            denPsychiky = den;
        }

        svet.statistiky.zmen(Statistiky.Ukazatel.ENERGIE, -1);

        if (!svet.cas.pridejHodiny(
                1,
                svet.mapa.getPozice(),
                svet.statistiky,
                svet.klima)) {

            System.out.println("ZEMŘEL JSI.");
            return false;
        }

        if (volba == 2) {
            svet.statistiky.zmen(Statistiky.Ukazatel.PSYCHIKA, 5);
            System.out.println("Rozhovor ti zlepšil náladu. PSYCHIKA +5.");
        }

        svet.cas.vypisCas();

        return true;
    }

    private boolean polozOtazku(Scanner ctecka) {

        int otazka = svet.random.nextInt(3);

        System.out.println("\nZajíc se tě ptá:");

        switch (otazka) {

            case 0:
                System.out.println("Odkud se dostaneš do jeskyně?");
                System.out.println("1. Z jezera");
                System.out.println("2. Z lesa s lanem");
                System.out.println("3. Z tábora");
                break;

            case 1:
                System.out.println("Kolikrát můžeš denně navštívit lokaci?");
                System.out.println("1. Dvakrát");
                System.out.println("2. Třikrát");
                System.out.println("3. Bez omezení");
                break;

            case 2:
                System.out.println("Jak získáš pitnou vodu?");
                System.out.println("1. Přímo ze sněhu");
                System.out.println("2. Zpracováním v táboře");
                System.out.println("3. Pouze v jeskyni");
                break;
        }

        System.out.print("Odpověď: ");

        int odpoved;

        try {
            odpoved = Integer.parseInt(ctecka.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Neplatná odpověď.");
            return false;
        }

        if (odpoved < 1 || odpoved > 3) {
            System.out.println("Neplatná odpověď.");
            return false;
        }

        int spravna = switch (otazka) {
            case 0 -> 2;
            case 1 -> 1;
            case 2 -> 2;
            default -> 0;
        };

        if (odpoved == spravna) {
            System.out.println("Správně! Získáváš lano.");
            svet.inventar.pridejPredmet(Inventar.TypPredmetu.LANO);
        } else {
            System.out.println("Špatně! PSYCHIKA -10.");
            svet.statistiky.zmen(Statistiky.Ukazatel.PSYCHIKA, -10);
        }

        return true;
    }
}

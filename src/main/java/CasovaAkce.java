import java.util.Scanner;

// základ všech akcí: trvají pár hodin a stojí energii
public abstract class CasovaAkce implements Interakce {

    protected final Svet svet;
    private final String nazev;
    protected int hodiny;
    protected int energie;

    protected CasovaAkce(Svet svet, String nazev, int hodiny, int energie) {
        this.svet = svet;
        this.nazev = nazev;
        this.hodiny = hodiny;
        this.energie = energie;
    }

    @Override
    public String getNazev() {
        urciCenu();
        return nazev + " (" + hodiny + " h, E-" + energie + ")";
    }

    @Override
    public boolean proved(Scanner ctecka) {
        urciCenu();

        // když něco chybí, nic se nestane
        if (!priprav(ctecka)) {
            return true;
        }
        if (svet.statistiky.get(Statistiky.Ukazatel.ENERGIE) < energie) {
            System.out.println(Barvy.cervena + "Málo energie, potřebuješ " + energie + ". Odpočiň si." + Barvy.reset);
            return true;
        }

        svet.statistiky.zmen(Statistiky.Ukazatel.ENERGIE, -energie);
        zahaj();
        if (!svet.cas.pridejHodiny(hodiny, svet.mapa.getPozice(), svet.statistiky, svet.klima)) {
            System.out.println(Barvy.cervena + Barvy.thicc + "\nZEMŘEL JSI." + Barvy.reset);
            return false;
        }
        dokonci();
        svet.cas.vypisCas();
        return true;
    }

    // jen když cena záleží na předmětech
    protected void urciCenu() {
    }

    // kontrola a dotaz na počet, false = akce se nedělá
    protected abstract boolean priprav(Scanner ctecka);

    // co se vezme hned na začátku
    protected void zahaj() {
    }

    // co dostanu na konci
    protected abstract void dokonci();

    // zeptá se na počet 1 až max, špatně = 0
    protected int zeptejSe(Scanner ctecka, String otazka, int max) {
        if (max < 1) {
            System.out.println("Na tohle nemáš předměty.");
            return 0;
        }
        System.out.print(otazka + " (1-" + max + "): ");
        try {
            int kolik = Integer.parseInt(ctecka.nextLine().trim());
            if (kolik >= 1 && kolik <= max) {
                return kolik;
            }
        } catch (NumberFormatException e) {
            // není to číslo, stejné jako špatné číslo
        }
        System.out.println("Neplatná volba.");
        return 0;
    }
}

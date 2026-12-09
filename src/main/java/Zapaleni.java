import java.util.Scanner;

// tábor: zapálím oheň za 1 dřevo, křesadlo nebo zapalovač je rychlejší než tření
public class Zapaleni extends CasovaAkce {

    private boolean zapalovacem;
    private boolean selhal;

    public Zapaleni(Svet svet) {
        super(svet, "Zapálit oheň", 2, 4);
    }

    @Override
    protected void urciCenu() {
        zapalovacem = false;
        if (svet.inventar.obsahujePredmet(Inventar.TypPredmetu.KRESADLO)) {
            hodiny = 1;
            energie = 2;
        } else if (svet.inventar.obsahujePredmet(Inventar.TypPredmetu.ZAPALOVAC) && svet.ohen.getZapalovac() > 0) {
            zapalovacem = true;
            hodiny = 1;
            energie = 1;
        } else {
            hodiny = 2;
            energie = 4;
        }
    }

    @Override
    protected boolean priprav(Scanner ctecka) {
        if (svet.ohen.hori()) {
            System.out.println("Oheň už hoří, můžeš přiložit.");
            return false;
        }
        if (svet.pocet(Inventar.TypPredmetu.DREVO) < 1) {
            System.out.println(Barvy.cervena + "Chybí dřevo." + Barvy.reset);
            return false;
        }
        return true;
    }

    @Override
    protected void zahaj() {
        svet.odeber(Inventar.TypPredmetu.DREVO, 1);
        // zapalovač má 8 použití a v 5 % selže
        selhal = false;
        if (zapalovacem) {
            svet.ohen.uberZapalovac();
            selhal = svet.random.nextInt(100) < 5;
        }
    }

    @Override
    protected void dokonci() {
        if (selhal) {
            svet.statistiky.zmen(Statistiky.Ukazatel.PSYCHIKA, -2);
            System.out.println(Barvy.cervena + "Zapalovač selhal. PSYCHIKA -2" + Barvy.reset);
        } else {
            svet.ohen.pridej(4);
            System.out.println(Barvy.zelena + "Oheň hoří." + Barvy.reset);
        }
    }
}

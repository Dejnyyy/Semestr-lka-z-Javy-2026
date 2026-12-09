import java.util.Scanner;

// tábor: přiložím 1 až 6 dřev do hořícího ohně
public class Prilozeni extends CasovaAkce {

    private int kolik;

    public Prilozeni(Svet svet) {
        super(svet, "Přiložit dřevo", 1, 1);
    }

    @Override
    protected boolean priprav(Scanner ctecka) {
        if (!svet.ohen.hori()) {
            System.out.println("Oheň nehoří, nejdřív ho zapal.");
            return false;
        }
        // víc než 24 paliva se do ohniště nevejde
        int vejdeSe = (24 - svet.ohen.getPalivo()) / 4;
        int max = Math.min(6, Math.min(vejdeSe, svet.pocet(Inventar.TypPredmetu.DREVO)));
        kolik = zeptejSe(ctecka, "Kolik dřev přiložíš?", max);
        return kolik > 0;
    }

    @Override
    protected void zahaj() {
        svet.odeber(Inventar.TypPredmetu.DREVO, kolik);
    }

    @Override
    protected void dokonci() {
        svet.ohen.pridej(4 * kolik);
        System.out.println(Barvy.zelena + "Přiložil jsi " + kolik + " dřeva." + Barvy.reset);
    }
}

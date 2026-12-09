import java.util.Scanner;

// tábor u ohně: převařím vodu (max 4, s kovovou nádobou 1 h místo 2) nebo připravím jídlo (max 3)
public class PripravaNaOhni extends CasovaAkce {

    private final Inventar.TypPredmetu z;
    private final Inventar.TypPredmetu na;
    private final int max;
    private int kolik;

    public PripravaNaOhni(Svet svet, String nazev, Inventar.TypPredmetu z, Inventar.TypPredmetu na, int max) {
        super(svet, nazev, 1, 1);
        this.z = z;
        this.na = na;
        this.max = max;
    }

    @Override
    protected void urciCenu() {
        boolean voda = z == Inventar.TypPredmetu.NEZPRACOVANA_VODA;
        hodiny = voda && !svet.inventar.obsahujePredmet(Inventar.TypPredmetu.KOVOVA_NADOBA) ? 2 : 1;
    }

    @Override
    protected boolean priprav(Scanner ctecka) {
        if (!svet.ohen.hori()) {
            System.out.println("Oheň nehoří, nejdřív ho zapal.");
            return false;
        }
        kolik = zeptejSe(ctecka, "Kolik kusů?", Math.min(max, svet.pocet(z)));
        return kolik > 0;
    }

    @Override
    protected void zahaj() {
        svet.odeber(z, kolik);
    }

    @Override
    protected void dokonci() {
        svet.pridej(na, kolik);
        System.out.println(Barvy.zelena + "Hotovo, máš " + kolik + "× " + na + "." + Barvy.reset);
    }
}

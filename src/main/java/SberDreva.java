import java.util.Scanner;

// les: sbírám dřevo, se sekerou 6 kusů místo 4
public class SberDreva extends CasovaAkce {

    private int kolik;

    public SberDreva(Svet svet) {
        super(svet, "Sbírat dřevo", 2, 3);
    }

    @Override
    protected boolean priprav(Scanner ctecka) {
        int max = svet.inventar.obsahujePredmet(Inventar.TypPredmetu.SEKERA) ? 6 : 4;
        kolik = zeptejSe(ctecka, "Kolik kusů dřeva?", max);
        return kolik > 0 && svet.maMisto(kolik);
    }

    @Override
    protected void dokonci() {
        svet.pridej(Inventar.TypPredmetu.DREVO, kolik);
        System.out.println(Barvy.zelena + "Nasbíral jsi " + kolik + " kusů dřeva." + Barvy.reset);
    }
}

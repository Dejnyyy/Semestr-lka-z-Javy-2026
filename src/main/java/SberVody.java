import java.util.Scanner;

// jezero: naberu sníh a led, pít se dá až po převaření v táboře
public class SberVody extends CasovaAkce {

    private int kolik;

    public SberVody(Svet svet) {
        super(svet, "Nabrat sníh a led", 1, 2);
    }

    @Override
    protected boolean priprav(Scanner ctecka) {
        kolik = zeptejSe(ctecka, "Kolik dávek?", 6);
        return kolik > 0 && svet.maMisto(kolik);
    }

    @Override
    protected void dokonci() {
        svet.pridej(Inventar.TypPredmetu.NEZPRACOVANA_VODA, kolik);
        System.out.println(Barvy.zelena + "Nabral jsi " + kolik + " dávek. Převař je v táboře." + Barvy.reset);
    }
}

import java.util.Scanner;

// lov v lese (s nožem 90 %) nebo rybolov (s výbavou 95 %), jinak 75 %, úlovek = 3 syrové porce
public class Lov extends CasovaAkce {

    private final boolean ryby;

    public Lov(Svet svet, boolean ryby) {
        super(svet, ryby ? "Rybařit" : "Lovit", 2, ryby ? 3 : 4);
        this.ryby = ryby;
    }

    @Override
    protected boolean priprav(Scanner ctecka) {
        return svet.maMisto(3);
    }

    @Override
    protected void dokonci() {
        int sance = 75;
        if (ryby && svet.inventar.obsahujePredmet(Inventar.TypPredmetu.RYBARSKA_VYBAVA)) {
            sance = 95;
        }
        if (!ryby && svet.inventar.obsahujePredmet(Inventar.TypPredmetu.NUZ)) {
            sance = 90;
        }

        if (svet.random.nextInt(100) < sance) {
            svet.pridej(Inventar.TypPredmetu.SYROVA_POTRAVA, 3);
            System.out.println(Barvy.zelena + "Úlovek! Máš 3 syrové porce." + Barvy.reset);
        } else {
            svet.statistiky.zmen(Statistiky.Ukazatel.PSYCHIKA, -2);
            System.out.println(Barvy.zluta + "Nic jsi nechytil. PSYCHIKA -2" + Barvy.reset);
        }
    }
}

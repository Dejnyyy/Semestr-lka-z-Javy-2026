import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;

// sklad v táboře, vejde se 60 kusů, přesuny nestojí čas
public class Sklad {

    private static final int KAPACITA = 60;

    private final Svet svet;
    private final ArrayList<Inventar.TypPredmetu> predmety = new ArrayList<>();

    public Sklad(Svet svet) {
        this.svet = svet;
        // na začátku 2 jídla a 2 vody
        predmety.addAll(List.of(Inventar.TypPredmetu.NOUZOVE_POTRAVINY, Inventar.TypPredmetu.NOUZOVE_POTRAVINY,
                Inventar.TypPredmetu.PITNA_VODA, Inventar.TypPredmetu.PITNA_VODA));
    }

    public ArrayList<Inventar.TypPredmetu> getPredmety() {
        return predmety;
    }

    // z inventáře do skladu
    public boolean uloz(Inventar.TypPredmetu predmet, int kolik) {
        if (kolik < 1 || svet.pocet(predmet) < kolik || predmety.size() + kolik > KAPACITA) {
            System.out.println(Barvy.cervena + "Tolik nemáš, nebo je sklad plný (" + predmety.size() + "/60)." + Barvy.reset);
            return false;
        }
        svet.odeber(predmet, kolik);
        predmety.addAll(Collections.nCopies(kolik, predmet));
        System.out.println(Barvy.zelena + "Uložil jsi " + kolik + "× " + predmet + "." + Barvy.reset);
        return true;
    }

    // ze skladu do inventáře
    public boolean vyber(Inventar.TypPredmetu predmet, int kolik) {
        if (kolik < 1 || Collections.frequency(predmety, predmet) < kolik) {
            System.out.println(Barvy.cervena + "Tolik ve skladu není." + Barvy.reset);
            return false;
        }
        // maMisto samo vypíše, kolik slotů chybí
        if (!svet.maMisto(kolik)) {
            return false;
        }
        for (int i = 0; i < kolik; i++) {
            predmety.remove(predmet);
        }
        svet.pridej(predmet, kolik);
        System.out.println(Barvy.zelena + "Vybral jsi " + kolik + "× " + predmet + "." + Barvy.reset);
        return true;
    }

    // příkaz sklad: jen v táboře, vyberu uložit/vybrat, předmět a počet
    public void otevri(Scanner ctecka) {
        if (!svet.mapa.getPozice().getNazev().equals("A Základní tábor")) {
            System.out.println(Barvy.cervena + "Sklad je jen v táboře." + Barvy.reset);
            return;
        }
        System.out.print("Sklad " + predmety.size() + "/60. 1 uložit, 2 vybrat, 0 zpět: ");
        int volba = nactiCislo(ctecka);
        if (volba != 1 && volba != 2) {
            return;
        }

        // uložit = beru z inventáře, vybrat = beru ze skladu
        ArrayList<Inventar.TypPredmetu> odkud = volba == 1 ? svet.inventar.getPredmety() : predmety;
        // každý druh jen jednou
        ArrayList<Inventar.TypPredmetu> druhy = new ArrayList<>(new LinkedHashSet<>(odkud));
        if (druhy.isEmpty()) {
            System.out.println("Nic tu není.");
            return;
        }
        for (int i = 0; i < druhy.size(); i++) {
            System.out.println((i + 1) + ". " + druhy.get(i) + " ×" + Collections.frequency(odkud, druhy.get(i)));
        }
        System.out.print("Číslo předmětu (0 = zpět): ");
        int cislo = nactiCislo(ctecka);
        if (cislo < 1 || cislo > druhy.size()) {
            return;
        }
        System.out.print("Kolik kusů? ");
        int kolik = nactiCislo(ctecka);

        if (volba == 1) {
            uloz(druhy.get(cislo - 1), kolik);
        } else {
            vyber(druhy.get(cislo - 1), kolik);
        }
    }

    // přečte číslo, když to není číslo, vrátí 0
    private int nactiCislo(Scanner ctecka) {
        try {
            return Integer.parseInt(ctecka.nextLine().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
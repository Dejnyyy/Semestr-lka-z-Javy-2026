
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

// akce s předměty v každé lokaci, hráč je vybírá číslem
public class MenuAkci {

    private final Svet svet;
    private final Lokace tabor;
    private final HashMap<Lokace, List<Interakce>> akce = new HashMap<>();

    public MenuAkci(Svet svet, Lokace tabor, Lokace les, Lokace jezero, Lokace jeskyne, Lokace zajic) {
        this.svet = svet;
        this.tabor = tabor;

        akce.put(tabor, List.of(
                new Zapaleni(svet),
                new Prilozeni(svet),
                new PripravaNaOhni(svet, "Převařit vodu",
                        Inventar.TypPredmetu.NEZPRACOVANA_VODA,
                        Inventar.TypPredmetu.PITNA_VODA, 4),
                new PripravaNaOhni(svet, "Připravit jídlo",
                        Inventar.TypPredmetu.SYROVA_POTRAVA,
                        Inventar.TypPredmetu.PRIPRAVENA_POTRAVA, 3)
        ));

        akce.put(les, List.of(
                new SberDreva(svet),
                new Lov(svet, false)
        ));

        akce.put(jezero, List.of(
                new SberVody(svet),
                new Lov(svet, true)
        ));

        akce.put(jeskyne, List.of(
                new ProhledaniJeskyne(svet)
        ));

        akce.put(zajic, List.of(
                new Zajic(svet)
        ));
    }

    public void vypis() {
        Lokace pozice = svet.mapa.getPozice();

        if (pozice == tabor) {
            svet.ohen.vypis();
        }

        List<Interakce> seznam = akce.get(pozice);

        if (seznam == null) {
            System.out.println("Tady nejsou žádné akce.");
            return;
        }

        for (int i = 0; i < seznam.size(); i++) {
            System.out.println((i + 1) + " " + seznam.get(i).getNazev());
        }
    }

    // false = hráč umřel
    public boolean proved(int cislo, Scanner ctecka) {
        List<Interakce> seznam = akce.get(svet.mapa.getPozice());

        if (seznam == null || cislo < 1 || cislo > seznam.size()) {
            System.out.println("Neplatná volba. Zadej akce.");
            return true;
        }

        return seznam.get(cislo - 1).proved(ctecka);
    }
}

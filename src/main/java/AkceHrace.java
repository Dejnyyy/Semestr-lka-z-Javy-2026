public class AkceHrace {

    private final Mapa mapa;
    private final Lokace tabor;
    private final Cas cas;
    private final Statistiky statistiky;
    private final Klima klima;
    private final Inventar inventar;

    public AkceHrace(Mapa mapa, Lokace tabor, Cas cas, Statistiky statistiky, Klima klima, Inventar inventar) {
        this.mapa = mapa;
        this.tabor = tabor;
        this.cas = cas;
        this.statistiky = statistiky;
        this.klima = klima;
        this.inventar = inventar;
    }

    // Snědení, vypití nebo léčení, trvá 1 hodinu. Vrací true, když se předmět použil
    public boolean pouzij(Inventar.TypPredmetu predmet) {
        Statistiky.Ukazatel ukazatel;
        int kolik;

        switch (predmet) {
            case NOUZOVE_POTRAVINY, PRIPRAVENA_POTRAVA -> { ukazatel = Statistiky.Ukazatel.SYTOST; kolik = 25; }
            case SYROVA_POTRAVA -> { ukazatel = Statistiky.Ukazatel.SYTOST; kolik = 15; }
            case PITNA_VODA -> { ukazatel = Statistiky.Ukazatel.VODA; kolik = 30; }
            case LEKARNICKA -> { ukazatel = Statistiky.Ukazatel.ZDRAVI; kolik = 30; }
            case OBVAZ -> { ukazatel = Statistiky.Ukazatel.ZDRAVI; kolik = 15; }
            case TALISMAN -> { ukazatel = Statistiky.Ukazatel.PSYCHIKA; kolik = 20; }
            default -> {
                // nástroje fungují samy, sníh se musí převařit, dřevo je na oheň
                System.out.println(Barvy.zluta + predmet + " se takhle použít nedá." + Barvy.reset);
                return false;
            }
        }

        if (!inventar.odeberPredmet(predmet)) {
            System.out.println(Barvy.cervena + "Tento předmět nemáš." + Barvy.reset);
            return false;
        }

        // předmět zmizí hned, účinek je až po hodině
        cas.pridejHodiny(1, mapa.getPozice(), statistiky, klima);
        statistiky.zmen(ukazatel, kolik);
        System.out.println(Barvy.zelena + "Použil jsi " + predmet + ": " + ukazatel + " +" + kolik + Barvy.reset);
        return true;
    }

    // Odhození jednoho kusu, nestojí čas. Lano se odhodit nedá
    public boolean odhod(Inventar.TypPredmetu predmet) {
        if (predmet == Inventar.TypPredmetu.LANO || !inventar.odeberPredmet(predmet)) {
            System.out.println(Barvy.cervena + "Tohle odhodit nejde." + Barvy.reset);
            return false;
        }
        System.out.println("Odhodil jsi " + predmet + ".");
        return true;
    }

    // Odpočinek 1 hodinu, v táboře se navíc zlepší psychika
    public void odpocivej() {
        cas.pridejHodiny(1, mapa.getPozice(), statistiky, klima);
        statistiky.zmen(Statistiky.Ukazatel.ENERGIE, 5);

        if (mapa.getPozice() == tabor) {
            statistiky.zmen(Statistiky.Ukazatel.PSYCHIKA, 3);
        }
        System.out.println(Barvy.zelena + "Odpočinul sis." + Barvy.reset);
    }

    // Spánek jen v táboře, 1 až 8 hodin, počítá se po hodinách
    public boolean spi(int hodiny) {
        if (mapa.getPozice() != tabor || hodiny < 1 || hodiny > 8) {
            System.out.println(Barvy.cervena + "Spát můžeš jen v táboře a 1 až 8 hodin." + Barvy.reset);
            return false;
        }

        boolean spacak = inventar.obsahujePredmet(Inventar.TypPredmetu.SPACI_PYTEL);

        for (int i = 0; i < hodiny; i++) {
            cas.pridejHodiny(1, tabor, statistiky, klima);

            // dobrý spánek jen se spacákem, v teple a s dobrou psychikou (oheň ve hře zatím není)
            if (spacak && statistiky.get(Statistiky.Ukazatel.TEPLOTA) >= 40
                    && statistiky.get(Statistiky.Ukazatel.PSYCHIKA) >= 30) {
                statistiky.zmen(Statistiky.Ukazatel.ENERGIE, 10);
                statistiky.zmen(Statistiky.Ukazatel.PSYCHIKA, 2);
            } else {
                statistiky.zmen(Statistiky.Ukazatel.ENERGIE, spacak ? 6 : 4);
                statistiky.zmen(Statistiky.Ukazatel.PSYCHIKA, -1);
            }
        }

        System.out.println(Barvy.zelena + "Spal jsi " + hodiny + " h." + Barvy.reset);
        return true;
    }
}

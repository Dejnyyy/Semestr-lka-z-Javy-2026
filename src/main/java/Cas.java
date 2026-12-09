// Upravena verze cau, skutečná kontrola zdali hráč vyhrál
public class Cas {

    private int den;
    private int hodina;
    private boolean vyhra;

    public Cas() {
        den = 1;
        hodina = 0;
        vyhra = false;
    }

    public boolean pridejHodiny(int pocet, Lokace pozice, Statistiky statistiky, Klima aktualniklima) {

        if (vyhra) {
            return true;
        }

        for (int i = 0; i < pocet; i++) {

            boolean prezil = statistiky.posunHodinu(1, pozice, aktualniklima);

            hodina++;

            if (hodina >= 24) {
                hodina = 0;
                den++;
            }

            if (!prezil) {
                return false;
            }

            if (hodina == 0) {
                aktualniklima.randPocasiDne(den);

                System.out.println(
                        Barvy.zluta + "\nPůlnoc. Začal " + den
                                + ". den. Dnes bude "
                                + aktualniklima.getPocasi()
                                + Barvy.reset
                );

                if (den == 11) {
                    vyhra = true;

                    System.out.println(
                            Barvy.jasna_zelena
                                    + Barvy.thicc
                                    + "\nPŘEŽIL JSI 10 DNÍ – VÍTĚZSTVÍ!"
                                    + Barvy.reset
                    );

                    return true;
                }
            }
        }

        return true;
    }

    public void nastav(int den, int hodina) {
        this.den = den;
        this.hodina = hodina;
    }

    public int getDen() {
        return den;
    }

    public int getHodina() {
        return hodina;
    }

    public boolean jeVyhra() {
        return vyhra;
    }

    public void pokracujPoVyhre() {
        vyhra = false;
    }

    public void vypisCas() {
        if (hodina < 10) {
            System.out.println(Barvy.jasna_azurova + "Den " + den + ", 0" + hodina + ":00" + Barvy.reset);
        } else {
            System.out.println(Barvy.jasna_azurova + "Den " + den + ", " + hodina + ":00" + Barvy.reset);
        }
    }
}

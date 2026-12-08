public class Cas {

    private int den;
    private int hodina;

    // začátek 1. den v 00:00
    public Cas() {
        den = 1;
        hodina = 0;
    }

    // Posune čas o zadaný počet hodin
    public void pridejHodiny(int pocet, Lokace pozice, Statistiky statistiky, Klima aktualniklima) {
        hodina = hodina + pocet;
        statistiky.posunHodinu(pocet, pozice, aktualniklima);
        // Když hodiny přetečou přes půlnoc, začne nový den
        if (hodina >= 24) {
            hodina = hodina - 24;
            den = den + 1;
            aktualniklima.randPocasiDne(den);
            System.out.println(Barvy.zluta + "\nPůlnoc. Začal " + den + ". den. Dnes bude " + aktualniklima.getPocasi() + Barvy.reset);

            if (den == 11) {
                System.out.println(Barvy.jasna_zelena + "PŘEŽIL JSI 10 DNÍ – VÍTĚZSTVÍ" + Barvy.reset);
            }
        }
    }

    // Nastaví čas při načtení uložené hry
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

    // Vypíše aktuální čas, např. "Den 1, 05:00"
    public void vypisCas() {
        if (hodina < 10) {
            System.out.println(Barvy.jasna_azurova + "Den " + den + ", 0" + hodina + ":00" + Barvy.reset);
        } else {
            System.out.println(Barvy.jasna_azurova + "Den " + den + ", " + hodina + ":00" + Barvy.reset);
        }
    }
}

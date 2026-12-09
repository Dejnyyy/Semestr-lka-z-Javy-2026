// oheň v táboře, 1 dřevo = 4 palivo, max 24
public class Ohen {

    private final Cas cas;
    private final Klima klima;
    private int palivo = 0;
    private int zapalovac = 8;
    private int posledniHodina = 0;

    public Ohen(Cas cas, Klima klima) {
        this.cas = cas;
        this.klima = klima;
    }

    // kolik hodin uběhlo od začátku hry
    private int ted() {
        return (cas.getDen() - 1) * 24 + cas.getHodina();
    }

    // hoří i když tu nejsem, takže spálím, co shořelo od minula (za bouře 2 za hodinu)
    private void spal() {
        int ted = ted();
        int spotreba = klima.getPocasi() == Klima.pocasi.BOUŘE ? 2 : 1;
        if (ted > posledniHodina) {
            palivo = Math.max(0, palivo - (ted - posledniHodina) * spotreba);
        }
        posledniHodina = ted;
    }

    public boolean hori() {
        return getPalivo() > 0;
    }

    public int getPalivo() {
        spal();
        return palivo;
    }

    public void pridej(int kolik) {
        spal();
        palivo = Math.min(24, palivo + kolik);
    }

    public int getZapalovac() {
        return zapalovac;
    }

    public void uberZapalovac() {
        zapalovac--;
    }

    // po načtení hry, hoří se od načteného času
    public void nastav(int palivo, int zapalovac) {
        this.palivo = palivo;
        this.zapalovac = zapalovac;
        posledniHodina = ted();
    }

    public void vypis() {
        if (hori()) {
            System.out.println(Barvy.jasna_zluta + "Oheň hoří, palivo " + palivo + "/24" + Barvy.reset);
        } else {
            System.out.println("Oheň nehoří.");
        }
    }
}

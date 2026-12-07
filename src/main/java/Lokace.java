public class Lokace {

    private final String nazev;
    private final  String popis;
    private final boolean potrebujeLano;

    public Lokace(String nazev, String popis, boolean potrebujeLano) {
        this.nazev = nazev;
        this.popis = popis;
        this.potrebujeLano = potrebujeLano;
    }

    public String getNazev() {
        return nazev;
    }

    public String getPopis() {
        return popis;
    }

    public boolean isPotrebujeLano() {
        return potrebujeLano;
    }

// lokace vyžaduje lano
    public String vypis() {
        String text = "== " + nazev.toUpperCase() + " ==\n" + popis;
        if (potrebujeLano) {
         text += "\nTato lokace vyžaduje lano pro slanění";
        }
        return text;
    }
}

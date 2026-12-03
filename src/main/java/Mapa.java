import java.util.HashSet;
public class Mapa {
    private HashSet<Lokace> mapa;
    private Lokace pozice;

    public Mapa() {
        this.mapa = new HashSet<>();
    }
    public void pridejLokaci(Lokace novaLokace) {
        mapa.add(novaLokace);
        if (pozice == null) {
            pozice = mapa.iterator().next();
        }
    }

    public HashSet<Lokace> getMapa() {
        return mapa;
    }

    public Lokace getPozice() {
        return pozice;
    }

    public void setPozice(Lokace pozice) {
        this.pozice = pozice;
    }

    public void setMapa(HashSet<Lokace> mapa) {
        this.mapa = mapa;
    }

    public void vypisMapu(){
        for (Lokace lokace : mapa) {
            System.out.println(lokace.vypis());
        }
    }
    public void vypisPozici(){
        System.out.println("Tvoje aktuální pozice: " + pozice.getNazev());
    }
}

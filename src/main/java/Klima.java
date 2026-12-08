
import java.util.Random;

public class Klima {
    public enum pocasi {
        JASNO,
        SNĚŽENÍ,
        MRÁZ,
        BOUŘE
    }

    private final Random random = new Random();
    public pocasi aktualniklima;

    public pocasi getPocasi(){return this.aktualniklima;}

    public void setPocasi(pocasi newpocasi){this.aktualniklima = newpocasi;}

    public pocasi randPocasiDne(int den){

        int nahodneCislo = random.nextInt(100);

        if (den >= 2 && den <= 5) {

            if (nahodneCislo < 50) {
                setPocasi(pocasi.JASNO);
            } else if (nahodneCislo < 85) {
                setPocasi(pocasi.SNĚŽENÍ);
            } else if (nahodneCislo < 95) {
                setPocasi(pocasi.MRÁZ);
            } else {
                setPocasi(pocasi.BOUŘE);
            }

        } else if (den >= 6 && den <= 15) {

            if (nahodneCislo < 35) {
                setPocasi(pocasi.JASNO);
            } else if (nahodneCislo < 70) {
                setPocasi(pocasi.SNĚŽENÍ);
            } else if (nahodneCislo < 90) {
                setPocasi(pocasi.MRÁZ);
            } else {
                setPocasi(pocasi.BOUŘE);
            }

        } else if (den >= 16) {

            if (nahodneCislo < 25) {
                setPocasi(pocasi.JASNO);
            } else if (nahodneCislo < 60) {
                setPocasi(pocasi.SNĚŽENÍ);
            } else if (nahodneCislo < 85) {
                setPocasi(pocasi.MRÁZ);
            } else {
                setPocasi(pocasi.BOUŘE);
            }

        } else {
            throw new IllegalArgumentException("Neplatný den: " + den);
        }

        return aktualniklima;
    }

    public void vypisKlima(){
        String barva;

        switch (aktualniklima) {
            case JASNO:
                barva = Barvy.jasna_zluta;
                break;

            case SNĚŽENÍ:
                barva = Barvy.bila;
                break;

            case MRÁZ:
                barva = Barvy.jasna_azurova;
                break;

            case BOUŘE:
                barva = Barvy.fialova;
                break;

            default:
                barva = Barvy.reset;
        }

        System.out.println(
                "Aktuální počasí: " + barva
                        + Barvy.thicc + aktualniklima
                        + Barvy.reset
        );
    }

}

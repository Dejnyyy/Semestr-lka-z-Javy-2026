import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CasTest {

    // pridejHodiny teď potřebuje i pozici, statistiky a počasí
    private Lokace tabor;
    private Statistiky statistiky;
    private Klima klima;

    @BeforeEach
    void pripravHru() {
        tabor = new Lokace("A Základní tábor", "Oheň, sklad, spánek", false);
        statistiky = new Statistiky();
        klima = new Klima();
        klima.setPocasi(Klima.pocasi.JASNO);
    }

    @Test
    void hraZacinaPrvniDenOPulnoci() {
        Cas cas = new Cas();
        assertEquals(1, cas.getDen());
        assertEquals(0, cas.getHodina());
    }

    @Test
    void poPulnociZacneNovyDen() {
        Cas cas = new Cas();
        cas.pridejHodiny(23, tabor, statistiky, klima);
        cas.pridejHodiny(2, tabor, statistiky, klima);
        assertEquals(2, cas.getDen());
        assertEquals(1, cas.getHodina());
    }

    @Test
    void poDesetiDnechJeJedenactyDen() {
        Cas cas = new Cas();
        for (int i = 0; i < 240; i++) {
            cas.pridejHodiny(1, tabor, statistiky, klima);
        }
        assertEquals(11, cas.getDen());
        assertEquals(0, cas.getHodina());
    }
}

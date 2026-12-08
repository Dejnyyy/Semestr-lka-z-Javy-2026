import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AkceHraceTest {

    private Mapa mapa;
    private Lokace tabor;
    private Lokace les;
    private Cas cas;
    private Statistiky statistiky;
    private Inventar inventar;
    private AkceHrace akce;

    @BeforeEach
    void pripravHru() {
        mapa = new Mapa();
        tabor = new Lokace("A Základní tábor", "Oheň, sklad, spánek", false);
        les = new Lokace("B Zasněžený les", "Dřevo, lov", false);
        mapa.pridejLokaci(tabor);
        mapa.pridejLokaci(les);
        mapa.propojLokace(tabor, les);

        cas = new Cas();
        statistiky = new Statistiky();
        inventar = new Inventar();
        Klima klima = new Klima();
        klima.setPocasi(Klima.pocasi.JASNO); // za jasna se energie každou hodinu nemění

        akce = new AkceHrace(mapa, tabor, cas, statistiky, klima, inventar);
    }

    // nastaví statistiku na přesnou hodnotu (zmen jen přičítá)
    private void nastav(Statistiky.Ukazatel ukazatel, int hodnota) {
        statistiky.zmen(ukazatel, hodnota - statistiky.get(ukazatel));
    }

    @Test
    void jidloPridaSytostAUbereKus() {
        inventar.pridejPredmet(Inventar.TypPredmetu.NOUZOVE_POTRAVINY);
        inventar.pridejPredmet(Inventar.TypPredmetu.NOUZOVE_POTRAVINY);
        nastav(Statistiky.Ukazatel.SYTOST, 50);

        assertTrue(akce.pouzij(Inventar.TypPredmetu.NOUZOVE_POTRAVINY));

        assertEquals(50 - 2 + 25, statistiky.get(Statistiky.Ukazatel.SYTOST)); // hodina -2, jídlo +25
        assertEquals(1, akce.pocet(Inventar.TypPredmetu.NOUZOVE_POTRAVINY));
        assertEquals(1, cas.getHodina());
    }

    @Test
    void vodaPridaVodu() {
        inventar.pridejPredmet(Inventar.TypPredmetu.PITNA_VODA);
        nastav(Statistiky.Ukazatel.VODA, 40);

        akce.pouzij(Inventar.TypPredmetu.PITNA_VODA);

        assertEquals(40 - 2 + 30, statistiky.get(Statistiky.Ukazatel.VODA));
    }

    @Test
    void lekarnickaLeci() {
        inventar.pridejPredmet(Inventar.TypPredmetu.LEKARNICKA);
        nastav(Statistiky.Ukazatel.ZDRAVI, 50);

        akce.pouzij(Inventar.TypPredmetu.LEKARNICKA);

        assertEquals(80, statistiky.get(Statistiky.Ukazatel.ZDRAVI));
    }

    @Test
    void sekeraSeNedaPouzit() {
        inventar.pridejPredmet(Inventar.TypPredmetu.SEKERA);

        assertFalse(akce.pouzij(Inventar.TypPredmetu.SEKERA));
        assertEquals(1, akce.pocet(Inventar.TypPredmetu.SEKERA));
        assertEquals(0, cas.getHodina()); // čas neběží
    }

    @Test
    void nejdeSnistCoHracNema() {
        assertFalse(akce.pouzij(Inventar.TypPredmetu.PITNA_VODA));
        assertEquals(0, cas.getHodina());
    }

    @Test
    void odhozeniUbereJedenKus() {
        inventar.pridejPredmet(Inventar.TypPredmetu.DREVO);
        inventar.pridejPredmet(Inventar.TypPredmetu.DREVO);

        assertTrue(akce.odhod(Inventar.TypPredmetu.DREVO));
        assertEquals(1, akce.pocet(Inventar.TypPredmetu.DREVO));
    }

    @Test
    void lanoNejdeOdhodit() {
        inventar.pridejPredmet(Inventar.TypPredmetu.LANO);

        assertFalse(akce.odhod(Inventar.TypPredmetu.LANO));
        assertTrue(inventar.obsahujePredmet(Inventar.TypPredmetu.LANO));
    }

    @Test
    void odpocinekPridaEnergii() {
        nastav(Statistiky.Ukazatel.ENERGIE, 50);

        akce.odpocivej();

        assertEquals(55, statistiky.get(Statistiky.Ukazatel.ENERGIE));
        assertEquals(1, cas.getHodina());
    }

    @Test
    void vLeseSeSpatNeda() {
        mapa.setPozice(les);

        assertFalse(akce.spi(4));
        assertEquals(0, cas.getHodina());
    }

    @Test
    void devetHodinSpankuNejde() {
        assertFalse(akce.spi(9));
    }

    @Test
    void seSpacakemSeVyspisLip() {
        inventar.pridejPredmet(Inventar.TypPredmetu.SPACI_PYTEL);
        nastav(Statistiky.Ukazatel.ENERGIE, 50);

        assertTrue(akce.spi(2));

        assertEquals(50 + 2 * 10, statistiky.get(Statistiky.Ukazatel.ENERGIE));
        assertEquals(2, cas.getHodina());
    }

    @Test
    void bezSpacakuJeSpanekHorsi() {
        nastav(Statistiky.Ukazatel.ENERGIE, 50);

        akce.spi(3);

        assertEquals(50 + 3 * 4, statistiky.get(Statistiky.Ukazatel.ENERGIE));
    }
}

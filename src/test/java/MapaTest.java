import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapaTest {

    Mapa mapa;
    Inventar inventar;
    Lokace tabor;
    Lokace les;
    Lokace jezero;
    Lokace jeskyne;
    Lokace zajic;

    // před každým testem se vytvoří stejná mapa jako v Main
    @BeforeEach
    void pripravMapu() {
        mapa = new Mapa();
        inventar = new Inventar();

        tabor = new Lokace("A Základní tábor", "Oheň, sklad, spánek", false);
        les = new Lokace("B Zasněžený les", "Dřevo, lov", false);
        jezero = new Lokace("C Zamrzlé jezero", "Voda, ryby", false);
        jeskyne = new Lokace("D Jeskyně", "2 náhodné předměty denně", true);
        zajic = new Lokace("E Zajíc", "Rozhovor, otázka o lano", false);

        mapa.pridejLokaci(tabor);
        mapa.pridejLokaci(les);
        mapa.pridejLokaci(jezero);
        mapa.pridejLokaci(jeskyne);
        mapa.pridejLokaci(zajic);

        mapa.propojLokace(tabor, les);
        mapa.propojLokace(tabor, jezero);
        mapa.propojLokace(les, jeskyne);
        mapa.propojLokace(les, zajic);
        mapa.propojLokace(jezero, jeskyne);
    }

    @Test
    void hraZacinaVTabore() {
        assertEquals(tabor, mapa.getPozice());
    }

    @Test
    void presunDoSousedniLokace() {
        boolean podarilo = mapa.jdiNaLokaci(les, inventar);

        assertTrue(podarilo);
        assertEquals(les, mapa.getPozice());
    }

    @Test
    void presunTamAZpet() {
        mapa.jdiNaLokaci(jezero, inventar);
        boolean podarilo = mapa.jdiNaLokaci(tabor, inventar);

        assertTrue(podarilo);
        assertEquals(tabor, mapa.getPozice());
    }

    @Test
    void nelzeJitDoNesousedniLokace() {
        // z tábora k zajíci cesta nevede
        boolean podarilo = mapa.jdiNaLokaci(zajic, inventar);

        assertFalse(podarilo);
        assertEquals(tabor, mapa.getPozice());
    }

    @Test
    void nelzeJitDoStejneLokace() {
        boolean podarilo = mapa.jdiNaLokaci(tabor, inventar);

        assertFalse(podarilo);
        assertEquals(tabor, mapa.getPozice());
    }

    @Test
    void doJeskyneNelzeBezLana() {
        mapa.jdiNaLokaci(les, inventar);
        boolean podarilo = mapa.jdiNaLokaci(jeskyne, inventar);

        assertFalse(podarilo);
        assertEquals(les, mapa.getPozice());
    }

    @Test
    void doJeskyneSLanemLze() {
        inventar.pridejPredmet(Inventar.TypPredmetu.LANO);
        mapa.jdiNaLokaci(les, inventar);
        boolean podarilo = mapa.jdiNaLokaci(jeskyne, inventar);

        assertTrue(podarilo);
        assertEquals(jeskyne, mapa.getPozice());
    }

    @Test
    void lanoSePoVstupuDoJeskyneSpotrebuje() {
        inventar.pridejPredmet(Inventar.TypPredmetu.LANO);
        mapa.jdiNaLokaci(les, inventar);
        mapa.jdiNaLokaci(jeskyne, inventar);

        assertFalse(inventar.obsahujePredmet(Inventar.TypPredmetu.LANO));
    }
}

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.Collections;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class SkladTest {

    private Mapa mapa;
    private Lokace tabor, les;
    private Cas cas;
    private Statistiky statistiky;
    private Inventar inventar;
    private Klima klima;
    private Svet svet;
    private Sklad sklad;

    @BeforeEach
    void pripravHru() {
        mapa = new Mapa();
        tabor = new Lokace("A Základní tábor", "Oheň, sklad, spánek", false);
        les = new Lokace("B Zasněžený les", "Dřevo, lov", false);
        mapa.pridejLokaci(tabor);
        mapa.pridejLokaci(les);
        mapa.setPozice(tabor);

        cas = new Cas();
        statistiky = new Statistiky();
        inventar = new Inventar();
        klima = new Klima();
        klima.setPocasi(Klima.pocasi.JASNO);
        svet = new Svet(cas, statistiky, klima, mapa, inventar, new Ohen(cas, klima), new Random());
        sklad = new Sklad(svet);
    }

    @Test
    void naZacatkuDveJidlaADveVody() {
        assertEquals(4, sklad.getPredmety().size());
        assertEquals(2, Collections.frequency(sklad.getPredmety(), Inventar.TypPredmetu.PITNA_VODA));
    }

    @Test
    void ulozeniAVybraniPresunePredmety() {
        svet.pridej(Inventar.TypPredmetu.DREVO, 3);

        assertTrue(sklad.uloz(Inventar.TypPredmetu.DREVO, 2));
        assertEquals(1, svet.pocet(Inventar.TypPredmetu.DREVO));
        assertEquals(6, sklad.getPredmety().size());

        assertTrue(sklad.vyber(Inventar.TypPredmetu.PITNA_VODA, 2));
        assertEquals(2, svet.pocet(Inventar.TypPredmetu.PITNA_VODA));
    }

    @Test
    void nemuzuUlozitCoNemamAniVybratCoNeni() {
        assertFalse(sklad.uloz(Inventar.TypPredmetu.SEKERA, 1));
        assertFalse(sklad.vyber(Inventar.TypPredmetu.DREVO, 1));
        assertFalse(sklad.vyber(Inventar.TypPredmetu.PITNA_VODA, 3));
        assertEquals(4, sklad.getPredmety().size());
    }

    @Test
    void plnyInventarNicNevybere() {
        svet.pridej(Inventar.TypPredmetu.DREVO, 16);

        assertFalse(sklad.vyber(Inventar.TypPredmetu.PITNA_VODA, 1));
        assertEquals(4, sklad.getPredmety().size());
    }

    @Test
    void mimoTaborSeSkladNeotevre() {
        mapa.setPozice(les);
        svet.pridej(Inventar.TypPredmetu.DREVO, 1);

        // 1 = uložit, 1. předmět, 1 kus
        sklad.otevri(new Scanner("1\n1\n1\n"));

        assertEquals(1, svet.pocet(Inventar.TypPredmetu.DREVO));
        assertEquals(4, sklad.getPredmety().size());
    }

    @Test
    void prikazSkladVTaboreUlozi() {
        svet.pridej(Inventar.TypPredmetu.DREVO, 2);

        sklad.otevri(new Scanner("1\n1\n2\n"));

        assertEquals(0, svet.pocet(Inventar.TypPredmetu.DREVO));
        assertEquals(6, sklad.getPredmety().size());
    }

    @Test
    void skladSeUloziANacte() throws Exception {
        File soubor = File.createTempFile("whiteout", ".txt");
        soubor.deleteOnExit();
        SpravceUlozeni ulozeni = new SpravceUlozeni(soubor.getPath(), cas, klima, mapa, statistiky, inventar);
        ulozeni.setSklad(sklad);
        svet.pridej(Inventar.TypPredmetu.DREVO, 1);
        sklad.uloz(Inventar.TypPredmetu.DREVO, 1);
        ulozeni.uloz();

        sklad.getPredmety().clear();
        ulozeni.nacti();

        assertEquals(5, sklad.getPredmety().size());
        assertTrue(sklad.getPredmety().contains(Inventar.TypPredmetu.DREVO));
    }
}

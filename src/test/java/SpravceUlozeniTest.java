import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.file.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class SpravceUlozeniTest {

    // dočasná složka, JUnit ji po testu smaže
    @TempDir
    Path slozka;

    private Path soubor;
    private SpravceUlozeni spravce;

    private Cas cas;
    private Klima klima;
    private Mapa mapa;
    private Statistiky statistiky;
    private Inventar inventar;
    private Lokace tabor;
    private Lokace les;

    @BeforeEach
    void pripravHru() {
        soubor = slozka.resolve("whiteout_save.txt");
        spravce = new SpravceUlozeni(soubor.toString());

        cas = new Cas();
        klima = new Klima();
        klima.setPocasi(Klima.pocasi.JASNO);
        statistiky = new Statistiky();
        inventar = new Inventar();

        mapa = new Mapa();
        tabor = new Lokace("A Základní tábor", "Oheň, sklad, spánek", false);
        les = new Lokace("B Zasněžený les", "Dřevo, lov", false);
        mapa.pridejLokaci(tabor);
        mapa.pridejLokaci(les);
    }

    @Test
    void poNacteniJeHraStejnaJakoPriUlozeni() throws Exception {
        cas.nastav(3, 14);
        klima.setPocasi(Klima.pocasi.SNĚŽENÍ);
        mapa.setPozice(les);
        statistiky.nastav(Statistiky.Ukazatel.ZDRAVI, 64);
        inventar.pridejPredmet(Inventar.TypPredmetu.SEKERA);
        inventar.pridejPredmet(Inventar.TypPredmetu.DREVO);
        inventar.pridejPredmet(Inventar.TypPredmetu.DREVO);

        spravce.uloz(cas, klima, mapa, statistiky, inventar);

        // úplně nová hra a do ní načteme tu uloženou
        Cas novyCas = new Cas();
        Klima noveKlima = new Klima();
        Statistiky noveStatistiky = new Statistiky();
        Inventar novyInventar = new Inventar();
        mapa.setPozice(tabor);

        spravce.nacti(novyCas, noveKlima, mapa, noveStatistiky, novyInventar);

        assertEquals(3, novyCas.getDen());
        assertEquals(14, novyCas.getHodina());
        assertEquals(Klima.pocasi.SNĚŽENÍ, noveKlima.getPocasi());
        assertSame(les, mapa.getPozice());
        assertEquals(64, noveStatistiky.get(Statistiky.Ukazatel.ZDRAVI));
        assertEquals(inventar.getPredmety(), novyInventar.getPredmety());
    }

    @Test
    void kdyzSouborNeniVyhodiSeIOException() {
        assertThrows(IOException.class, () -> spravce.nacti(cas, klima, mapa, statistiky, inventar));
    }

    @Test
    void zdraviPres100SeNenacteAHraZustaneStejna() throws Exception {
        // den, hodina, počasí, lokace a 6 statistik (zdraví je 150)
        Files.write(soubor, List.of("5", "10", "JASNO", "A Základní tábor",
                "150", "85", "85", "75", "90", "80"));

        assertThrows(NeplatneUlozeniException.class, () -> spravce.nacti(cas, klima, mapa, statistiky, inventar));

        assertEquals(1, cas.getDen());
        assertEquals(100, statistiky.get(Statistiky.Ukazatel.ZDRAVI));
    }

    @Test
    void kdyzChybiRadkyNenacteSe() throws Exception {
        Files.write(soubor, List.of("2", "5"));

        assertThrows(NeplatneUlozeniException.class, () -> spravce.nacti(cas, klima, mapa, statistiky, inventar));
    }

    @Test
    void neznamaLokaceSeNenacte() throws Exception {
        Files.write(soubor, List.of("5", "10", "JASNO", "Narnie",
                "100", "85", "85", "75", "90", "80"));

        assertThrows(NeplatneUlozeniException.class, () -> spravce.nacti(cas, klima, mapa, statistiky, inventar));
        assertSame(tabor, mapa.getPozice());
    }
}

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class InterakceTest {

    private Mapa mapa;
    private Lokace tabor, les, jezero;
    private Cas cas;
    private Statistiky statistiky;
    private Inventar inventar;
    private Ohen ohen;
    private Svet svet;
    private MenuAkci menu;

    // náhoda, která vrací vždy 0, takže lov vyjde a zapalovač neselže
    private static class NahodaNula extends Random {
        @Override
        public int nextInt(int bound) {
            return 0;
        }
    }

    @BeforeEach
    void pripravHru() {
        mapa = new Mapa();
        tabor = new Lokace("A Základní tábor", "Oheň, sklad, spánek", false);
        les = new Lokace("B Zasněžený les", "Dřevo, lov", false);
        jezero = new Lokace("C Zamrzlé jezero", "Voda, ryby", false);
        mapa.pridejLokaci(tabor);
        mapa.pridejLokaci(les);
        mapa.pridejLokaci(jezero);

        cas = new Cas();
        statistiky = new Statistiky();
        inventar = new Inventar();
        Klima klima = new Klima();
        klima.setPocasi(Klima.pocasi.JASNO);
        ohen = new Ohen(cas, klima);

        svet = new Svet(cas, statistiky, klima, mapa, inventar, ohen, new NahodaNula());
        Lokace jeskyne = new Lokace("D Jeskyně", "Zásoby", true);
        Lokace zajic = new Lokace("E Zajíc", "Rozhovor", false);
        menu = new MenuAkci(svet, tabor, les, jezero, jeskyne, zajic);
        statistiky.setSvet(svet);
    }

    private Scanner vstup(String text) {
        return new Scanner(text);
    }

    @Test
    void bezSekeryMax4Drev() {
        mapa.setPozice(les);

        menu.proved(1, vstup("6\n"));
        assertEquals(0, svet.pocet(Inventar.TypPredmetu.DREVO));

        menu.proved(1, vstup("4\n"));
        assertEquals(4, svet.pocet(Inventar.TypPredmetu.DREVO));
        assertEquals(2, cas.getHodina());
    }

    @Test
    void sekeraDa6Drev() {
        mapa.setPozice(les);
        inventar.pridejPredmet(Inventar.TypPredmetu.SEKERA);

        menu.proved(1, vstup("6\n"));

        assertEquals(6, svet.pocet(Inventar.TypPredmetu.DREVO));
    }

    @Test
    void plnyInventarNicNepridaAniNezabereCas() {
        mapa.setPozice(les);
        svet.pridej(Inventar.TypPredmetu.TALISMAN, 14);

        menu.proved(1, vstup("4\n"));

        assertEquals(0, svet.pocet(Inventar.TypPredmetu.DREVO));
        assertEquals(0, cas.getHodina());
    }

    @Test
    void bezDrevaOhenNezapalim() {
        menu.proved(1, vstup(""));

        assertFalse(ohen.hori());
        assertEquals(0, cas.getHodina());
    }

    @Test
    void zapaleniPrilozeniATeploUOhne() {
        inventar.pridejPredmet(Inventar.TypPredmetu.KRESADLO);
        svet.pridej(Inventar.TypPredmetu.DREVO, 3);

        menu.proved(1, vstup(""));
        assertTrue(ohen.hori());
        assertEquals(1, cas.getHodina()); // křesadlo 1 h

        int teplo = statistiky.get(Statistiky.Ukazatel.TEPLOTA);
        menu.proved(2, vstup("2\n"));

        assertEquals(0, svet.pocet(Inventar.TypPredmetu.DREVO));
        assertEquals(4 - 1 + 8, ohen.getPalivo()); // 4 ze zapálení, 1 shořelo, 8 přiloženo
        assertEquals(teplo + 5, statistiky.get(Statistiky.Ukazatel.TEPLOTA));
    }

    @Test
    void ohenHoriIKdyzTuNejsem() {
        ohen.pridej(4);

        cas.pridejHodiny(3, les, statistiky, svet.klima);

        assertEquals(1, ohen.getPalivo());
    }

    @Test
    void prevareniVodyAJidlo() {
        ohen.pridej(10);
        svet.pridej(Inventar.TypPredmetu.NEZPRACOVANA_VODA, 4);
        svet.pridej(Inventar.TypPredmetu.SYROVA_POTRAVA, 3);

        menu.proved(3, vstup("4\n"));
        menu.proved(4, vstup("3\n"));

        assertEquals(4, svet.pocet(Inventar.TypPredmetu.PITNA_VODA));
        assertEquals(3, svet.pocet(Inventar.TypPredmetu.PRIPRAVENA_POTRAVA));
        assertEquals(3, cas.getHodina()); // voda bez nádoby 2 h, jídlo 1 h
    }

    @Test
    void kovovaNadobaZrychliVodu() {
        ohen.pridej(10);
        inventar.pridejPredmet(Inventar.TypPredmetu.KOVOVA_NADOBA);
        svet.pridej(Inventar.TypPredmetu.NEZPRACOVANA_VODA, 2);

        menu.proved(3, vstup("2\n"));

        assertEquals(1, cas.getHodina());
    }

    @Test
    void bezOhneNeprevarim() {
        svet.pridej(Inventar.TypPredmetu.NEZPRACOVANA_VODA, 2);

        menu.proved(3, vstup("2\n"));

        assertEquals(2, svet.pocet(Inventar.TypPredmetu.NEZPRACOVANA_VODA));
    }

    @Test
    void lovRybolovASnih() {
        mapa.setPozice(les);
        menu.proved(2, vstup(""));
        assertEquals(3, svet.pocet(Inventar.TypPredmetu.SYROVA_POTRAVA));

        mapa.setPozice(jezero);
        menu.proved(1, vstup("6\n"));
        menu.proved(2, vstup(""));
        assertEquals(6, svet.pocet(Inventar.TypPredmetu.SYROVA_POTRAVA));
        assertEquals(6, svet.pocet(Inventar.TypPredmetu.NEZPRACOVANA_VODA));
    }

    @Test
    void termodekaUbereUbytekTepla() {
        mapa.setPozice(les);
        inventar.pridejPredmet(Inventar.TypPredmetu.TERMODEKA);
        int teplo = statistiky.get(Statistiky.Ukazatel.TEPLOTA);

        cas.pridejHodiny(1, les, statistiky, svet.klima);

        assertEquals(teplo - 3 + 1, statistiky.get(Statistiky.Ukazatel.TEPLOTA)); // za jasna -3, deka +1
    }

    @Test
    void cekaniUOhneHreje() {
        ohen.pridej(4);
        int teplo = statistiky.get(Statistiky.Ukazatel.TEPLOTA);

        cas.pridejHodiny(1, tabor, statistiky, svet.klima); // jako příkaz cekej

        assertEquals(teplo + 5, statistiky.get(Statistiky.Ukazatel.TEPLOTA));
    }

    @Test
    void spanekUOhneJeDobry() {
        AkceHrace akce = new AkceHrace(mapa, tabor, cas, statistiky, svet.klima, inventar);
        akce.setOhen(ohen);
        ohen.pridej(10);
        int energie = statistiky.get(Statistiky.Ukazatel.ENERGIE);

        akce.spi(1);

        assertEquals(energie + 8, statistiky.get(Statistiky.Ukazatel.ENERGIE)); // bez ohně a spacáku jen +4
    }

    @Test
    void ohenSeUloziANacte() throws Exception {
        File soubor = File.createTempFile("whiteout", ".txt");
        soubor.deleteOnExit();
        SpravceUlozeni ulozeni = new SpravceUlozeni(soubor.getPath(), cas, svet.klima, mapa, statistiky, inventar);
        ulozeni.setOhen(ohen);
        ohen.pridej(12);
        ohen.uberZapalovac();
        ulozeni.uloz();

        ohen.nastav(0, 8);
        ulozeni.nacti();

        assertEquals(12, ohen.getPalivo());
        assertEquals(7, ohen.getZapalovac());
    }

    @Test
    void spatnyOhenSeNenacte() throws Exception {
        File soubor = File.createTempFile("whiteout", ".txt");
        soubor.deleteOnExit();
        Files.write(soubor.toPath(), List.of("1", "5", "JASNO", "A Základní tábor",
                "100", "85", "85", "75", "90", "80", "OHEN 99 8"));
        SpravceUlozeni ulozeni = new SpravceUlozeni(soubor.getPath(), cas, svet.klima, mapa, statistiky, inventar);
        ulozeni.setOhen(ohen);

        assertThrows(NeplatneUlozeniException.class, ulozeni::nacti);
        assertEquals(0, ohen.getPalivo());
    }
}

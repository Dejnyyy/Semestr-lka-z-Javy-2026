import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PribehTest {

    @Test
    void uvodNeniPrazdny() {
        assertFalse(Pribeh.getUvod().isBlank());
    }

    @Test
    void probuzeniNeniPrazdne() {
        assertFalse(Pribeh.getProbuzeni().isBlank());
    }

    @Test
    void uvodZminujeVyberCtyrVeci() {
        // GDD: hráč si před startem vybírá přesně 4 předměty
        assertTrue(Pribeh.getUvod().contains("čtyři věci"));
    }

    @Test
    void probuzeniZminujeCilDesetDni() {
        // GDD: vítězství = přežít 10 dní
        assertTrue(Pribeh.getProbuzeni().contains("deset dní"));
    }

    @Test
    void probuzeniPredstavujeZajice() {
        assertTrue(Pribeh.getProbuzeni().contains("zajíc"));
    }
}

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CasTest {

    @Test
    void hraZacinaPrvniDenOPulnoci() {
        Cas cas = new Cas();
        assertEquals(1, cas.getDen());
        assertEquals(0, cas.getHodina());
    }

    @Test
    void poPulnociZacneNovyDen() {
        Cas cas = new Cas();
        cas.pridejHodiny(23);
        cas.pridejHodiny(2);
        assertEquals(2, cas.getDen());
        assertEquals(1, cas.getHodina());
    }

    @Test
    void poDesetiDnechJeJedenactyDen() {
        Cas cas = new Cas();
        for (int i = 0; i < 240; i++) {
            cas.pridejHodiny(1);
        }
        assertEquals(11, cas.getDen());
        assertEquals(0, cas.getHodina());
    }
}

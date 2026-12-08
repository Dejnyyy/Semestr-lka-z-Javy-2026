import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @Test
    void hracVyberePrave4Predmety() {
        // místo klávesnice: hráč zadá 1, 4, 8, 2 a pak konec
        System.setIn(new ByteArrayInputStream("1\n4\n8\n2\nkonec\n".getBytes()));

        // zachytíme, co hra vypíše
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();
        System.setOut(new PrintStream(vystup));

        Main.main(new String[0]);

        // v inventáři musí být 4 předměty
        assertTrue(vystup.toString().contains("Sloty: 4/16"));
    }

    @Test
    void zasobyNaStartuZaberouTriSloty() {
        // 10 jídlo, 12 voda (obojí 3 kusy), 1 sekera, 2 nůž
        System.setIn(new ByteArrayInputStream("10 12 1 2\nkonec\n".getBytes()));

        ByteArrayOutputStream vystup = new ByteArrayOutputStream();
        System.setOut(new PrintStream(vystup));

        Main.main(new String[0]);

        // 3 + 3 + 1 + 1 = 8 slotů
        String text = vystup.toString();
        assertTrue(text.contains("Sloty: 8/16"));
        assertTrue(text.contains("NOUZOVE_POTRAVINY ×3"));
    }
}

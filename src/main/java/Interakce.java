import java.util.Scanner;

// akce, kterou jde udělat v lokaci (vybírá se číslem)
public interface Interakce {

    String getNazev();

    // false = hráč umřel
    boolean proved(Scanner ctecka);
}

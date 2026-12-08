public class Napoveda {

    // Vypíše všechny příkazy, které hráč může ve hře použít.
    public void vypisNapovedu() {
        System.out.println("=== NAPOVEDA ===");
        System.out.println("Prikazy: stav | mapa | inventar | napoveda | uloz | nacti | menu | cekej | odpocinek | spi | jdi <lokalita> | zpet | konec");
        System.out.println("Lokality pro jdi: tabor, les, jezero, jeskyne, zajic | Akce v lokalite zadavej cislem z menu.");
    }

}

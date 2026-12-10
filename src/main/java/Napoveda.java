public class Napoveda {

    // Vypíše všechny příkazy, které hráč může ve hře použít.
    public void vypisNapovedu() {
        System.out.println("=== NAPOVEDA ===");
        System.out.println("Prikazy: stav | mapa | inventar | napoveda | uloz | nacti | cekej | jdi <lokalita> | zpet | konec");
        System.out.println("Interakce: pouzij | odhod | odpocinek | spi | sklad | akce (pak cislo akce v lokaci)");
        System.out.println("Lokality pro jdi: tabor, les, jezero, jeskyne, zajic | Akce v lokalite zadavej cislem (seznam vypise prikaz akce).");
    }

}

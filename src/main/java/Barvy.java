public class Barvy {


    // Pro přidání barvy textu (Barvy.(barva) + "text" + Barvy.reset)
    // Budu rád když to budete používat, vypadá to dobře.
    public static final String reset = "\u001B[0m";

    public static final String cervena = "\u001B[31m";
    public static final String zelena = "\u001B[32m";
    public static final String zluta = "\u001B[33m";
    public static final String modra = "\u001B[34m";
    public static final String fialova = "\u001B[35m";
    public static final String bila = "\u001B[97m";

    public static final String jasna_cervena = "\u001B[91m";
    public static final String jasna_zelena = "\u001B[92m";
    public static final String jasna_zluta = "\u001B[93m";
    public static final String jasna_modra = "\u001B[94m";
    public static final String jasna_fialova = "\u001B[95m";
    public static final String jasna_azurova = "\u001B[96m";

    public static final String thicc = "\u001B[1m";
    public static final String kurziva = "\u001B[3m";
    public static final String podtrzene = "\u001B[4m";
    public static final String blikani = "\u001B[5m";
    public static final String inverzni = "\u001B[7m";
    public static final String skryte = "\u001B[8m";
    public static final String preskrtnute = "\u001B[9m";
    public static final String inverzni_blikani = "\u001B[5;7m";

    public static final String pozadi_cervena = "\u001B[41m";
    public static final String pozadi_zelena = "\u001B[42m";
    public static final String pozadi_zluta = "\u001B[43m";
    public static final String pozadi_modra = "\u001B[44m";
    public static final String pozadi_fialova = "\u001B[45m";
    public static final String pozadi_azurova = "\u001B[46m";
    public static final String pozadi_bila = "\u001B[47m";

    public static String barvaPodleHodnoty(int hodnota) {
        if (hodnota < 20) {
            return cervena;
        } else if (hodnota < 40) {
            return jasna_cervena;
        } else if (hodnota < 60) {
            return zluta;
        } else if (hodnota < 80) {
            return jasna_zelena;
        } else {
            return zelena;
        }
    }
    public static String barvaTeploty(int hodnota) {
        hodnota = Math.max(0, Math.min(100, hodnota));

        int red;
        int green;
        int blue;

        // 0 = modrá, 100 = červená
        red = (int) (255 * (hodnota / 100.0));
        blue = 255 - red;
        green = 0;

        return String.format("\u001B[38;2;%d;%d;%dm",
                red, green, blue);
    }

    public static String progressBar(int hodnota, String barva) {
        int delka = 20;

        hodnota = Math.clamp(hodnota, 0, 100);

        int vyplneno = hodnota * delka / 100;

        return barva
                + "█".repeat(vyplneno)
                + "\u001B[90m"
                + "░".repeat(delka - vyplneno)
                + reset;
    }

    public static String barvaKritickehoStavu(int hodnota, int kritickaHodnota) {
        if (hodnota <= kritickaHodnota) {
            return inverzni_blikani + cervena;
        }

        return barvaPodleHodnoty(hodnota);
    }
}

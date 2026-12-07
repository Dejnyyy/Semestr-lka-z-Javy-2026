public class Pribeh {

    private static final String UVOD = """
            ===========================================================================================
            Mělo to být rutinní nasazení. Turista v nouzi, souřadnice v sedle pod hřebenem,
            předpověď: sněžení, horší viditelnost. Pilot tvrdil, že se otočíte dřív, než se to zavře.

            Nestihli jste to.

            Bílá stěna přišla bez varování. Vrtulník se otřásl, rotor škrtl o skálu
            a svět se převrátil.

            Když otevřeš oči, kabina leží na boku a pomalu se propadá do sněhu.
            Nikdo z posádky neodpovídá. Vysílačka mlčí.

            Než tě znovu přemůže tma, stihneš z trosek vytáhnout jen čtyři věci.
            Pro zbytek se už nevrátíš.
            ===========================================================================================
            """;

    private static final String PROBUZENI = """
            ===========================================================================================           
            Probouzí tě mráz. Je noc. Ležíš pod provizorním přístřeškem u vraku,
            vedle tebe je studené ohniště a pár zásob.

            Nikdo neví, kde jsi. V tomhle počasí tě hledat nebudou.

            Na kraji světla sedí ve sněhu bílý zajíc a dívá se přímo na tebe.
            Než zmizí ve tmě, máš pocit, že promluvil.

            Vydrž deset dní.
            (pro příkazy napiš "napoveda")
            ===========================================================================================
            """;

    public static String getUvod() {
        return UVOD;
    }

    public static String getProbuzeni() {
        return PROBUZENI;
    }

    public static void vypisUvod() {
        System.out.println(Barvy.thicc + UVOD + Barvy.reset);
    }

    public static void vypisProbuzeni() {
        System.out.println(Barvy.thicc + PROBUZENI + Barvy.reset);
    }
}

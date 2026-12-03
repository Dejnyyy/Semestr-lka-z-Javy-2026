import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        int i;
        for(i=0; i<67; i++){
            System.out.println("Ahoj, Dejny byl tu");}

        Inventar inventar = new Inventar();

        System.out.println("WHITEOUT");

        Pribeh.vypisUvod();
        // TODO: výběr 4 předmětů (dělá Incrafak)
        Pribeh.vypisProbuzeni();

        Napoveda napoveda = new Napoveda();
        Scanner ctecka = new Scanner(System.in);

        String prikaz = "";
        while (!prikaz.equals("konec")) {
            prikaz = ctecka.nextLine();

            if (prikaz.equals("napoveda")) {
                napoveda.vypisNapovedu();
            }
        }
    }

}

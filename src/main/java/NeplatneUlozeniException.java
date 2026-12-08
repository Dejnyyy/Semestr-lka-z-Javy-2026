// Vlastní výjimka, když je uložená hra poškozená (chybí údaj, číslo mimo rozsah...)
public class NeplatneUlozeniException extends Exception {

    public NeplatneUlozeniException(String zprava) {
        super(zprava);
    }
}

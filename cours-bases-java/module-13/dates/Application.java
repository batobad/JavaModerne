import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Application {

    public static void main(String[] args) {
        LocalDate achat = LocalDate.parse("2026-01-31");
        System.out.println("Un mois après : " + achat.plusMonths(1));

        LocalDate limite = LocalDate.of(2026, 3, 15);
        System.out.println("Avant la limite : " + achat.isBefore(limite));
        System.out.println("Jours restants : " + ChronoUnit.DAYS.between(achat, limite));

        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        System.out.println("Pour l'écran : " + achat.format(format));

        try {
            LocalDate.parse("2026-02-31");
        } catch (DateTimeException e) {
            System.out.println("Refusée : " + e.getMessage());
        }
    }
}

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Partage {

    public static void main(String[] args) {
        BigDecimal repas = new BigDecimal("100.00");
        BigDecimal trois = new BigDecimal("3");

        BigDecimal part = repas.divide(trois, 2, RoundingMode.HALF_UP);
        BigDecimal reste = repas.subtract(part.multiply(trois));

        System.out.println("Part : " + part);
        System.out.println("Il manque : " + reste);
        System.out.println("La dernière personne paie : " + part.add(reste));
    }
}

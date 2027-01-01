import java.math.BigDecimal;
import java.math.RoundingMode;

public class Application {

    public static void main(String[] args) {
        System.out.println("double : " + (0.1 + 0.2));

        BigDecimal a = new BigDecimal("0.1");
        BigDecimal b = new BigDecimal("0.2");
        System.out.println("BigDecimal : " + a.add(b));

        BigDecimal prix = new BigDecimal("1500.50");
        BigDecimal total = prix.multiply(new BigDecimal("3"));
        System.out.println("Total : " + total);

        BigDecimal taxe = total.multiply(new BigDecimal("0.18"));
        System.out.println("Taxe : " + taxe);
        System.out.println("Taxe arrondie : " + taxe.setScale(2, RoundingMode.HALF_UP));

        BigDecimal part = total.divide(new BigDecimal("7"), 2, RoundingMode.HALF_UP);
        System.out.println("Un septième : " + part);
    }
}

import java.math.BigDecimal;

public class Application {

    public static void main(String[] args) {
        System.out.println(new BigDecimal(0.1));
        System.out.println(new BigDecimal("0.1"));

        BigDecimal x = new BigDecimal("2.0");
        BigDecimal y = new BigDecimal("2.00");
        System.out.println("equals : " + x.equals(y));
        System.out.println("compareTo : " + (x.compareTo(y) == 0));
    }
}

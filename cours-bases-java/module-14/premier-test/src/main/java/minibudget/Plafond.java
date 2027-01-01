package minibudget;

public class Plafond {
    private final int maximum;

    public Plafond(int maximum) {
        if (maximum < 0) {
            throw new IllegalArgumentException("Plafond négatif : " + maximum);
        }
        this.maximum = maximum;
    }

    /** Rend le montant dépassé, ou 0 si le total reste dans le plafond. */
    public int depassement(int total) {
        return total > maximum ? total - maximum : 0;
    }
}

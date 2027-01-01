public class SansObjet {

    public static void main(String[] args) {
        Depense[] depenses = new Depense[2];
        depenses[0] = new Depense("Salon", "Commercial", 6200);

        System.out.println(depenses[0].montant);
        System.out.println(depenses[1].montant);
    }
}

public class Application {

    public static void main(String[] args) {
        Departement commercial = new Departement("Commercial", 6000);
        System.out.println(commercial.nom + ", dépassement : " + commercial.depassement(6980));
        System.out.println(commercial.nom + ", dépassement : " + commercial.depassement(5000));
    }
}

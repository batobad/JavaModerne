import java.util.ArrayList;
import java.util.List;

public class Application {

    public static void main(String[] args) {
        List<String> libelles = new ArrayList<>();
        libelles.add("Ordinateurs");
        libelles.add("Salon");
        libelles.add("Brochures");

        System.out.println(libelles);
        System.out.println("Taille : " + libelles.size());
        System.out.println("Première : " + libelles.get(0));
        System.out.println("Contient Salon : " + libelles.contains("Salon"));

        libelles.remove("Salon");
        libelles.set(0, "Écrans");
        System.out.println(libelles);

        for (String libelle : libelles) {
            System.out.println("- " + libelle);
        }
    }
}

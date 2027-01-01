import java.nio.file.Files;
import java.nio.file.Paths;

public class Lecture {

    public static void main(String[] args) {
        long taille = Files.size(Paths.get("depenses.csv"));
        System.out.println(taille);
    }
}

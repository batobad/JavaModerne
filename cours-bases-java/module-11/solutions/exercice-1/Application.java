import java.util.List;

public class Application {

    public static void main(String[] args) {
        List<Integer> montants = List.of(4800, 6200, 7000);

        new Controle(new AnnonceurConsole()).verifier(montants);

        AnnonceurMemoire memoire = new AnnonceurMemoire();
        new Controle(memoire).verifier(montants);
        System.out.println("Messages gardés : " + memoire.getMessages().size());
    }
}

public class AnnonceurConsole implements Annonceur {

    @Override
    public void annoncer(String message) {
        System.out.println(message);
    }
}

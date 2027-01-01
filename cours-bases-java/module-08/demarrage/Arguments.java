public class Arguments {

    public static void main(String[] args) {
        System.out.println("Nombre de mots : " + args.length);
        for (String mot : args) {
            System.out.println("- " + mot);
        }
    }
}

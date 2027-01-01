void main() {
    String saisie = "  Salon Java  ";
    String propre = saisie.trim();

    IO.println("[" + saisie + "]");
    IO.println("[" + propre + "]");
    IO.println("Longueur : " + propre.length());
    IO.println("Premier caractère : " + propre.charAt(0));
    IO.println("Majuscules : " + propre.toUpperCase());
    IO.println("Commence par Salon : " + propre.startsWith("Salon"));
    IO.println("Contient Python : " + propre.contains("Python"));
    IO.println("De la case 6 à la fin : " + propre.substring(6));
    IO.println("Vide : " + propre.isEmpty());
}

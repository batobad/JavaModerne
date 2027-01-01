void main() {
    String reponse = IO.readln("Prix : ");
    int prix = Integer.parseInt(reponse);
    int quantite = Integer.parseInt(IO.readln("Quantité : "));

    IO.println("Total : " + prix * quantite);
}

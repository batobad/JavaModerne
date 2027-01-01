void main() {
    String[] libelles = {"Ordinateurs", "Salon", "Écrans"};
    StringBuilder texte = new StringBuilder();

    for (String libelle : libelles) {
        texte.append("- ").append(libelle).append("\n");
    }
    IO.print(texte.toString());
}

String niveau(int montant) {
    if (montant >= 5000) {
        return "direction";
    }
    if (montant >= 1000) {
        return "responsable";
    }
    return "aucun";
}

void main() {
    IO.println("6200 : " + niveau(6200));
    IO.println("780 : " + niveau(780));
}

package io.github.batobad.module10.ancien;

public class Export {

    public static void main(String[] args) {
        Export export = new Export();
        System.out.println("Export en cours");
    }

    @Override
    protected void finalize() {
        System.out.println("Export fermé");
    }
}

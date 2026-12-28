package io.github.batobad.module10.moderne;

public class Export implements AutoCloseable {

    void main() {
        try (Export export = new Export()) {
            IO.println("Export en cours");
        }
    }

    @Override
    public void close() {
        IO.println("Export fermé");
    }
}

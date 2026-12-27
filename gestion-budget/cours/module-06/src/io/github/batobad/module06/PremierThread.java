package io.github.batobad.module06;

public class PremierThread {

    void main() throws InterruptedException {
        Thread thread = Thread.ofVirtual().start(
                () -> IO.println("Virtuel : " + Thread.currentThread().isVirtual()));
        thread.join();

        IO.println("Programme principal terminé");
    }
}

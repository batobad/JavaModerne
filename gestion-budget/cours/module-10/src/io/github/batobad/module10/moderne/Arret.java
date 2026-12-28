package io.github.batobad.module10.moderne;

public class Arret {

    void main() throws InterruptedException {
        Thread calcul = Thread.ofVirtual().start(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                Thread.yield();
            }
        });
        calcul.interrupt();
        calcul.join();
        IO.println("Calcul arrêté");
    }
}

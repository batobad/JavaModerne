package io.github.batobad.module10.ancien;

public class Arret {

    public static void main(String[] args) {
        Thread calcul = new Thread(() -> {
            while (true) {
                Thread.yield();
            }
        });
        calcul.setDaemon(true);
        calcul.start();
        calcul.stop();
        System.out.println("Calcul arrêté");
    }
}

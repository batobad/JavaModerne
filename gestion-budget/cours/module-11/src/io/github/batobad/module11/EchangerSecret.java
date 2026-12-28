package io.github.batobad.module11;

import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Arrays;
import javax.crypto.KEM;
import javax.crypto.SecretKey;

public class EchangerSecret {

    void main() throws GeneralSecurityException {
        // Le serveur crée ses clés et publie sa clé publique.
        KeyPair serveur = KeyPairGenerator.getInstance("ML-KEM").generateKeyPair();
        KEM outil = KEM.getInstance("ML-KEM");

        // Le client crée un secret, et son enveloppe pour le serveur.
        KEM.Encapsulated envoi = outil.newEncapsulator(serveur.getPublic()).encapsulate();
        SecretKey secretClient = envoi.key();

        // Le serveur ouvre l'enveloppe avec sa clé privée.
        SecretKey secretServeur = outil.newDecapsulator(serveur.getPrivate())
                .decapsulate(envoi.encapsulation());

        IO.println("Même secret ? " + Arrays.equals(secretClient.getEncoded(), secretServeur.getEncoded()));
    }
}

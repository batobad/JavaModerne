package io.github.batobad.module11;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;

public class SignerFacture {

    void main() throws GeneralSecurityException {
        KeyPair cles = KeyPairGenerator.getInstance("ML-DSA").generateKeyPair();
        byte[] facture = "Ordinateurs;4800".getBytes(StandardCharsets.UTF_8);
        byte[] modifiee = "Ordinateurs;9800".getBytes(StandardCharsets.UTF_8);

        byte[] signature = signer(facture, cles.getPrivate());

        IO.println("Facture d'origine valide ? " + verifier(facture, signature, cles.getPublic()));
        IO.println("Facture modifiée valide ? " + verifier(modifiee, signature, cles.getPublic()));
        IO.println("Taille de la signature : " + signature.length + " octets");
    }

    byte[] signer(byte[] donnees, PrivateKey cle) throws GeneralSecurityException {
        Signature outil = Signature.getInstance("ML-DSA");
        outil.initSign(cle);
        outil.update(donnees);
        return outil.sign();
    }

    boolean verifier(byte[] donnees, byte[] signature, PublicKey cle) throws GeneralSecurityException {
        Signature outil = Signature.getInstance("ML-DSA");
        outil.initVerify(cle);
        outil.update(donnees);
        return outil.verify(signature);
    }
}

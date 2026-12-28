package io.github.batobad.module11;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.KDF;
import javax.crypto.SecretKey;
import javax.crypto.spec.HKDFParameterSpec;

public class DeriverCles {

    void main() throws GeneralSecurityException {
        byte[] secret = new byte[32];
        new SecureRandom().nextBytes(secret);

        SecretKey factures = deriver(secret, "factures");
        SecretKey salaires = deriver(secret, "salaires");

        IO.println("Taille d'une clé : " + factures.getEncoded().length + " octets");
        IO.println("Clés identiques ? " + Arrays.equals(factures.getEncoded(), salaires.getEncoded()));
    }

    SecretKey deriver(byte[] secret, String usage) throws GeneralSecurityException {
        KDF kdf = KDF.getInstance("HKDF-SHA256");
        return kdf.deriveKey("AES", HKDFParameterSpec.ofExtract()
                .addIKM(secret)
                .thenExpand(usage.getBytes(StandardCharsets.UTF_8), 32));
    }
}

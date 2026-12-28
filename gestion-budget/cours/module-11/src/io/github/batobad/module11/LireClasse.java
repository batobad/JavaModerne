package io.github.batobad.module11;

import java.io.IOException;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;

public class LireClasse {

    void main() throws IOException {
        byte[] octets;
        try (InputStream source = Runnable.class.getResourceAsStream("Runnable.class")) {
            octets = source.readAllBytes();
        }

        ClassModel classe = ClassFile.of().parse(octets);
        IO.println("Nom : " + classe.thisClass().asInternalName());
        IO.println("Version : " + classe.majorVersion());
        for (MethodModel methode : classe.methods()) {
            IO.println("Méthode : " + methode.methodName().stringValue());
        }
    }
}

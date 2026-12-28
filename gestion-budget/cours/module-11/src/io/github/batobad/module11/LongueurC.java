package io.github.batobad.module11;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

public class LongueurC {

    void main() throws Throwable {
        Linker systeme = Linker.nativeLinker();
        MethodHandle strlen = systeme.downcallHandle(
                systeme.defaultLookup().findOrThrow("strlen"),
                FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS));

        try (Arena memoire = Arena.ofConfined()) {
            MemorySegment texte = memoire.allocateFrom("Écrans");
            long longueur = (long) strlen.invokeExact(texte);
            IO.println("Longueur en C : " + longueur);
            IO.println("Longueur en Java : " + "Écrans".length());
        }
    }
}

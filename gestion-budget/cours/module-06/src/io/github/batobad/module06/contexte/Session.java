package io.github.batobad.module06.contexte;

public class Session {

    public static final ScopedValue<String> UTILISATEUR = ScopedValue.newInstance();

    private Session() {
    }
}

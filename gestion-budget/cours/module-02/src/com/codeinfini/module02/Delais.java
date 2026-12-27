package com.codeinfini.module02;

import com.codeinfini.module02.modele.Priorite;

public class Delais {

    void main() {
        IO.println(delaiEnJours(Priorite.URGENTE));
    }

    int delaiEnJours(Priorite priorite) {
        return switch (priorite) {
            case BASSE -> 30;
            case NORMALE -> 10;
            case URGENTE -> 1;
        };
    }
}

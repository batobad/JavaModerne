package io.github.batobad.module07;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class AppelAvant {

    public static void main(String[] args) throws IOException {
        URL adresse = URI.create("http://localhost:8000/USD.txt").toURL();
        HttpURLConnection connexion = (HttpURLConnection) adresse.openConnection();
        connexion.setConnectTimeout(5000);
        connexion.setReadTimeout(5000);
        try (BufferedReader lecteur = new BufferedReader(
                new InputStreamReader(connexion.getInputStream(), StandardCharsets.UTF_8))) {
            System.out.println("Taux USD : " + lecteur.readLine());
        } finally {
            connexion.disconnect();
        }
    }
}

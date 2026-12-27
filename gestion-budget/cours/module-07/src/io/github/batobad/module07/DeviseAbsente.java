package io.github.batobad.module07;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class DeviseAbsente {

    void main() throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest demande = HttpRequest.newBuilder(URI.create("http://localhost:8000/JPY.txt"))
                    .timeout(Duration.ofSeconds(5))
                    .build();

            HttpResponse<String> reponse = client.send(demande, HttpResponse.BodyHandlers.ofString());

            if (reponse.statusCode() == 200) {
                IO.println("Taux JPY : " + reponse.body().strip());
            } else {
                IO.println("Taux JPY introuvable, code " + reponse.statusCode());
            }
        }
    }
}

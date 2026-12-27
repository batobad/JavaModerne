package io.github.batobad.module07;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class PremierAppel {

    void main() throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest demande = HttpRequest.newBuilder(URI.create("http://localhost:8000/USD.txt"))
                    .timeout(Duration.ofSeconds(5))
                    .build();

            HttpResponse<String> reponse = client.send(demande, HttpResponse.BodyHandlers.ofString());

            IO.println("Code : " + reponse.statusCode());
            IO.println("Taux USD : " + reponse.body().strip());
        }
    }
}

package io.github.batobad.module07;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class AppelsAsynchrones {

    void main() {
        try (HttpClient client = HttpClient.newHttpClient()) {
            List<CompletableFuture<String>> appels = Stream.of("USD", "GBP", "EUR")
                    .map(devise -> demander(client, devise))
                    .toList();

            IO.println("Les demandes sont parties");

            for (CompletableFuture<String> appel : appels) {
                IO.println(appel.join());
            }
        }
    }

    CompletableFuture<String> demander(HttpClient client, String devise) {
        HttpRequest demande = HttpRequest.newBuilder(URI.create("http://localhost:8000/" + devise + ".txt"))
                .timeout(Duration.ofSeconds(5))
                .build();
        return client.sendAsync(demande, HttpResponse.BodyHandlers.ofString())
                .thenApply(reponse -> devise + " : " + reponse.body().strip());
    }
}

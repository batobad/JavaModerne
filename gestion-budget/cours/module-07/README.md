# Module 7 : l'API du quotidien

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- nettoyer un texte avec les nouvelles méthodes de `String` ;
- lire et écrire un fichier en une ligne ;
- éviter les accents abîmés ;
- appeler un service web avec `HttpClient` ;
- lancer un petit serveur web pour vos tests ;
- tirer des nombres au hasard, et refaire le même tirage ;
- afficher un montant dans la devise de chaque lecteur.

**Avant de commencer :** faites le [module 6](../module-06/README.md).

Tout le code est dans [le dossier src](src/io/github/batobad/module07) :

```text
cours/module-07
├── src/io/github/batobad/module07
│   ├── Textes.java, PremierAppel.java, etc.   les programmes
│   └── modele
│       └── Monnaie.java                       une devise et son taux
└── taux
    └── USD.txt, GBP.txt, etc.                 un taux de change par fichier
```

## 1. Le problème de départ

En Java 8, des tâches très courantes demandent beaucoup de code. Voici comment lire tout un fichier texte :

```java
byte[] octets = Files.readAllBytes(Paths.get("depenses.txt"));
String contenu = new String(octets, StandardCharsets.UTF_8);
```

Depuis Java 11, une ligne suffit :

```java
String contenu = Files.readString(Path.of("depenses.txt"));
```

Ce module présente ces raccourcis. Aucun n'est difficile, et vous les utiliserez tous les jours.

## 2. Nettoyer un texte (Java 11)

**Le programme : `Textes.java`**

```java
package io.github.batobad.module07;

public class Textes {

    void main() {
        String saisie = """
                  Ordinateurs

                  Salon
                Écrans
                """;

        IO.println("Ligne vide ? " + "   ".isBlank());
        IO.println("Nettoyé : [" + "  Salon  ".strip() + "]");
        IO.println("=".repeat(20));

        saisie.lines()
                .filter(ligne -> !ligne.isBlank())
                .map(String::strip)
                .forEach(IO::println);
    }
}
```

Il n'y a pas d'import : `String` fait partie de `java.lang`, que Java importe toujours.

| Méthode | Rôle | Avant |
| --- | --- | --- |
| `isBlank()` | Vrai si le texte est vide ou ne contient que des espaces | `trim().isEmpty()` |
| `strip()` | Enlève les espaces au début et à la fin | `trim()` |
| `lines()` | Donne un stream avec une ligne par élément | `split("\n")` |
| `repeat(n)` | Répète le texte `n` fois | Une boucle |

Dans le programme, `lines()` découpe la saisie, `filter` enlève les lignes vides, puis `strip` nettoie chaque ligne. `filter`, `map` et `forEach` sont expliqués dans le [module 0](../module-00/README.md) et le module 5.

Toutes les commandes se lancent depuis le dossier `gestion-budget` :

```bash
java cours/module-07/src/io/github/batobad/module07/Textes.java
```

```text
Ligne vide ? true
Nettoyé : [Salon]
====================
Ordinateurs
Salon
Écrans
```

**`strip` ou `trim` ?** Préférez `strip`. Il connaît plus de sortes d'espaces que `trim`. Attention, aucun des deux n'enlève l'espace insécable, fréquente dans les textes copiés depuis une page web ou un tableur.

**Rappel :** un `String` ne change jamais. `texte.strip()` renvoie un nouveau texte. Il faut donc garder le résultat dans une variable.

## 3. Lire et écrire un fichier (Java 11)

**Le programme : `Fichiers.java`**

```java
package io.github.batobad.module07;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Fichiers {

    void main() throws IOException {
        Path fichier = Files.createTempFile("depenses", ".txt");

        Files.writeString(fichier, "Ordinateurs;4800\nÉcrans;1500\n");
        String contenu = Files.readString(fichier);
        IO.print(contenu);
        IO.println("Nombre de lignes : " + contenu.lines().count());

        Files.delete(fichier);
    }
}
```

- `Path` représente le chemin d'un fichier. `Path.of("depenses.txt")` crée un chemin. Avant Java 11, on écrivait `Paths.get`.
- `Files.createTempFile` crée un fichier temporaire, pratique pour un essai.
- `writeString` écrit tout le texte. Si le fichier existe, son contenu est remplacé.
- `readString` lit tout le fichier.
- `throws IOException` est nécessaire, car lire ou écrire un fichier peut échouer.

```bash
java cours/module-07/src/io/github/batobad/module07/Fichiers.java
```

```text
Ordinateurs;4800
Écrans;1500
Nombre de lignes : 2
```

> [!IMPORTANT]
> `readString` met tout le fichier en mémoire. Pour un très gros fichier, lisez-le ligne par ligne avec `Files.lines`, dans un `try` avec parenthèses pour qu'il soit refermé.

Pour ajouter à la fin d'un fichier au lieu de le remplacer, on donne une option : `Files.writeString(fichier, texte, StandardOpenOption.APPEND)`. `StandardOpenOption` vient de `java.nio.file`.

`Files.mismatch(a, b)`, depuis Java 12, compare deux fichiers. Il renvoie `-1` s'ils sont identiques, sinon la position de la première différence.

## 4. L'encodage : UTF-8 par défaut (Java 18)

Un fichier ne contient que des nombres. L'**encodage** dit quel nombre correspond à quel caractère. Si l'on écrit avec un encodage et que l'on lit avec un autre, les accents sont abîmés.

Avant Java 18, certaines classes, comme `FileReader`, utilisaient l'encodage du système. Un programme pouvait donc marcher sous Linux et abîmer les accents sous Windows. Depuis Java 18, l'encodage par défaut est UTF-8 partout.

**Le programme : `Encodage.java`**

```java
package io.github.batobad.module07;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Encodage {

    void main() throws IOException {
        IO.println("Encodage par défaut : " + Charset.defaultCharset());

        Path fichier = Files.createTempFile("materiel", ".txt");
        Files.writeString(fichier, "Matériel");

        IO.println("Bon encodage : " + Files.readString(fichier));
        IO.println("Mauvais encodage : " + Files.readString(fichier, StandardCharsets.ISO_8859_1));

        Files.delete(fichier);
    }
}
```

```bash
java cours/module-07/src/io/github/batobad/module07/Encodage.java
```

```text
Encodage par défaut : UTF-8
Bon encodage : Matériel
Mauvais encodage : MatÃ©riel
```

Si vous voyez un jour `Ã©` à la place de `é`, vous savez maintenant d'où vient le problème : un texte en UTF-8 a été lu avec un autre encodage.

**Deux précisions :**

- `Files.readString` et `Files.writeString` utilisaient déjà UTF-8 avant Java 18.
- L'affichage dans le terminal suit toujours les réglages du terminal. Si les accents sont faux à l'écran sous Windows, tapez d'abord `chcp 65001` dans le terminal. Voir [Sous Windows](../../README.md#sous-windows).

## 5. Un petit serveur web pour les tests (Java 18)

Pour essayer un appel HTTP, il faut un serveur qui répond. Le JDK en contient un : `jwebserver`. Il donne accès aux fichiers d'un dossier.

Le dossier [taux](taux) contient un fichier par devise. Ouvrez un **deuxième terminal** dans `gestion-budget`, et lancez :

```bash
jwebserver -d "$PWD/cours/module-07/taux" -p 8000
```

- `-d` donne le dossier à servir. Il faut un chemin complet, d'où `$PWD`, qui est le dossier courant. Cette commande marche sous Linux, macOS et dans PowerShell.
- `-p` donne le port, c'est-à-dire le numéro de porte du serveur sur votre machine.

Ouvrez `http://localhost:8000/USD.txt` dans un navigateur : vous voyez `0.90`. `localhost` désigne votre propre machine.

**Laissez ce terminal ouvert pour les parties 6 à 8.** Pour arrêter le serveur, tapez `Ctrl + C`.

> [!IMPORTANT]
> `jwebserver` sert aux essais, jamais à un vrai site. Il ne gère ni HTTPS ni les utilisateurs.

## 6. Appeler un service web (Java 11)

### Avant : `HttpURLConnection`

**Le programme : `AppelAvant.java`**

```java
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
```

Cette classe date de Java 1.1. Il faut convertir son type, lire la réponse ligne par ligne et fermer la connexion.

```bash
java cours/module-07/src/io/github/batobad/module07/AppelAvant.java
```

```text
Taux USD : 0.90
```

### Maintenant : `HttpClient`

**Le programme : `PremierAppel.java`**

```java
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
```

Les classes viennent de `java.net.http`. L'appel se fait en trois temps :

1. **Le client**, `HttpClient`, envoie les demandes. On en crée un seul et on le réutilise. Depuis Java 21, il se ferme avec `try`.
2. **La demande**, `HttpRequest`, contient l'adresse. `timeout` fixe l'attente maximale, ici 5 secondes. Sans cette ligne, le programme peut attendre sans fin.
3. **La réponse**, `HttpResponse`, contient un code et un corps. `BodyHandlers.ofString()` demande de recevoir le corps sous forme de texte.

`send` attend la réponse. Il peut lancer une `IOException` si le réseau échoue, ou une `InterruptedException` si l'attente est interrompue.

```bash
java cours/module-07/src/io/github/batobad/module07/PremierAppel.java
```

```text
Code : 200
Taux USD : 0.90
```

`strip()` enlève le retour à la ligne qui se trouve à la fin du fichier.

**Erreur fréquente :** une `ConnectException` signifie en général que le serveur n'est pas lancé. Vérifiez le deuxième terminal.

## 7. Vérifier le code de la réponse

Il n'y a pas de fichier `JPY.txt`. Que se passe-t-il ?

**Le programme : `DeviseAbsente.java`**

```java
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
```

```bash
java cours/module-07/src/io/github/batobad/module07/DeviseAbsente.java
```

```text
Taux JPY introuvable, code 404
```

> [!IMPORTANT]
> `HttpClient` ne lance **pas** d'exception pour un code 404 ou 500. Le serveur a répondu, donc l'appel a réussi. C'est à vous de vérifier `statusCode()`.

| Code | Sens |
| --- | --- |
| 200 | Tout va bien |
| 404 | L'adresse n'existe pas |
| 500 | Le serveur a rencontré une erreur |

## 8. Ne pas attendre : `sendAsync`

`sendAsync` envoie la demande et rend la main tout de suite. Il renvoie un `CompletableFuture` : une réponse qui arrivera plus tard.

**Le programme : `AppelsAsynchrones.java`**

```java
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
```

- `thenApply` dit quoi faire de la réponse quand elle arrivera.
- `toList()` lance les trois demandes avant d'en attendre une seule.
- `join()` attend le résultat.

```bash
java cours/module-07/src/io/github/batobad/module07/AppelsAsynchrones.java
```

```text
Les demandes sont parties
USD : 0.90
GBP : 1.20
EUR : 1
```

**Lequel choisir ?** Pour un code plus simple à lire, utilisez `send` dans un thread virtuel, comme dans le [module 6](../module-06/README.md). `sendAsync` reste utile si votre code utilise déjà `CompletableFuture`.

## 9. Tirer au hasard (Java 17)

Avant, on utilisait surtout `Random`. Java 17 ajoute `RandomGenerator`, une interface commune à tous les générateurs.

**Le programme : `Hasard.java`**

```java
package io.github.batobad.module07;

import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;

public class Hasard {

    void main() {
        RandomGenerator hasard = RandomGenerator.getDefault();
        int montant = hasard.nextInt(100, 5000);
        IO.println("Montant entre 100 et 4999 ? " + (montant >= 100 && montant < 5000));

        RandomGenerator premier = RandomGeneratorFactory.of("L64X128MixRandom").create(42);
        RandomGenerator second = RandomGeneratorFactory.of("L64X128MixRandom").create(42);
        IO.println("Même graine, même nombre ? " + (premier.nextInt(100, 5000) == second.nextInt(100, 5000)));
    }
}
```

- `getDefault()` donne un bon générateur pour un usage courant.
- `nextInt(100, 5000)` tire un nombre à partir de 100 et strictement inférieur à 5000.
- `RandomGeneratorFactory.of(...)` choisit un algorithme par son nom.
- `create(42)` fixe la **graine**, le point de départ du tirage. Avec la même graine et le même algorithme, on obtient toujours les mêmes nombres. C'est utile pour refaire un test à l'identique.

```bash
java cours/module-07/src/io/github/batobad/module07/Hasard.java
```

```text
Montant entre 100 et 4999 ? true
Même graine, même nombre ? true
```

> [!IMPORTANT]
> N'utilisez pas ces générateurs pour un mot de passe ou un code secret : on peut deviner la suite. Utilisez `SecureRandom`, du package `java.security`.

## 10. Afficher un montant dans la devise du lecteur

`NumberFormat`, `Currency` et `Locale` existent depuis longtemps. Deux nouveautés les rendent plus pratiques : `Locale.of` (Java 19) et l'écriture courte des nombres (Java 12).

Le [module 0](../module-00/README.md) montre déjà le même budget en plusieurs devises, en Java 8. Voici la version moderne, avec un record.

**Fichier 1, la devise : `modele/Monnaie.java`**

```java
package io.github.batobad.module07.modele;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

public record Monnaie(Currency devise, BigDecimal valeurDUnEuro, Locale pays) {

    public String formater(BigDecimal euros) {
        int decimales = devise.getDefaultFractionDigits();
        BigDecimal montant = euros.multiply(valeurDUnEuro).setScale(decimales, RoundingMode.HALF_UP);

        NumberFormat format = NumberFormat.getCurrencyInstance(pays);
        format.setCurrency(devise);
        format.setMinimumFractionDigits(decimales);
        format.setMaximumFractionDigits(decimales);
        return format.format(montant);
    }
}
```

**Fichier 2, le programme : `Montants.java`**

```java
package io.github.batobad.module07;

import io.github.batobad.module07.modele.Monnaie;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

public class Montants {

    void main() {
        BigDecimal budget = new BigDecimal("12000");

        List<Monnaie> monnaies = List.of(
                new Monnaie(Currency.getInstance("EUR"), new BigDecimal("1"), Locale.of("fr", "FR")),
                new Monnaie(Currency.getInstance("XOF"), new BigDecimal("655.957"), Locale.of("fr", "SN")),
                new Monnaie(Currency.getInstance("USD"), new BigDecimal("1.11"), Locale.of("en", "US")));

        for (Monnaie monnaie : monnaies) {
            IO.println(monnaie.pays().getDisplayCountry(Locale.FRENCH) + " : " + monnaie.formater(budget));
        }

        NumberFormat court = NumberFormat.getCompactNumberInstance(Locale.FRENCH, NumberFormat.Style.LONG);
        court.setMaximumFractionDigits(1);
        IO.println("Version courte : " + court.format(7_871_484));
    }
}
```

- `Locale.of("fr", "SN")` remplace `new Locale("fr", "SN")`, déconseillé depuis Java 19.
- `getCompactNumberInstance` écrit un grand nombre en version courte, pratique pour un titre ou un graphique.

```bash
java cours/module-07/src/io/github/batobad/module07/Montants.java
```

```text
France : 12 000,00 €
Sénégal : 7 871 484 F CFA
États-Unis : $13,320.00
Version courte : 7,9 millions
```

> [!IMPORTANT]
> `setCurrency` change le symbole, mais **pas** le nombre de décimales. Sans les deux lignes `setMinimumFractionDigits` et `setMaximumFractionDigits`, un montant en francs CFA peut s'afficher avec des centimes, qui n'existent pas dans cette devise.

**Deux autres pièges :**

- `NumberFormat` écrit des espaces insécables. Dans un test, `"12 000,00 €"` tapé au clavier peut donc être différent du résultat, même s'il a l'air identique.
- Calculez dans une seule devise, puis convertissez à la fin. Si l'on additionne des montants déjà arrondis, le total peut différer d'une unité.

Dans l'application de budget, la devise est aussi un paramètre. Après `mvn verify`, essayez :

```bash
java -cp budget-moderne/target/classes io.github.batobad.budget.Application XOF
```

## 11. À vous de jouer

Les exercices 2 et 3 se font dans `budget-java8`, réglé sur Java 25 depuis le module 1.

### Exercice 1 : nettoyer une saisie

Créez une classe `Nettoyage` dans le package `io.github.batobad.module07`, à côté des autres programmes. Partez de ce texte :

```java
String saisie = "  informatique \n\n commercial\n   \nrh  ";
```

Affichez chaque département en majuscules, sans espace autour et sans ligne vide. Affichez ensuite une ligne de 12 tirets.

<details>
<summary>Solution</summary>

```java
package io.github.batobad.module07;

public class Nettoyage {

    void main() {
        String saisie = "  informatique \n\n commercial\n   \nrh  ";

        saisie.lines()
                .filter(ligne -> !ligne.isBlank())
                .map(ligne -> ligne.strip().toUpperCase())
                .forEach(IO::println);
        IO.println("-".repeat(12));
    }
}
```

</details>

### Exercice 2 : enregistrer le rapport

1. Dans `LecteurDepenses`, remplacez `ligne.trim().isEmpty()` par `ligne.isBlank()`.
2. Dans `Application`, enregistrez le JSON du département Informatique dans un fichier `rapport.json`, en plus de l'afficher.

<details>
<summary>Solution de la partie 2</summary>

Ajoutez les imports `java.nio.file.Files` et `java.nio.file.Path`. Remplacez ensuite la dernière instruction de la méthode `main` par :

```java
String json = rapports.enJson("Informatique",
        monnaie.convertir(totaux.get("Informatique")), monnaie.convertir(budgets.get("Informatique")));
System.out.print(json);
Files.writeString(Path.of("rapport.json"), json);
```

Si vous avez déjà remplacé `System.out.print` par `IO.print`, gardez votre version.

</details>

### Exercice 3 : de vrais appels pour les taux

L'application utilise `TauxSimules`, qui fait semblant d'appeler un service. Remplacez-le par de vrais appels HTTP.

1. Créez la classe `TauxHttp` dans le package `io.github.batobad.budget`. Elle implémente `ServiceTaux`.
2. Pour la devise `USD`, elle lit `http://localhost:8000/USD.txt`.
3. Si le code n'est pas 200, elle lance une `IllegalArgumentException`.
4. Dans `Application`, remplacez `new TauxSimules(100)` par `new TauxHttp("http://localhost:8000/")`.

Lancez `jwebserver` comme dans la partie 5, puis :

```bash
mvn verify
java -cp budget-java8/target/classes io.github.batobad.budget.Application
```

Les totaux doivent être les mêmes qu'avant, car les taux sont identiques. Essayez aussi en francs CFA, en ajoutant `XOF` à la fin de la commande `java`.

<details>
<summary>Indice</summary>

`tauxVersEuro` ne déclare aucune exception. Il faut donc attraper `IOException` et `InterruptedException`. Regardez comment `TauxSimules` traite l'interruption.

</details>

<details>
<summary>Solution</summary>

```java
package io.github.batobad.budget;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Lit les taux sur un serveur web, avec un fichier par devise. */
public class TauxHttp implements ServiceTaux {

    private final HttpClient client = HttpClient.newHttpClient();
    private final String adresse;

    public TauxHttp(String adresse) {
        this.adresse = adresse;
    }

    @Override
    public BigDecimal tauxVersEuro(String devise) {
        HttpRequest demande = HttpRequest.newBuilder(URI.create(adresse + devise + ".txt"))
                .timeout(Duration.ofSeconds(5))
                .build();
        try {
            HttpResponse<String> reponse = client.send(demande, HttpResponse.BodyHandlers.ofString());
            if (reponse.statusCode() != 200) {
                throw new IllegalArgumentException(
                        "Taux introuvable pour " + devise + ", code " + reponse.statusCode());
            }
            return new BigDecimal(reponse.body().strip());
        } catch (IOException e) {
            throw new IllegalStateException("Service de taux injoignable", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Appel interrompu", e);
        }
    }
}
```

Le client est créé une seule fois, puis réutilisé pour toutes les dépenses. L'application n'a presque pas changé, car `Convertisseur` ne connaît que l'interface `ServiceTaux`.

Dans `budget-moderne`, il faudrait aussi ajouter `requires java.net.http;` au fichier `module-info.java`. Le [module 8](../module-08/README.md) explique pourquoi.

</details>

## 12. Vérifier ses acquis

1. Quelle est la différence entre `isEmpty` et `isBlank` ?
2. Pourquoi ne pas lire un très gros fichier avec `readString` ?
3. Que signifie `Ã©` à la place de `é` ?
4. `HttpClient` lance-t-il une exception pour un code 404 ?
5. À quoi sert `timeout` ?
6. Quel générateur choisir pour créer un mot de passe ?
7. `setCurrency` adapte-t-il le nombre de décimales ?

<details>
<summary>Réponses</summary>

1. `isEmpty` est vrai seulement pour un texte sans aucun caractère. `isBlank` est vrai aussi s'il ne contient que des espaces.
2. Tout le fichier serait mis en mémoire.
3. Un texte en UTF-8 a été lu avec un autre encodage.
4. Non. Il faut vérifier `statusCode()`.
5. À limiter l'attente si le serveur ne répond pas.
6. `SecureRandom`.
7. Non. Il faut le régler soi-même, par exemple à 0 pour le franc CFA.

</details>

## Pour aller plus loin

- [JEP 321 : client HTTP](https://openjdk.org/jeps/321)
- [JEP 400 : UTF-8 par défaut](https://openjdk.org/jeps/400)
- [JEP 408 : serveur web simple](https://openjdk.org/jeps/408)
- [JEP 356 : générateurs aléatoires](https://openjdk.org/jeps/356)

**Module suivant :** [modules et livraison](../module-08/README.md)

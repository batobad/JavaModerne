# Module 6 : concurrence moderne

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- expliquer ce qu'est un thread, et pourquoi en utiliser plusieurs ;
- lancer des tâches en parallèle avec des threads virtuels ;
- éviter les erreurs courantes ;
- partager une information avec une `ScopedValue` ;
- reconnaître la concurrence structurée, encore en preview dans Java 25.

**Avant de commencer :** faites le [module 5](../module-05/README.md).

Tout le code est dans [le dossier src](src/io/github/batobad/module06) :

```text
io/github/batobad/module06
├── PremierThread.java, Conversion.java, etc.   les programmes
├── contexte
│   └── Session.java                            l'utilisateur connecté
└── service
    ├── ServiceTaux.java                        un faux service de taux de change
    └── Journal.java                            écrit les actions
```

## 1. Le problème de départ

L'application demande un taux de change à un service sur Internet. Chaque réponse prend 100 millisecondes. Pour 100 dépenses, l'une après l'autre, il faut 10 secondes. Pourtant, le programme ne calcule presque rien : il attend.

Un **thread** est un fil d'exécution : une suite d'instructions que Java exécute. Avec plusieurs threads, plusieurs appels attendent en même temps.

Un thread classique occupe un thread du système, qui coûte de la mémoire. On en crée donc peu, et on les partage dans un groupe appelé pool. Avec un pool de 4 threads, au plus 4 appels avancent en même temps. Les autres font la queue.

### Rappel des outils existants

| Outil | Depuis | Rôle |
| --- | --- | --- |
| `Thread` | Java 1 | Un fil d'exécution |
| `ExecutorService` | Java 5 | Reçoit des tâches et les confie à des threads |
| `Future` | Java 5 | Le résultat d'une tâche, disponible plus tard |
| `CompletableFuture` | Java 8 | Enchaîne des tâches sans attendre, avec un code plus difficile à lire |

## 2. Créer un thread virtuel (Java 21)

Un **thread virtuel** est un thread très léger, géré par Java. Quand il attend une réponse, il libère le thread du système, qui peut servir à un autre. On peut donc en créer des milliers.

**Le programme : `PremierThread.java`**

```java
package io.github.batobad.module06;

public class PremierThread {

    void main() throws InterruptedException {
        Thread thread = Thread.ofVirtual().start(
                () -> IO.println("Virtuel : " + Thread.currentThread().isVirtual()));
        thread.join();

        IO.println("Programme principal terminé");
    }
}
```

- `Thread.ofVirtual().start(...)` crée le thread et le démarre.
- `thread.join()` attend qu'il ait fini. Sans cette ligne, le programme pourrait s'arrêter avant lui.
- `InterruptedException` signale que l'attente a été interrompue. Java oblige à la prévoir, d'où le `throws`.

Depuis le dossier `gestion-budget` :

```bash
java cours/module-06/src/io/github/batobad/module06/PremierThread.java
```

```text
Virtuel : true
Programme principal terminé
```

## 3. Lancer plusieurs tâches et lire leurs résultats

En pratique, on crée rarement les threads à la main. On donne des tâches à un `ExecutorService`, qui crée un thread virtuel pour chacune.

**Fichier 1, le service : `service/ServiceTaux.java`**

```java
package io.github.batobad.module06.service;

import java.time.Duration;

public class ServiceTaux {

    public double tauxVersEuro(String devise) throws InterruptedException {
        Thread.sleep(Duration.ofMillis(100));
        return switch (devise) {
            case "EUR" -> 1.0;
            case "USD" -> 0.9;
            case "GBP" -> 1.2;
            default -> throw new IllegalArgumentException("Devise inconnue : " + devise);
        };
    }
}
```

`Thread.sleep` imite l'attente du réseau. Les taux sont fictifs.

**Fichier 2, le programme : `Conversion.java`**

```java
package io.github.batobad.module06;

import io.github.batobad.module06.service.ServiceTaux;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Conversion {

    private final ServiceTaux service = new ServiceTaux();

    void main() throws InterruptedException, ExecutionException {
        try (ExecutorService executeur = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<Double> dollar = executeur.submit(() -> service.tauxVersEuro("USD"));
            Future<Double> livre = executeur.submit(() -> service.tauxVersEuro("GBP"));

            IO.println("Dollar : " + dollar.get());
            IO.println("Livre : " + livre.get());
        }
    }
}
```

Ligne par ligne :

- `newVirtualThreadPerTaskExecutor()` crée un thread virtuel par tâche.
- `submit(...)` lance la tâche et répond tout de suite avec un `Future`.
- `dollar.get()` attend le résultat et le donne.
- Le `try` avec parenthèses ferme l'exécuteur à la fin. Il attend d'abord que toutes les tâches soient terminées.

Depuis le dossier `gestion-budget` :

```bash
java cours/module-06/src/io/github/batobad/module06/Conversion.java
```

```text
Dollar : 0.9
Livre : 1.2
```

Les deux appels attendent en même temps. Le tout prend environ 100 millisecondes, et non 200.

## 4. Comparer un pool classique et les threads virtuels

**Le programme : `Comparaison.java`**

```java
package io.github.batobad.module06;

import io.github.batobad.module06.service.ServiceTaux;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Comparaison {

    private static final int NOMBRE_APPELS = 100;

    private final ServiceTaux service = new ServiceTaux();

    void main() {
        IO.println("4 threads classiques : " + mesurer(Executors.newFixedThreadPool(4)) + " ms");
        IO.println("Threads virtuels : " + mesurer(Executors.newVirtualThreadPerTaskExecutor()) + " ms");
    }

    long mesurer(ExecutorService executeur) {
        Instant debut = Instant.now();
        try (executeur) {
            for (int i = 0; i < NOMBRE_APPELS; i++) {
                executeur.submit(() -> service.tauxVersEuro("USD"));
            }
        }
        return Duration.between(debut, Instant.now()).toMillis();
    }
}
```

Depuis le dossier `gestion-budget` :

```bash
java cours/module-06/src/io/github/batobad/module06/Comparaison.java
```

Voici un résultat obtenu avec Java 25. Vos durées seront un peu différentes :

```text
4 threads classiques : 2507 ms
Threads virtuels : 105 ms
```

Avec 4 threads, les 100 appels passent par groupes de 4, donc 25 fois 100 millisecondes. Avec les threads virtuels, ils attendent tous ensemble.

> [!IMPORTANT]
> **Les threads virtuels ne rendent pas les calculs plus rapides.** Ils aident quand le programme attend : réseau, base de données, fichiers. Pour un long calcul, le nombre de processeurs reste la limite.

## 5. Les règles à connaître

### Un thread virtuel par tâche, sans pool

Un pool sert à économiser des threads coûteux. Un thread virtuel ne coûte presque rien : créez-en un par tâche, et ne le réutilisez pas.

### Protéger un service fragile

Mille threads virtuels peuvent envoyer mille demandes en même temps. Si le service en face n'en supporte que cinq, il faut une limite. Un `Semaphore` joue ce rôle : il distribue un nombre fixe de places.

**Le programme : `Limite.java`**

```java
package io.github.batobad.module06;

import io.github.batobad.module06.service.ServiceTaux;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class Limite {

    private final ServiceTaux service = new ServiceTaux();
    private final Semaphore places = new Semaphore(5);
    private final AtomicInteger appelsTermines = new AtomicInteger();

    void main() {
        try (ExecutorService executeur = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 20; i++) {
                executeur.submit(this::appeler);
            }
        }
        IO.println("Appels terminés : " + appelsTermines.get());
    }

    double appeler() throws InterruptedException {
        places.acquire();
        try {
            double taux = service.tauxVersEuro("USD");
            appelsTermines.incrementAndGet();
            return taux;
        } finally {
            places.release();
        }
    }
}
```

- `places.acquire()` prend une place, ou attend qu'une place se libère.
- `places.release()` rend la place. Il est dans `finally`, donc la place est rendue même en cas d'erreur.

Depuis le dossier `gestion-budget` :

```bash
java cours/module-06/src/io/github/batobad/module06/Limite.java
```

```text
Appels terminés : 20
```

### Ne pas modifier une variable partagée

Si deux threads exécutent `compteur++` en même temps, une addition peut se perdre. C'est pourquoi `Limite` utilise un `AtomicInteger`, conçu pour être modifié par plusieurs threads.

Le plus simple reste de ne rien partager : chaque tâche renvoie son résultat, comme dans `Conversion`. Les records des modules précédents aident aussi, car ils ne changent pas.

### `synchronized` : ce qui change entre Java 21 et Java 24

Le mot-clé `synchronized` empêche deux threads d'exécuter le même code en même temps. En Java 21, un thread virtuel qui attendait dans un bloc `synchronized` ne libérait pas le thread du système. Cela pouvait bloquer une application chargée.

Depuis Java 24, ce défaut est corrigé. Il reste quelques cas rares, par exemple avec du code natif.

**Pour les professionnels :** c'est une bonne raison de passer directement de Java 21 à Java 25 si vous utilisez les threads virtuels, surtout avec d'anciennes bibliothèques.

## 6. Partager une information avec `ScopedValue` (Java 25)

Beaucoup de méthodes ont besoin de connaître l'utilisateur connecté. Le passer en paramètre partout est lourd. Avant, on utilisait `ThreadLocal`, mais sa valeur peut changer à tout moment, et on oublie facilement de l'effacer.

Une `ScopedValue` donne une valeur pour la durée d'une action, et seulement pour elle.

**Fichier 1, l'information partagée : `contexte/Session.java`**

```java
package io.github.batobad.module06.contexte;

public class Session {

    public static final ScopedValue<String> UTILISATEUR = ScopedValue.newInstance();

    private Session() {
    }
}
```

**Fichier 2, le service : `service/Journal.java`**

```java
package io.github.batobad.module06.service;

import io.github.batobad.module06.contexte.Session;

public class Journal {

    public void ecrire(String action) {
        IO.println(Session.UTILISATEUR.orElse("inconnu") + " : " + action);
    }
}
```

**Fichier 3, le programme : `Contexte.java`**

```java
package io.github.batobad.module06;

import io.github.batobad.module06.contexte.Session;
import io.github.batobad.module06.service.Journal;

public class Contexte {

    private final Journal journal = new Journal();

    void main() {
        ScopedValue.where(Session.UTILISATEUR, "Awa").run(() -> validerBudget());
        ScopedValue.where(Session.UTILISATEUR, "Luc").run(() -> validerBudget());
        validerBudget();
    }

    void validerBudget() {
        journal.ecrire("budget validé");
    }
}
```

- `ScopedValue.where(Session.UTILISATEUR, "Awa")` choisit la valeur.
- `.run(...)` exécute l'action. Toutes les méthodes appelées pendant ce temps voient « Awa ».
- Après l'action, la valeur disparaît d'elle-même. Le dernier appel affiche donc « inconnu ».

Depuis le dossier `gestion-budget` :

```bash
java cours/module-06/src/io/github/batobad/module06/Contexte.java
```

```text
Awa : budget validé
Luc : budget validé
inconnu : budget validé
```

**Attention :** les tâches données à un `ExecutorService` ne voient pas cette valeur. Celles de la concurrence structurée, à la section suivante, la voient.

## 7. À découvrir : la concurrence structurée (preview)

*Cette partie est plus avancée. Les débutants peuvent la garder pour plus tard.*

Avec un `ExecutorService`, si une tâche échoue, les autres continuent pour rien. La concurrence structurée traite un groupe de tâches comme une seule : si l'une échoue, les autres sont annulées.

**Le programme : `Groupe.java`**

```java
package io.github.batobad.module06;

import io.github.batobad.module06.service.ServiceTaux;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Subtask;

public class Groupe {

    private final ServiceTaux service = new ServiceTaux();

    void main() throws InterruptedException {
        comparer("USD", "GBP");
        comparer("USD", "XYZ");
    }

    void comparer(String premiere, String seconde) throws InterruptedException {
        try (var groupe = StructuredTaskScope.open()) {
            Subtask<Double> a = groupe.fork(() -> service.tauxVersEuro(premiere));
            Subtask<Double> b = groupe.fork(() -> service.tauxVersEuro(seconde));

            groupe.join();
            IO.println(premiere + " : " + a.get() + ", " + seconde + " : " + b.get());
        } catch (StructuredTaskScope.FailedException e) {
            IO.println("Échec : " + e.getCause().getMessage());
        }
    }
}
```

- `StructuredTaskScope.open()` ouvre un groupe.
- `fork(...)` lance une tâche dans son propre thread virtuel.
- `join()` attend tout le groupe. Si une tâche échoue, il lance une `FailedException`.

Comme c'est une preview, il faut l'activer. Depuis le dossier `gestion-budget` :

```bash
java --enable-preview cours/module-06/src/io/github/batobad/module06/Groupe.java
```

```text
USD : 0.9, GBP : 1.2
Échec : Devise inconnue : XYZ
```

> [!WARNING]
> Cette API est en cinquième preview dans Java 25 et peut encore changer. Ce code est écrit pour Java 25. Ne l'utilisez pas en production.

## 8. À vous de jouer

Travaillez dans `budget-java8`, avec les exercices des modules précédents terminés. Lancez `mvn verify` depuis `gestion-budget` après chaque exercice.

### Exercice 1 : mesurer avant de changer

Créez la classe `Mesure` dans le package `io.github.batobad.budget`. Elle crée 200 dépenses, les convertit avec `new TauxSimules(100)` et affiche la durée. Compilez avec `mvn verify`, puis lancez :

```bash
java -cp budget-java8/target/classes io.github.batobad.budget.Mesure
```

Notez le résultat. Pourquoi est-il proche de 5 secondes ?

<details>
<summary>Solution</summary>

```java
package io.github.batobad.budget;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Mesure {

    void main() {
        List<Depense> depenses = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            depenses.add(new Achat("D" + i, "Essai", LocalDate.of(2025, 1, 6),
                    "Informatique", new BigDecimal("10"), "TechPro", "USD"));
        }

        Instant debut = Instant.now();
        new Convertisseur(new TauxSimules(100)).enEuros(depenses);
        IO.println("Durée : " + Duration.between(debut, Instant.now()).toMillis() + " ms");
    }
}
```

Le pool contient 4 threads. Les 200 appels passent par groupes de 4, donc 50 fois 100 millisecondes.

</details>

### Exercice 2 : passer aux threads virtuels

Dans `Convertisseur`, remplacez le pool de 4 threads par un thread virtuel par tâche. Utilisez `try` avec parenthèses à la place de `finally`. Relancez `Mesure` et comparez.

Solution : [Convertisseur](../../budget-moderne/src/main/java/io/github/batobad/budget/Convertisseur.java). Cette version renvoie une liste de records `DepenseConvertie` au lieu d'une table, ce qui n'est pas demandé ici.

### Exercice 3 : le demandeur du rapport

1. Dans `Rapports`, ajoutez une `ScopedValue<String>` nommée `DEMANDEUR`.
2. Écrivez une méthode `entete()` qui renvoie « Rapport de budget demandé par » suivi du demandeur, ou de « un inconnu ».
3. Dans `Application`, choisissez le demandeur et affichez l'en-tête.

<details>
<summary>Indice</summary>

`main` peut lancer une `IOException`, que `run` n'accepte pas. Utilisez `call`, dont l'action renvoie une valeur, ici `null`.

</details>

Solution : `entete` dans [Rapports](../../budget-moderne/src/main/java/io/github/batobad/budget/Rapports.java), et [Application](../../budget-moderne/src/main/java/io/github/batobad/budget/Application.java)

## 9. Vérifier ses acquis

1. Dans quel cas les threads virtuels rendent-ils un programme plus rapide ?
2. Faut-il créer un pool de threads virtuels ?
3. Que fait `get()` sur un `Future` ?
4. Comment limiter le nombre d'appels simultanés à un service ?
5. Que devient une `ScopedValue` à la fin de l'action ?

<details>
<summary>Réponses</summary>

1. Quand il passe son temps à attendre : réseau, base de données, fichiers.
2. Non. On crée un thread virtuel par tâche.
3. Il attend la fin de la tâche, puis donne son résultat.
4. Avec un `Semaphore`.
5. Elle disparaît. Il n'y a rien à effacer.

</details>

## Pour aller plus loin

- [JEP 444 : threads virtuels](https://openjdk.org/jeps/444)
- [JEP 491 : `synchronized` et threads virtuels](https://openjdk.org/jeps/491)
- [JEP 506 : Scoped Values](https://openjdk.org/jeps/506)
- [JEP 505 : concurrence structurée, cinquième preview](https://openjdk.org/jeps/505)

**Module suivant :** [l'API du quotidien](../module-07/README.md)

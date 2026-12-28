# Module 9 : performance et observabilité

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- mesurer un programme avant de vouloir l'accélérer ;
- trouver la méthode lente avec JDK Flight Recorder ;
- choisir entre les ramasse-miettes G1 et ZGC ;
- réduire la mémoire utilisée par les petits objets ;
- accélérer le démarrage avec un cache AOT.

**Avant de commencer :** faites le [module 8](../module-08/README.md). Sous Windows, lisez aussi [Sous Windows](../../README.md#sous-windows).

Tout le code est dans [le dossier src](src/io/github/batobad/module09) :

```text
io/github/batobad/module09
├── RapportLent.java, Memoire.java, etc.   les programmes
├── modele
│   └── Depense.java                       une dépense
└── service
    ├── Generateur.java                    crée beaucoup de dépenses
    └── Calcul.java                        une méthode lente, une rapide
```

> [!NOTE]
> Les durées et les tailles de ce module sont des **exemples**. Elles changent selon l'ordinateur, le système et la version de Java. Faites les mesures sur votre machine, puis comparez l'**écart** entre deux résultats, pas les valeurs exactes.

## 1. La règle d'or : mesurer d'abord

« C'est sûrement la base de données. » « Il faut plus de mémoire. » Ces intuitions sont souvent fausses. Avant de changer quoi que ce soit, suivez ces quatre étapes :

1. **Mesurer** le problème, avec un chiffre.
2. **Trouver** la cause avec un outil.
3. **Corriger** une seule chose.
4. **Mesurer** à nouveau.

## 2. Un rapport trop lent

Le programme compte les départements différents parmi 300 000 dépenses.

**Fichier 1, une dépense : `modele/Depense.java`**

```java
package io.github.batobad.module09.modele;

public record Depense(String departement, int montant) {
}
```

**Fichier 2, les données : `service/Generateur.java`**

```java
package io.github.batobad.module09.service;

import io.github.batobad.module09.modele.Depense;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Generateur {

    public static List<Depense> creer(int nombre) {
        Random hasard = new Random(42);
        List<Depense> depenses = new ArrayList<>();
        for (int i = 0; i < nombre; i++) {
            depenses.add(new Depense("Département " + hasard.nextInt(5_000), hasard.nextInt(1, 5_000)));
        }
        return depenses;
    }
}
```

La graine `42` donne toujours les mêmes dépenses. C'est indispensable pour comparer deux mesures. Le [module 7](../module-07/README.md) explique la graine.

**Fichier 3, le calcul : `service/Calcul.java`**

```java
package io.github.batobad.module09.service;

import io.github.batobad.module09.modele.Depense;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Calcul {

    // Lent : contains() parcourt toute la liste à chaque appel.
    public static int compterAvecListe(List<Depense> depenses) {
        List<String> departements = new ArrayList<>();
        for (Depense depense : depenses) {
            if (!departements.contains(depense.departement())) {
                departements.add(depense.departement());
            }
        }
        return departements.size();
    }

    // Rapide : un Set trouve un élément presque directement.
    public static int compterAvecSet(List<Depense> depenses) {
        Set<String> departements = new HashSet<>();
        for (Depense depense : depenses) {
            departements.add(depense.departement());
        }
        return departements.size();
    }
}
```

**Fichier 4, le programme : `RapportLent.java`**

```java
package io.github.batobad.module09;

import io.github.batobad.module09.modele.Depense;
import io.github.batobad.module09.service.Calcul;
import io.github.batobad.module09.service.Generateur;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

public class RapportLent {

    void main() {
        List<Depense> depenses = Generateur.creer(300_000);

        Instant debut = Instant.now();
        int nombre = Calcul.compterAvecListe(depenses);
        Duration duree = Duration.between(debut, Instant.now());

        IO.println("Départements : " + nombre);
        IO.println("Durée : " + duree.toMillis() + " ms");
    }
}
```

Pour mesurer, on compile d'abord. Sinon, l'outil verrait aussi le travail du compilateur. Depuis le dossier `gestion-budget` :

```bash
javac -d target/module-09 -sourcepath cours/module-09/src cours/module-09/src/io/github/batobad/module09/RapportLent.java cours/module-09/src/io/github/batobad/module09/RapportRapide.java cours/module-09/src/io/github/batobad/module09/Memoire.java cours/module-09/src/io/github/batobad/module09/Export.java
```

```bash
java -cp target/module-09 io.github.batobad.module09.RapportLent
```

```text
Départements : 5000
Durée : 1754 ms
```

Presque deux secondes : c'est notre mesure de départ. D'où vient cette lenteur ?

## 3. Trouver la cause : JDK Flight Recorder

**JDK Flight Recorder**, ou JFR, est l'enregistreur du JDK. Il note ce que fait votre programme : méthodes, mémoire, attentes. Il ralentit très peu l'application, donc on peut l'utiliser en production. Il est gratuit depuis Java 11.

**Étape 1 : enregistrer.** La commande est la même sous Windows, Linux et macOS :

```bash
java "-XX:StartFlightRecording:filename=target/rapport.jfr" -cp target/module-09 io.github.batobad.module09.RapportLent
```

**Étape 2 : afficher les méthodes les plus actives.** `jfr view` existe depuis Java 21 :

```bash
jfr view hot-methods target/rapport.jfr
```

```text
Method                                                             Samples Percent
------------------------------------------------------------------ ------- -------
io.github.batobad.module09.service.Calcul.compterAvecListe(List)        53  60.23%
java.util.ArrayList.indexOfRange(Object, int, int)                      34  38.64%
```

JFR regarde le programme à intervalles réguliers et note la méthode en cours. Ici, presque tout le temps passe dans `compterAvecListe` et dans `ArrayList.indexOfRange`, appelée par `contains`.

**La cause est trouvée.** Pour chaque dépense, `contains` parcourt la liste depuis le début. Avec 300 000 dépenses et 5 000 départements, cela fait des centaines de millions de comparaisons.

**Étape 3 : corriger et mesurer.** `RapportRapide` est identique, mais il appelle `compterAvecSet` :

```bash
java -cp target/module-09 io.github.batobad.module09.RapportRapide
```

```text
Départements : 5000
Durée : 17 ms
```

On passe de 1754 à 17 millisecondes, sans changer de machine et sans aucune option.

> [!IMPORTANT]
> Un meilleur algorithme gagne presque toujours plus qu'un réglage de Java. Commencez donc par le code. Les parties suivantes viennent après.

### Les vues utiles

| Commande | Question |
| --- | --- |
| `jfr view hot-methods` | Où passe le temps ? |
| `jfr view allocation-by-class` | Quels objets remplissent la mémoire ? |
| `jfr view gc-pauses` | Combien de temps le programme est-il arrêté ? |
| `jfr summary` | Que contient l'enregistrement ? |

Pour explorer un enregistrement avec des graphiques, installez [JDK Mission Control](https://openjdk.org/projects/jmc/).

### Mesurer une méthode précise (Java 25)

Java 25 peut compter les appels d'une méthode et mesurer leur durée, sans modifier le code :

```bash
java "-XX:StartFlightRecording:filename=target/methode.jfr,method-timing=io.github.batobad.module09.service.Calcul" -cp target/module-09 io.github.batobad.module09.RapportLent
```

```bash
jfr view method-timing target/methode.jfr
```

Vous voyez le nombre d'appels et le temps moyen de chaque méthode de `Calcul`.

## 4. Choisir son ramasse-miettes

Quand un objet ne sert plus, Java libère sa mémoire tout seul. Ce travail revient au **ramasse-miettes**, ou *garbage collector* (GC). Pour une partie de ce travail, il doit arrêter le programme : c'est une **pause**.

**Le programme : `Memoire.java`**

```java
package io.github.batobad.module09;

import io.github.batobad.module09.modele.Depense;
import java.util.ArrayList;
import java.util.List;

public class Memoire {

    void main() {
        List<Depense> depenses = new ArrayList<>();
        for (int i = 0; i < 5_000_000; i++) {
            depenses.add(new Depense("RH", i));
        }

        System.gc();
        Runtime machine = Runtime.getRuntime();
        long octets = machine.totalMemory() - machine.freeMemory();
        IO.println(depenses.size() + " dépenses : " + octets / 1_000_000 + " Mo");
    }
}
```

`System.gc()` demande un nettoyage, pour ne mesurer que la mémoire encore utile. On ne l'écrit pas dans une vraie application.

Comparons les deux principaux ramasse-miettes. `-Xmx1g` limite la mémoire à 1 Go.

```bash
java -Xmx1g "-XX:+UseG1GC" "-XX:StartFlightRecording:filename=target/g1.jfr" -cp target/module-09 io.github.batobad.module09.Memoire
java -Xmx1g "-XX:+UseZGC" "-XX:StartFlightRecording:filename=target/zgc.jfr" -cp target/module-09 io.github.batobad.module09.Memoire
```

```bash
jfr view gc-pauses target/g1.jfr
jfr view gc-pauses target/zgc.jfr
```

| | G1 | ZGC |
| --- | --- | --- |
| Pause la plus longue | 82 ms | 0,02 ms |
| Mémoire utilisée à la fin | 149 Mo | 213 Mo |

ZGC travaille pendant que le programme continue. Ses pauses sont minuscules, mais il utilise plus de mémoire et de processeur.

| Votre application | Conseil |
| --- | --- |
| La plupart des applications | Gardez G1, le choix habituel de Java |
| Chaque pause se voit : jeu, bourse, service très rapide | Essayez ZGC, et mesurez |
| Peu de mémoire ou un seul processeur | Laissez Java choisir. Il prend souvent un ramasse-miettes plus simple, Serial |

**Un peu d'histoire :** depuis Java 21, ZGC peut traiter à part les objets récents, qui disparaissent vite. On parle de mode **générationnel**. C'est son seul mode depuis Java 24. Avec Java 25, `-XX:+UseZGC` suffit donc.

## 5. Des objets plus légers (Java 25)

Chaque objet commence par un **en-tête**, réservé à Java. Il occupe en général 12 octets. Pour une petite `Depense`, c'est plus que les données elles-mêmes.

Java 25 propose un en-tête de 8 octets. Il faut l'activer :

```bash
java -cp target/module-09 io.github.batobad.module09.Memoire
java "-XX:+UseCompactObjectHeaders" -cp target/module-09 io.github.batobad.module09.Memoire
```

```text
5000000 dépenses : 147 Mo
5000000 dépenses : 107 Mo
```

**D'où viennent ces 40 Mo ?** Java arrondit la taille d'un objet au multiple de 8 supérieur.

| | En-tête | `departement` | `montant` | Total | Arrondi |
| --- | --- | --- | --- | --- | --- |
| Sans l'option | 12 | 4 | 4 | 20 | **24 octets** |
| Avec l'option | 8 | 4 | 4 | 16 | **16 octets** |

On gagne 8 octets par dépense, soit 40 Mo pour 5 millions. Le gain dépend donc de vos objets. L'exercice 3 le montre.

## 6. Démarrer plus vite : le cache AOT (Java 24 et 25)

À chaque démarrage, Java charge et prépare les mêmes classes. Le **cache AOT** garde ce travail dans un fichier. AOT veut dire *ahead of time*, « à l'avance ».

Il faut l'application sous forme de fichier `.jar` :

```bash
mvn verify
```

**Étape 1 : créer le cache.** On lance l'application une fois. Java observe, puis écrit le fichier.

```bash
java "-XX:AOTCacheOutput=target/budget.aot" -cp budget-moderne/target/budget-moderne-1.0-SNAPSHOT.jar io.github.batobad.budget.Application
```

**Étape 2 : comparer.**

**Linux et macOS :**

```bash
time java -cp budget-moderne/target/budget-moderne-1.0-SNAPSHOT.jar io.github.batobad.budget.Application
time java "-XX:AOTCache=target/budget.aot" -cp budget-moderne/target/budget-moderne-1.0-SNAPSHOT.jar io.github.batobad.budget.Application
```

**Windows (PowerShell) :**

```powershell
Measure-Command { java -cp budget-moderne/target/budget-moderne-1.0-SNAPSHOT.jar io.github.batobad.budget.Application }
Measure-Command { java "-XX:AOTCache=target/budget.aot" -cp budget-moderne/target/budget-moderne-1.0-SNAPSHOT.jar io.github.batobad.budget.Application }
```

Lancez chaque commande plusieurs fois. Exemple de moyennes : 346 ms sans le cache et 292 ms avec.

**Pourquoi si peu ?** L'application attend environ 200 ms ses taux de change simulés. Le cache n'accélère pas une attente. Sans elle, on passe d'environ 146 à 92 ms, soit un tiers de moins. Voilà encore pourquoi il faut comprendre ce que l'on mesure. Le gain est souvent plus grand pour une application qui charge beaucoup de classes, par exemple avec Spring.

> [!IMPORTANT]
> Le cache ne marche qu'avec la même version de Java, le même système et le même `.jar`. Recréez-le à chaque livraison. S'il ne convient plus, l'application démarre quand même, simplement sans ce gain.

En Java 24, il fallait deux commandes pour créer le cache. L'option `-XX:AOTCacheOutput` de Java 25 le fait en une seule.

## 7. À vous de jouer

### Exercice 1 : enquêter avec JFR

Le programme [Export](src/io/github/batobad/module09/Export.java) transforme 30 000 dépenses en texte. Il est trop lent.

```bash
java -cp target/module-09 io.github.batobad.module09.Export
```

1. Notez la durée.
2. Enregistrez l'exécution avec JFR, puis affichez la vue `allocation-by-class`.
3. Quel type d'objet remplit la mémoire ? Pourquoi ?
4. Corrigez la méthode `exporter`, recompilez et mesurez à nouveau.

<details>
<summary>Indice</summary>

Un `String` range ses caractères dans un tableau `byte[]`. Un `String` ne change jamais : que fait donc Java à chaque `texte = texte + ...` ?

</details>

<details>
<summary>Solution</summary>

```bash
java "-XX:StartFlightRecording:filename=target/export.jfr" -cp target/module-09 io.github.batobad.module09.Export
jfr view allocation-by-class target/export.jfr
```

Plus de 99 % de la mémoire demandée sert à des `byte[]`. À chaque tour, Java recopie tout le texte déjà écrit dans un nouveau `String`. `StringBuilder` évite ces copies :

```java
    static String exporter(List<Depense> depenses) {
        StringBuilder texte = new StringBuilder();
        for (Depense depense : depenses) {
            texte.append(depense.departement())
                    .append(";")
                    .append(depense.montant())
                    .append("\n");
        }
        return texte.toString();
    }
```

Dans notre exemple, la durée passe de 1643 à 5 ms. Pour deux ou trois textes, `+` reste très bien. Le problème vient de la boucle.

</details>

### Exercice 2 : un cache pour votre version

Créez un cache AOT pour `budget-java8`, puis comparez le démarrage avec et sans lui. Que se passe-t-il si vous relancez avec un cache qui n'existe pas ?

<details>
<summary>Solution</summary>

```bash
java "-XX:AOTCacheOutput=target/java8.aot" -cp budget-java8/target/budget-java8-1.0-SNAPSHOT.jar io.github.batobad.budget.Application
java "-XX:AOTCache=target/java8.aot" -cp budget-java8/target/budget-java8-1.0-SNAPSHOT.jar io.github.batobad.budget.Application
java "-XX:AOTCache=target/absent.aot" -cp budget-java8/target/budget-java8-1.0-SNAPSHOT.jar io.github.batobad.budget.Application
```

Avec un cache absent, Java affiche une erreur `[aot]`, puis l'application démarre et fonctionne normalement.

</details>

### Exercice 3 : prévoir la mémoire

Ajoutez un champ `int annee` au record `Depense`, et adaptez `Generateur` et `Memoire`. **Avant** de lancer le programme, calculez la taille d'un objet avec et sans `-XX:+UseCompactObjectHeaders`. Vérifiez ensuite.

<details>
<summary>Solution</summary>

| | En-tête | Champs | Total | Arrondi |
| --- | --- | --- | --- | --- |
| Sans l'option | 12 | 4 + 4 + 4 | 24 | **24 octets** |
| Avec l'option | 8 | 4 + 4 + 4 | 20 | **24 octets** |

L'option ne change rien pour cet objet : le programme affiche 146 Mo dans les deux cas. Une option utile à un programme peut être sans effet sur un autre. Mesurez toujours sur le vôtre.

</details>

## 8. Vérifier ses acquis

1. Que faut-il faire avant de corriger un programme lent ?
2. Que montre la vue `hot-methods` ?
3. Quel est l'avantage de ZGC, et son prix ?
4. L'en-tête compact est-il actif par défaut en Java 25 ?
5. Le cache AOT accélère-t-il un appel réseau ?

<details>
<summary>Réponses</summary>

1. Mesurer, puis trouver la cause avec un outil.
2. Les méthodes où le programme passe le plus de temps à calculer.
3. Des pauses minuscules, mais plus de mémoire et de processeur utilisés.
4. Non. Il faut `-XX:+UseCompactObjectHeaders`.
5. Non. Il accélère surtout le démarrage.

</details>

## Pour aller plus loin

- [JEP 328 : JDK Flight Recorder](https://openjdk.org/jeps/328)
- [JEP 520 : mesurer et suivre des méthodes avec JFR](https://openjdk.org/jeps/520)
- [JEP 474 : ZGC générationnel par défaut](https://openjdk.org/jeps/474)
- [JEP 519 : en-têtes d'objets compacts](https://openjdk.org/jeps/519)
- [JEP 514 : créer un cache AOT en une commande](https://openjdk.org/jeps/514)

**Module suivant :** [migrer une application existante](../module-10/README.md)

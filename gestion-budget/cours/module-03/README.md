# Module 3 : modéliser les données

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- créer un objet de données en une ligne avec un record ;
- valider les valeurs reçues par un record ;
- limiter les types autorisés avec une interface scellée ;
- exécuter du code avant `super(...)` dans un constructeur.

**Avant de commencer :** faites le [module 2](../module-02/README.md).

Tous les exemples sont organisés comme une vraie application : un fichier par classe, chacun dans un package, avec ses imports. Ils sont prêts à lancer dans [le dossier src](src/io/github/batobad/module03) :

```text
io/github/batobad/module03
├── Fournisseurs.java, Budgets.java, etc.     les programmes
├── modele                                    les données et les exceptions
└── paiement                                  les moyens de paiement
```

## 1. Le problème de départ

En Java 8, voici la classe qui représente un fournisseur, avec un nom et une ville :

```java
package io.github.batobad.module03.modele;

import java.util.Objects;

public final class Fournisseur {

    private final String nom;
    private final String ville;

    public Fournisseur(String nom, String ville) {
        this.nom = nom;
        this.ville = ville;
    }

    public String getNom() {
        return nom;
    }

    public String getVille() {
        return ville;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Fournisseur)) {
            return false;
        }
        Fournisseur autre = (Fournisseur) o;
        return Objects.equals(nom, autre.nom) && Objects.equals(ville, autre.ville);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom, ville);
    }

    @Override
    public String toString() {
        return "Fournisseur[nom=" + nom + ", ville=" + ville + "]";
    }
}
```

Plus de quarante lignes pour deux informations. Si l'on ajoute un champ, il faut modifier le constructeur, `equals`, `hashCode` et `toString`. Un oubli dans `equals` crée une erreur difficile à trouver.

## 2. Décrire des données avec un record (Java 16)

Un record est une classe faite pour transporter des données. On donne la liste des valeurs, et Java écrit le reste.

**Fichier 1, les données : `modele/Fournisseur.java`**

```java
package io.github.batobad.module03.modele;

public record Fournisseur(String nom, String ville) {
}
```

Cette ligne remplace toute la classe précédente. Java crée lui-même :

- un champ privé et `final` pour chaque valeur ;
- le constructeur `new Fournisseur(nom, ville)` ;
- une méthode de lecture par valeur : `nom()` et `ville()`, sans le mot `get` ;
- `equals`, `hashCode` et `toString`, qui utilisent toutes les valeurs.

**Fichier 2, le programme : `Fournisseurs.java`**

```java
package io.github.batobad.module03;

import io.github.batobad.module03.modele.Fournisseur;

public class Fournisseurs {

    void main() {
        Fournisseur premier = new Fournisseur("TechPro", "Dakar");
        Fournisseur second = new Fournisseur("TechPro", "Dakar");

        IO.println(premier.nom());
        IO.println(premier);
        IO.println(premier.equals(second));
    }
}
```

Depuis le dossier `gestion-budget` :

```bash
java cours/module-03/src/io/github/batobad/module03/Fournisseurs.java
```

```text
TechPro
Fournisseur[nom=TechPro, ville=Dakar]
true
```

La dernière ligne affiche `true` : deux records sont égaux quand toutes leurs valeurs sont égales.

> [!IMPORTANT]
> **Un record ne change pas après sa création.** Il n'a pas de méthode `setNom`. Pour changer une valeur, on crée un nouveau record.

### Quand utiliser un record ?

| Besoin | Choix |
| --- | --- |
| Transporter des données : ligne de fichier, réponse d'une API, résultat de calcul | Record |
| Objet dont l'état change au fil du temps | Classe ordinaire |
| Objet qui doit hériter d'une autre classe | Classe ordinaire : un record ne peut pas utiliser `extends` |

Un record peut en revanche implémenter des interfaces, comme on le verra plus bas.

**Pour les professionnels :** une entité JPA ne peut pas être un record, car JPA demande un constructeur sans argument et une classe qui n'est pas `final`. Les records conviennent bien aux objets d'échange (DTO).

## 3. Refuser les valeurs incorrectes

Un budget sans département ou avec un plafond négatif n'a pas de sens. On le vérifie dans le constructeur compact du record.

**Fichier 1, les données : `modele/Budget.java`**

```java
package io.github.batobad.module03.modele;

import java.util.Objects;

public record Budget(String departement, int plafond) {

    public Budget {
        Objects.requireNonNull(departement, "departement");
        if (plafond <= 0) {
            throw new IllegalArgumentException("Le plafond doit être positif");
        }
    }

    public int reste(int depenses) {
        return plafond - depenses;
    }
}
```

Ligne par ligne :

- `public Budget {` : c'est le constructeur compact. Il n'a pas de parenthèses, car les paramètres sont déjà écrits en haut.
- `Objects.requireNonNull(...)` refuse la valeur `null`.
- `throw new IllegalArgumentException(...)` arrête la création si le plafond est incorrect.
- À la fin, Java range lui-même les valeurs dans les champs. On n'écrit pas `this.plafond = plafond`.
- `reste(...)` montre qu'un record peut aussi avoir ses propres méthodes.

**Fichier 2, le programme : `Budgets.java`**

```java
package io.github.batobad.module03;

import io.github.batobad.module03.modele.Budget;

public class Budgets {

    void main() {
        Budget budget = new Budget("RH", 2000);
        IO.println("Reste : " + budget.reste(1200));

        try {
            new Budget("Commercial", -500);
        } catch (IllegalArgumentException e) {
            IO.println("Refusé : " + e.getMessage());
        }
    }
}
```

Depuis le dossier `gestion-budget` :

```bash
java cours/module-03/src/io/github/batobad/module03/Budgets.java
```

```text
Reste : 800
Refusé : Le plafond doit être positif
```

**À retenir :** toute création passe par ces contrôles. Si vous recevez un `Budget`, il est donc valide.

### Le piège des listes

Un record ne change pas, mais une liste qu'il contient peut changer. La solution est d'en faire une copie dans le constructeur compact.

**Fichier 1, les données : `modele/Rapport.java`**

```java
package io.github.batobad.module03.modele;

import java.util.List;

public record Rapport(String titre, List<String> lignes) {

    public Rapport {
        lignes = List.copyOf(lignes);
    }
}
```

**Fichier 2, le programme : `Rapports.java`**

```java
package io.github.batobad.module03;

import io.github.batobad.module03.modele.Rapport;
import java.util.ArrayList;
import java.util.List;

public class Rapports {

    void main() {
        List<String> lignes = new ArrayList<>();
        lignes.add("Écrans : 1500");

        Rapport rapport = new Rapport("Informatique", lignes);
        lignes.add("Ligne ajoutée après coup");

        IO.println(rapport.lignes());
    }
}
```

Depuis le dossier `gestion-budget` :

```bash
java cours/module-03/src/io/github/batobad/module03/Rapports.java
```

```text
[Écrans : 1500]
```

La ligne ajoutée après coup n'apparaît pas : `List.copyOf` a créé une copie que personne ne peut modifier. Sans cette copie, le rapport aurait changé.

## 4. Limiter les types avec une interface scellée (Java 17)

L'entreprise accepte trois moyens de paiement : la carte, le virement et les espèces. Avec une interface ordinaire, n'importe qui peut en ajouter un quatrième. Une interface scellée donne la liste exacte des types autorisés.

**Fichier 1, l'interface : `paiement/Paiement.java`**

```java
package io.github.batobad.module03.paiement;

public sealed interface Paiement permits Carte, Virement, Especes {

    int montant();
}
```

- `sealed` signifie « scellée » : la liste des types est fermée.
- `permits` donne cette liste.

**Fichier 2, la carte : `paiement/Carte.java`**

```java
package io.github.batobad.module03.paiement;

public record Carte(int montant, String titulaire) implements Paiement {
}
```

**Fichier 3, le virement : `paiement/Virement.java`**

```java
package io.github.batobad.module03.paiement;

public record Virement(int montant, String banque) implements Paiement {
}
```

**Fichier 4, les espèces : `paiement/Especes.java`**

```java
package io.github.batobad.module03.paiement;

public record Especes(int montant) implements Paiement {
}
```

Les quatre fichiers sont dans le même package, donc ils n'ont pas besoin d'import. La méthode `montant()` demandée par l'interface est celle que chaque record crée déjà.

**Fichier 5, le programme : `Paiements.java`**

```java
package io.github.batobad.module03;

import io.github.batobad.module03.paiement.Carte;
import io.github.batobad.module03.paiement.Especes;
import io.github.batobad.module03.paiement.Paiement;
import io.github.batobad.module03.paiement.Virement;
import java.util.List;

public class Paiements {

    void main() {
        List<Paiement> paiements = List.of(
                new Carte(120, "Awa Diallo"),
                new Virement(4800, "Banque du Sud"),
                new Especes(35));

        int total = 0;
        for (Paiement paiement : paiements) {
            IO.println(paiement);
            total += paiement.montant();
        }
        IO.println("Total : " + total);
    }
}
```

Le programme est dans un autre package. Il importe donc chaque type qu'il utilise.

Depuis le dossier `gestion-budget` :

```bash
java cours/module-03/src/io/github/batobad/module03/Paiements.java
```

```text
Carte[montant=120, titulaire=Awa Diallo]
Virement[montant=4800, banque=Banque du Sud]
Especes[montant=35]
Total : 4955
```

Essayez maintenant d'ajouter un type `Cheque` dans le package `paiement`, sans l'écrire dans `permits` :

```java
package io.github.batobad.module03.paiement;

public record Cheque(int montant) implements Paiement {
}
```

Utilisez-le dans `Paiements` et relancez. Java refuse de compiler :

```text
error: class is not allowed to extend sealed class: Paiement (as it is not listed in its 'permits' clause)
```

### Les trois choix pour un type autorisé

Chaque classe citée dans `permits` doit dire si l'on peut encore en hériter :

| Mot-clé | Signification |
| --- | --- |
| `final` | Personne ne peut en hériter |
| `sealed` | Elle donne à son tour une liste de types autorisés |
| `non-sealed` | Tout le monde peut en hériter |

Un record est toujours `final`, donc on n'écrit rien. C'est pourquoi records et interfaces scellées vont si bien ensemble. Le module 4 en montre tout l'intérêt : le compilateur vérifie qu'un `switch` traite chaque moyen de paiement.

**Règle de rangement :** sans `module-info.java`, l'interface scellée et ses types autorisés doivent être dans le même package.

## 5. Exécuter du code avant `super(...)` (Java 25)

Quand une classe hérite d'une autre, son constructeur appelle celui de la classe parente avec `super(...)`. Jusqu'à Java 24, sauf en preview, cet appel devait être la première instruction. Pour préparer une valeur, il fallait donc écrire une méthode `static` à part.

En Java 25, on peut d'abord vérifier et calculer.

**Fichier 1, l'exception : `modele/DepassementException.java`**

```java
package io.github.batobad.module03.modele;

public class DepassementException extends RuntimeException {

    public DepassementException(String departement, int plafond, int depenses) {
        if (depenses <= plafond) {
            throw new IllegalArgumentException("Le budget n'est pas dépassé");
        }
        int depassement = depenses - plafond;
        super(departement + " dépasse son budget de " + depassement);
    }
}
```

Le constructeur vérifie les valeurs, calcule le dépassement, puis appelle `super(...)` avec un message complet.

**Fichier 2, le programme : `Depassements.java`**

```java
package io.github.batobad.module03;

import io.github.batobad.module03.modele.DepassementException;

public class Depassements {

    void main() {
        try {
            verifier("Commercial", 7000, 7600);
        } catch (DepassementException e) {
            IO.println(e.getMessage());
        }
    }

    void verifier(String departement, int plafond, int depenses) {
        if (depenses > plafond) {
            throw new DepassementException(departement, plafond, depenses);
        }
    }
}
```

Depuis le dossier `gestion-budget` :

```bash
java cours/module-03/src/io/github/batobad/module03/Depassements.java
```

```text
Commercial dépasse son budget de 600
```

Il reste une limite : avant `super(...)`, l'objet n'est pas encore construit. On ne peut donc pas lire ses champs ni appeler ses méthodes. Java le signale :

```text
error: cannot reference this before supertype constructor has been called
```

## 6. À vous de jouer

Travaillez dans `budget-java8`, réglé sur Java 25 dans le module 1. Lancez `mvn verify` depuis le dossier `gestion-budget` après chaque exercice : les tests doivent toujours réussir.

### Exercice 1 : une exception plus précise

Dans le package `io.github.batobad.budget`, créez la classe `LigneInvalideException`, qui hérite de `IllegalArgumentException`. Son constructeur reçoit la ligne et la raison du refus. Avant `super(...)`, il coupe la ligne à 40 caractères si elle est trop longue.

Utilisez-la dans `LecteurDepenses` à la place des deux `IllegalArgumentException`.

Solution : [LigneInvalideException](../../budget-moderne/src/main/java/io/github/batobad/budget/LigneInvalideException.java)

### Exercice 2 : des records et une interface scellée

1. Transformez la classe abstraite `Depense` en interface scellée. Elle déclare `id()`, `libelle()`, `date()`, `departement()`, `devise()` et `montant()`, et autorise `Achat`, `Abonnement` et `NoteDeFrais`.
2. Transformez ces trois classes en records. Gardez l'ordre des paramètres et les contrôles du constructeur.
3. Dans chaque record, écrivez la méthode `montant()`.
4. Corrigez les appels dans les autres classes : `getMontant()` devient `montant()`, `getDepartement()` devient `departement()`, etc.

<details>
<summary>Indice pour <code>Achat</code></summary>

```java
package io.github.batobad.budget;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public record Achat(String id, String libelle, LocalDate date, String departement,
        BigDecimal prix, String fournisseur, String devise) implements Depense {

    public Achat {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(libelle, "libelle");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(departement, "departement");
        Objects.requireNonNull(devise, "devise");
        if (prix.signum() <= 0) {
            throw new IllegalArgumentException("Le prix doit être positif");
        }
    }

    @Override
    public BigDecimal montant() {
        return prix;
    }
}
```

</details>

Solution : [Depense](../../budget-moderne/src/main/java/io/github/batobad/budget/Depense.java), [Achat](../../budget-moderne/src/main/java/io/github/batobad/budget/Achat.java), [Abonnement](../../budget-moderne/src/main/java/io/github/batobad/budget/Abonnement.java) et [NoteDeFrais](../../budget-moderne/src/main/java/io/github/batobad/budget/NoteDeFrais.java). Dans cette solution, `montant()` est écrite une seule fois, dans `Depense`, avec une technique du module 4.

### Exercice 3 : comparer

Comptez les lignes de `Depense`, `Achat`, `Abonnement` et `NoteDeFrais` avant et après. Quel code avez-vous supprimé ? Quel code reste, et pourquoi ?

<details>
<summary>Exemple de réponse</summary>

Les champs, les méthodes `get`, `equals`, `hashCode` et `toString` ont disparu. Il reste les contrôles et le calcul du montant : ce sont les vraies règles de l'entreprise.

</details>

## 7. Vérifier ses acquis

1. Comment lit-on le nom d'un `Fournisseur` écrit sous forme de record ?
2. Où place-t-on les contrôles d'un record ?
3. Pourquoi copier une liste reçue par un record ?
4. À quoi sert `permits` ?
5. Que ne peut-on pas faire avant `super(...)` ?

<details>
<summary>Réponses</summary>

1. Avec `fournisseur.nom()`, sans `get`.
2. Dans le constructeur compact.
3. Pour que personne ne puisse la modifier après la création du record.
4. À donner la liste des types autorisés d'une interface ou d'une classe scellée.
5. Lire les champs de l'objet ou appeler ses méthodes.

</details>

## Pour aller plus loin

- [JEP 395 : records](https://openjdk.org/jeps/395)
- [JEP 409 : classes scellées](https://openjdk.org/jeps/409)
- [JEP 513 : corps de constructeur flexibles](https://openjdk.org/jeps/513)

**Module suivant :** [pattern matching](../module-04/README.md)

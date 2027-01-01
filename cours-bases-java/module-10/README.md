# Module 10 : l'héritage

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- réunir ce que plusieurs classes ont en commun ;
- laisser chaque classe faire son propre calcul ;
- traiter des objets différents dans une seule boucle ;
- afficher un objet proprement avec `toString` ;
- reconnaître les cas où l'héritage n'est pas la bonne solution.

**Avant de commencer :** faites le [module 9](../module-09/README.md).

## 1. Le problème de départ

L'entreprise a maintenant trois sortes de dépenses :

- un **achat** a un montant ;
- un **abonnement** a un prix par mois et une durée ;
- une **note de frais** a un nombre de kilomètres, remboursés 2 chacun.

On pourrait tout mettre dans une seule classe :

**Le fichier : `tout-en-un/Depense.java`**

```java
public class Depense {
    String sorte;
    String libelle;
    int montant;        // seulement pour un achat
    int prixParMois;    // seulement pour un abonnement
    int mois;           // seulement pour un abonnement
    int kilometres;     // seulement pour une note de frais

    int calculer() {
        if (sorte.equals("achat")) {
            return montant;
        } else if (sorte.equals("abonnement")) {
            return prixParMois * mois;
        } else {
            return kilometres * 2;
        }
    }
}
```

Chaque objet traîne des champs qui ne le concernent pas. Une quatrième sorte oblige à modifier cette classe, puis toutes les méthodes qui contiennent la même suite de `if`. Et une faute dans `sorte` donne un calcul de note de frais, sans aucune erreur.

L'autre solution, trois classes sans lien, recopie le libellé et le département trois fois. Et l'on ne pourrait pas les mettre dans une même liste.

## 2. Réunir ce qui est commun : `extends`

L'**héritage** permet de dire : « un achat **est une** dépense, avec quelque chose en plus ».

**Le fichier : `heritage/Depense.java`**

```java
public abstract class Depense {
    private final String libelle;
    private final String departement;

    protected Depense(String libelle, String departement) {
        this.libelle = libelle;
        this.departement = departement;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDepartement() {
        return departement;
    }

    /** Chaque sorte de dépense calcule son montant à sa façon. */
    public abstract int montant();

    @Override
    public String toString() {
        return libelle + " (" + departement + ") : " + montant();
    }
}
```

**Le fichier : `heritage/Achat.java`**

```java
public class Achat extends Depense {
    private final int montant;

    public Achat(String libelle, String departement, int montant) {
        super(libelle, departement);
        this.montant = montant;
    }

    @Override
    public int montant() {
        return montant;
    }
}
```

**Le fichier : `heritage/Abonnement.java`**

```java
public class Abonnement extends Depense {
    private final int prixParMois;
    private final int mois;

    public Abonnement(String libelle, String departement, int prixParMois, int mois) {
        super(libelle, departement);
        this.prixParMois = prixParMois;
        this.mois = mois;
    }

    public int getMois() {
        return mois;
    }

    @Override
    public int montant() {
        return prixParMois * mois;
    }
}
```

**Le fichier : `heritage/NoteDeFrais.java`**

```java
public class NoteDeFrais extends Depense {
    private static final int TARIF_KILOMETRE = 2;

    private final int kilometres;

    public NoteDeFrais(String libelle, String departement, int kilometres) {
        super(libelle, departement);
        this.kilometres = kilometres;
    }

    @Override
    public int montant() {
        return kilometres * TARIF_KILOMETRE;
    }
}
```

**Le fichier : `heritage/Application.java`**

```java
import java.util.List;

public class Application {

    public static void main(String[] args) {
        List<Depense> depenses = List.of(
            new Achat("Ordinateurs", "Informatique", 4800),
            new Abonnement("Messagerie", "Informatique", 100, 12),
            new NoteDeFrais("Visite client", "Commercial", 240)
        );

        int total = 0;
        for (Depense depense : depenses) {
            System.out.println(depense);
            total += depense.montant();
        }
        System.out.println("Total : " + total);
    }
}
```

```bash
java heritage/Application.java
```

```text
Ordinateurs (Informatique) : 4800
Messagerie (Informatique) : 1200
Visite client (Commercial) : 480
Total : 6480
```

`Depense` est la **classe mère**. `Achat`, `Abonnement` et `NoteDeFrais` sont ses **classes filles**. Voyons chaque nouveau mot.

### `extends`

`Achat extends Depense` : un achat possède tout ce que possède une dépense. On peut appeler `getLibelle()` sur un achat, sans l'avoir réécrite.

En Java, une classe n'a qu'**une seule** classe mère.

### `super`

`super(libelle, departement);` appelle le constructeur de la classe mère, qui range les deux valeurs communes. Cet appel vient en premier : on construit la base avant l'étage.

`super.` devant une méthode appelle la version de la classe mère.

### `abstract`

Une dépense « en général » n'a pas de calcul : tout dépend de sa sorte. `Depense` est donc **abstraite** :

- on ne peut pas écrire `new Depense(...)` ;
- sa méthode `montant()` n'a pas de corps. Elle **oblige** chaque classe fille à écrire le sien.

Et si une classe fille l'oublie ?

**Le fichier : `pannes/Don.java`**

```java
public class Don extends Depense {
}
```

```bash
java pannes/Don.java
```

```text
pannes/Don.java:1: error: Don is not abstract and does not override abstract method montant() in Depense
public class Don extends Depense {
       ^
1 error
error: compilation failed
```

« `Don` n'est pas abstraite et ne redéfinit pas `montant()`. » Le compilateur a remplacé notre mémoire.

### `@Override`

Quand une classe fille écrit sa propre version d'une méthode de sa mère, on dit qu'elle la **redéfinit**. `@Override` demande au compilateur de le vérifier. Avec une faute de frappe, comme `montan()`, il refuse au lieu de créer en silence une méthode que personne n'appellera. **Mettez-le toujours.**

Ne confondez pas avec la surcharge du module 6 : la même classe, le même nom, mais des paramètres différents.

### `protected`

Entre `private` et `public`, `protected` ouvre l'accès aux classes filles, ainsi qu'au même package. Le constructeur de `Depense` ne sert qu'à ses filles, d'où ce choix. Gardez les champs `private` : les filles passent par les accesseurs, comme tout le monde.

## 3. Une boucle, plusieurs calculs : le polymorphisme

Revenons à la boucle :

```java
for (Depense depense : depenses) {
    total += depense.montant();
}
```

Elle ne contient **aucun `if`**. Pourtant, chaque ligne utilise le bon calcul. La variable est du type `Depense`, mais l'objet reste un achat ou un abonnement. Java regarde **l'objet réel** au moment de l'appel, et choisit sa version de `montant()`.

Cela s'appelle le **polymorphisme** : « plusieurs formes ».

**Ce qui change :** demain, une classe `Don` suffit pour ajouter une sorte de dépense. La boucle, le total et le rapport n'ont pas besoin d'être modifiés.

## 4. `toString` : afficher un objet

Au module 7, afficher un objet donnait `Depense@...`. Maintenant, on lit `Ordinateurs (Informatique) : 4800`. Pourquoi ?

Toutes les classes Java héritent de la classe `Object`, même sans l'écrire. Elle fournit une méthode `toString()`, que `println` appelle pour vous. Par défaut, elle donne le nom de la classe et un code. En la redéfinissant, on choisit le texte. Vos messages, votre débogueur et vos listes deviennent lisibles d'un coup.

## 5. Retrouver la sorte exacte : `instanceof`

On veut connaître la durée totale des abonnements. Mais `getMois()` n'existe que dans `Abonnement`, et la variable est du type `Depense` :

**Le fichier : `instanceof/Application.java`**

```java
import java.util.List;

public class Application {

    public static void main(String[] args) {
        List<Depense> depenses = List.of(
            new Achat("Ordinateurs", "Informatique", 4800),
            new Abonnement("Messagerie", "Informatique", 100, 12),
            new Abonnement("Téléphones", "Commercial", 80, 6)
        );

        int mois = 0;
        for (Depense depense : depenses) {
            if (depense instanceof Abonnement) {
                Abonnement abonnement = (Abonnement) depense;
                mois += abonnement.getMois();
            }
        }
        System.out.println("Mois d'abonnement : " + mois);
    }
}
```

```bash
java instanceof/Application.java
```

```text
Mois d'abonnement : 18
```

- `depense instanceof Abonnement` demande : « cet objet est-il un abonnement ? »
- `(Abonnement) depense` est un cast : « traite-le comme un abonnement ». Il ne transforme pas l'objet.

Un cast sans vérification, sur un achat, arrêterait le programme avec une `ClassCastException`.

**À utiliser rarement.** Une suite de `instanceof` ramène au problème de départ. Demandez-vous d'abord si une méthode redéfinie ferait l'affaire. JavaModerne montre une écriture plus courte dans son [module 4](../../gestion-budget/cours/module-04/README.md).

## 6. Fermer une classe : `final`

`public final class Achat` interdit d'écrire `class X extends Achat`. `String` est `final` : personne ne peut en faire une version modifiable qui surprendrait tout le monde. Une classe qui n'a pas été pensée pour être héritée gagne à être `final`.

Voici le troisième sens de ce mot :

| `final` devant | Interdit de |
| --- | --- |
| Une variable ou un champ | Changer sa valeur |
| Une méthode | La redéfinir |
| Une classe | En hériter |

## 7. Quand ne pas hériter

Faites le test de la phrase : « un X **est un** Y ».

- Un abonnement **est une** dépense : héritage.
- Un département **a des** dépenses : un champ `List<Depense>` dans `Departement`.

Hériter seulement pour récupérer trois méthodes utiles crée un lien fort et trompeur. Dans le doute, préférez un champ. Et évitez les grandes familles : au-delà de deux étages, on ne sait plus où se trouve le code.

## 8. Erreurs fréquentes

| Message | Cause | Solution |
| --- | --- | --- |
| `... is not abstract and does not override abstract method ...` | Méthode obligatoire oubliée | L'écrire dans la classe fille |
| `Depense is abstract; cannot be instantiated` | `new Depense(...)` | Créer une classe fille |
| `constructor Depense in class Depense cannot be applied to given types` | `super(...)` oublié | L'ajouter au début du constructeur |
| `method does not override or implement a method from a supertype` | Faute dans le nom ou les paramètres | Comparer avec la classe mère |
| `ClassCastException` | Cast vers la mauvaise classe | Vérifier avec `instanceof` |

## 9. À vous de jouer

### Exercice 1 : une quatrième sorte

Ajoutez une classe `Formation` : un prix par personne et un nombre de participants. Ajoutez-en une à la liste, avec 150 par personne pour 8 participants. Combien de lignes existantes avez-vous modifiées en dehors de la liste ?

<details>
<summary>Solution</summary>

```java
public class Formation extends Depense {
    private final int prixParPersonne;
    private final int participants;

    public Formation(String libelle, String departement, int prixParPersonne, int participants) {
        super(libelle, departement);
        this.prixParPersonne = prixParPersonne;
        this.participants = participants;
    }

    @Override
    public int montant() {
        return prixParPersonne * participants;
    }
}
```

L'affichage de `new Formation("Sécurité", "RH", 150, 8)` :

```text
Sécurité (RH) : 1200
```

Aucune ligne existante à modifier. C'est tout l'intérêt.

</details>

### Exercice 2 : que s'affiche-t-il ?

**Le fichier : `solutions/exercice-2/Essai.java`**

```java
public class Essai {

    static class Animal {
        String cri() {
            return "...";
        }

        String parler() {
            return "Je dis " + cri();
        }
    }

    static class Chat extends Animal {
        @Override
        String cri() {
            return "miaou";
        }
    }

    public static void main(String[] args) {
        Animal animal = new Chat();
        System.out.println(animal.parler());
    }
}
```

Les deux classes sont écrites à l'intérieur de `Essai` pour tenir dans un seul fichier.

<details>
<summary>Solution</summary>

```text
Je dis miaou
```

`parler` est écrite dans `Animal`, mais l'objet est un `Chat`. Java choisit donc `cri()` dans `Chat`, même quand l'appel vient de la classe mère.

</details>

## 10. Vérifier ses acquis

1. Que veut dire `Achat extends Depense` ?
2. Peut-on écrire `new Depense(...)` si `Depense` est abstraite ?
3. À quoi sert `@Override` ?
4. Qu'est-ce que le polymorphisme ?
5. Un `Panier` contient des `Article`. Faut-il un héritage ?

<details>
<summary>Réponses</summary>

1. Un achat est une dépense : il a tout ce qu'elle a, avec quelque chose en plus.
2. Non, il faut créer un objet d'une classe fille.
3. À faire vérifier par le compilateur que l'on redéfinit bien une méthode existante.
4. Le même appel choisit la version de la méthode qui correspond à l'objet réel.
5. Non. Un panier **a des** articles : un champ `List<Article>` convient.

</details>

## À retenir

- L'héritage réunit ce qui est commun, quand on peut dire « est un ».
- Une méthode abstraite oblige chaque classe fille à donner sa version.
- Grâce au polymorphisme, une boucle sans `if` applique le bon calcul à chaque objet.

**Module suivant :** [interfaces et égalité](../module-11/README.md). Comment changer une pièce du programme sans toucher au reste ?

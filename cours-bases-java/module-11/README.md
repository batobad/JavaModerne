# Module 11 : interfaces et égalité

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- séparer ce qu'un objet sait faire de la façon dont il le fait ;
- remplacer une pièce de votre programme sans toucher au reste ;
- dire à Java quand deux objets sont égaux ;
- lire et écrire une classe qui utilise `<T>`.

**Avant de commencer :** faites le [module 10](../module-10/README.md).

## 1. Le problème de départ

Certaines dépenses sont payées dans une autre monnaie. Le rapport doit les convertir, et demande le taux à un service :

```java
public class Rapport {
    private final TauxParInternet taux = new TauxParInternet();

    public int enMonnaieLocale(int montant, String devise) {
        return montant * taux.taux(devise);
    }
}
```

`Rapport` dépend d'**une classe précise**. Trois ennuis :

- sans connexion, impossible d'essayer le rapport ;
- le taux change chaque jour, donc on ne peut pas vérifier un résultat ;
- changer de fournisseur oblige à modifier `Rapport`, alors que son travail n'a pas changé.

`Rapport` n'a pas besoin de savoir **d'où** vient le taux. Il a besoin de quelqu'un qui **sait donner** un taux.

## 2. Décrire un savoir-faire : l'interface

Une **interface** est une liste de méthodes sans leur contenu. C'est un contrat : celui qui le signe s'engage à fournir ces méthodes.

**Le fichier : `taux/ServiceTaux.java`**

```java
/** Donne la valeur d'une devise dans la monnaie du budget. */
public interface ServiceTaux {
    int taux(String devise);
}
```

Une classe signe le contrat avec `implements` :

**Le fichier : `taux/TauxFixes.java`**

```java
/** Des taux qui ne changent jamais, pour essayer le programme. */
public class TauxFixes implements ServiceTaux {

    @Override
    public int taux(String devise) {
        return devise.equals("EUR") ? 10 : 1;
    }
}
```

**Le fichier : `taux/TauxEnTable.java`**

```java
import java.util.HashMap;
import java.util.Map;

/** Des taux que l'on peut mettre à jour. */
public class TauxEnTable implements ServiceTaux {
    private final Map<String, Integer> taux = new HashMap<>();

    public void definir(String devise, int valeur) {
        taux.put(devise, valeur);
    }

    @Override
    public int taux(String devise) {
        return taux.getOrDefault(devise, 1);
    }
}
```

`Rapport` ne connaît plus que le contrat. On lui donne le service dans son constructeur :

**Le fichier : `taux/Rapport.java`**

```java
public class Rapport {
    private final ServiceTaux service;

    public Rapport(ServiceTaux service) {
        this.service = service;
    }

    public int enMonnaieLocale(int montant, String devise) {
        return montant * service.taux(devise);
    }
}
```

**Le fichier : `taux/Application.java`**

```java
public class Application {

    public static void main(String[] args) {
        Rapport essai = new Rapport(new TauxFixes());
        System.out.println("Avec TauxFixes : " + essai.enMonnaieLocale(200, "EUR"));

        TauxEnTable table = new TauxEnTable();
        table.definir("EUR", 11);
        Rapport reel = new Rapport(table);
        System.out.println("Avec TauxEnTable : " + reel.enMonnaieLocale(200, "EUR"));
    }
}
```

```bash
java taux/Application.java
```

```text
Avec TauxFixes : 2000
Avec TauxEnTable : 2200
```

Les taux sont inventés pour l'exemple. **`Rapport` n'a pas changé d'une ligne** entre les deux. Demain, une classe `TauxParInternet implements ServiceTaux` se branchera de la même façon.

C'est comme une prise électrique : l'appareil connaît la forme de la prise, pas la centrale qui produit le courant.

Vous utilisez déjà une interface depuis le module 9 : `List` est le contrat, `ArrayList` est une classe qui le respecte. Voilà pourquoi on écrit `List` à gauche.

### Ce qu'il faut savoir

- Les méthodes d'une interface sont `public`, même sans l'écrire. La classe, elle, doit écrire `public`.
- On ne peut pas écrire `new ServiceTaux()`.
- Une classe peut signer **plusieurs** contrats : `class X implements A, B`.

### Interface ou héritage ?

| | Classe mère abstraite | Interface |
| --- | --- | --- |
| Question | Qu'est-ce que c'est ? | Que sait-il faire ? |
| Champs communs | Oui | Non, seulement des constantes |
| Combien par classe ? | Une seule | Autant que l'on veut |
| Exemple | `Achat` est une `Depense` | `TauxFixes` sait donner un taux |

S'il n'y a rien à partager à part les noms des méthodes, prenez une interface. **Et n'en créez pas d'avance :** une interface avec une seule classe derrière, sans raison, ajoute seulement un fichier à lire.

## 3. Deux objets égaux ?

**La difficulté.** On importe un fichier, et la même dépense y figure deux fois. Un `HashSet` devrait éliminer le doublon :

**Le fichier : `sans-equals/Depense.java`**

```java
public class Depense {
    private final String libelle;
    private final int montant;

    public Depense(String libelle, int montant) {
        this.libelle = libelle;
        this.montant = montant;
    }
}
```

**Le fichier : `sans-equals/Application.java`**

```java
import java.util.HashSet;
import java.util.Set;

public class Application {

    public static void main(String[] args) {
        Depense a = new Depense("Salon", 6200);
        Depense b = new Depense("Salon", 6200);
        System.out.println("equals : " + a.equals(b));

        Set<Depense> depenses = new HashSet<>();
        depenses.add(a);
        depenses.add(b);
        System.out.println("Taille : " + depenses.size());
    }
}
```

```bash
java sans-equals/Application.java
```

```text
equals : false
Taille : 2
```

Le doublon est toujours là. Avec `String`, `equals` compare pourtant bien le contenu. Mais dans notre classe, personne ne l'a écrite. C'est donc celle de `Object` qui répond, et elle compare seulement les adresses, comme `==`.

### Écrire `equals` et `hashCode`

**Le fichier : `avec-equals/Depense.java`**

```java
import java.util.Objects;

public class Depense {
    private final String libelle;
    private final int montant;

    public Depense(String libelle, int montant) {
        this.libelle = libelle;
        this.montant = montant;
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (autre == null || getClass() != autre.getClass()) {
            return false;
        }
        Depense depense = (Depense) autre;
        return montant == depense.montant && Objects.equals(libelle, depense.libelle);
    }

    @Override
    public int hashCode() {
        return Objects.hash(libelle, montant);
    }
}
```


Avec la même classe `Application` :

```bash
java avec-equals/Application.java
```

```text
equals : true
Taille : 1
```

Lisons `equals` ligne par ligne :

1. C'est le même objet ? Alors ils sont égaux.
2. L'autre vaut `null`, ou n'est pas de la même classe ? Alors ils sont différents.
3. Sinon, on compare les champs un par un. `Objects.equals` compare deux objets sans planter si l'un vaut `null`.

Le paramètre est du type `Object`, et non `Depense`. Sinon, ce serait une surcharge, et `HashSet` ne l'appellerait jamais. `@Override` vous protège de cette erreur.

### À quoi sert `hashCode` ?

Imaginez une bibliothèque d'un million de livres. Pour savoir si un livre y est, on va droit au bon rayon, puis on compare seulement les livres de ce rayon.

`hashCode` donne **le numéro du rayon**. `equals` compare ensuite. Si deux objets égaux donnaient deux numéros différents, `HashSet` chercherait dans le mauvais rayon, et ne trouverait rien.

> [!IMPORTANT]
> **Deux objets égaux doivent avoir le même `hashCode`.** On écrit donc toujours les deux méthodes ensemble, avec les mêmes champs.

Et ne prenez que des champs `final`. Si un champ change après l'ajout, l'objet reste dans son ancien rayon, et devient introuvable.

**Faites-les écrire par IntelliJ :** tapez `Alt+Inser`, puis choisissez **equals() and hashCode()**. L'important est de savoir les lire, et de choisir les champs. Le [module 3 de JavaModerne](../../gestion-budget/cours/module-03/README.md) présente un type de classe qui les fournit tout seul.

## 4. Une classe pour tous les types : `<T>`

**La difficulté.** On veut une petite classe qui garde la dernière valeur lue, avec la source d'où elle vient. Il en faudrait une pour `Integer`, une pour `String`, une pour `Depense`, toutes identiques.

`<T>` laisse un trou à la place du type. Celui qui utilise la classe le remplit :

**Le fichier : `generique/Releve.java`**

```java
/** Une valeur, avec la source d'où elle vient. */
public class Releve<T> {
    private final T valeur;
    private final String source;

    public Releve(T valeur, String source) {
        this.valeur = valeur;
        this.source = source;
    }

    public T getValeur() {
        return valeur;
    }

    public String getSource() {
        return source;
    }
}
```

**Le fichier : `generique/Application.java`**

```java
import java.util.List;

public class Application {

    static <T> T dernier(List<T> valeurs) {
        return valeurs.get(valeurs.size() - 1);
    }

    public static void main(String[] args) {
        Releve<Integer> montant = new Releve<>(6200, "fichier");
        Releve<String> libelle = new Releve<>("Salon", "clavier");

        int deuxFois = montant.getValeur() * 2;
        System.out.println(deuxFois + ", " + montant.getSource());
        System.out.println(libelle.getValeur().toUpperCase() + ", " + libelle.getSource());

        System.out.println(dernier(List.of(4800, 6200, 780)));
        System.out.println(dernier(List.of("Informatique", "RH")));
    }
}
```

```bash
java generique/Application.java
```

```text
12400, fichier
SALON, clavier
780
RH
```

- Dans `Releve<Integer>`, chaque `T` devient `Integer`. Dans `Releve<String>`, il devient `String`. Aucun cast n'est nécessaire.
- Une méthode peut avoir son propre `<T>`, écrit avant le type du résultat, comme `dernier`.
- `T` vient de *type*. Dans `Map<K, V>`, `K` veut dire *key* (clé), et `V` *value* (valeur).

On appelle cela les **génériques**. Vous les lirez tous les jours dans `List<T>` et `Map<K, V>`. Vous en écrirez beaucoup plus rarement.

## 5. Erreurs fréquentes

| Message ou symptôme | Cause | Solution |
| --- | --- | --- |
| `... is not abstract and does not override abstract method ...` | Méthode du contrat oubliée | L'écrire dans la classe |
| `attempting to assign weaker access privileges; was public` | `public` oublié dans la classe | Écrire `public` devant la méthode |
| `ServiceTaux is abstract; cannot be instantiated` | `new ServiceTaux()` | Créer un objet d'une classe qui l'implémente |
| Un `HashSet` garde des doublons | `equals` ou `hashCode` absent | Écrire les deux |
| `contains` ne trouve pas un objet pourtant ajouté | Un champ a changé après l'ajout | Des champs `final` |

## 6. À vous de jouer

### Exercice 1 : deux façons d'annoncer

Créez une interface `Annonceur` avec une méthode `void annoncer(String message)`. Écrivez deux classes : `AnnonceurConsole` affiche le message, et `AnnonceurMemoire` le garde dans une liste. Écrivez ensuite une classe `Controle`, qui reçoit un `Annonceur` et annonce chaque montant supérieur à 5000. À quoi peut servir la version « mémoire » ?

<details>
<summary>Solution</summary>

```java
public interface Annonceur {
    void annoncer(String message);
}
```

```java
public class AnnonceurConsole implements Annonceur {

    @Override
    public void annoncer(String message) {
        System.out.println(message);
    }
}
```

```java
import java.util.ArrayList;
import java.util.List;

public class AnnonceurMemoire implements Annonceur {
    private final List<String> messages = new ArrayList<>();

    @Override
    public void annoncer(String message) {
        messages.add(message);
    }

    public List<String> getMessages() {
        return messages;
    }
}
```

```java
import java.util.List;

public class Controle {
    private final Annonceur annonceur;

    public Controle(Annonceur annonceur) {
        this.annonceur = annonceur;
    }

    public void verifier(List<Integer> montants) {
        for (int montant : montants) {
            if (montant > 5000) {
                annonceur.annoncer("À valider : " + montant);
            }
        }
    }
}
```

```java
import java.util.List;

public class Application {

    public static void main(String[] args) {
        List<Integer> montants = List.of(4800, 6200, 7000);

        new Controle(new AnnonceurConsole()).verifier(montants);

        AnnonceurMemoire memoire = new AnnonceurMemoire();
        new Controle(memoire).verifier(montants);
        System.out.println("Messages gardés : " + memoire.getMessages().size());
    }
}
```

```text
À valider : 6200
À valider : 7000
Messages gardés : 2
```

La version « mémoire » sert à **vérifier** le programme : on regarde quels messages ont été envoyés, sans lire l'écran. Le module 14 s'en servira.

</details>

### Exercice 2 : les doublons d'un import

Partez d'une liste de quatre dépenses, dont deux identiques. Construisez une nouvelle liste sans doublon, **en gardant l'ordre de départ**.

<details>
<summary>Indice</summary>

`add` d'un `HashSet` rend `false` quand la valeur y est déjà.

</details>

<details>
<summary>Solution</summary>

La classe `Depense` est celle de la partie 3, avec un `toString` en plus.

```java
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Application {

    static List<Depense> sansDoublon(List<Depense> depenses) {
        Set<Depense> dejaVues = new HashSet<>();
        List<Depense> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            if (dejaVues.add(depense)) {
                resultat.add(depense);
            }
        }
        return resultat;
    }

    public static void main(String[] args) {
        List<Depense> depenses = List.of(
            new Depense("Salon", 6200),
            new Depense("Écrans", 1500),
            new Depense("Salon", 6200),
            new Depense("Brochures", 780)
        );
        System.out.println(sansDoublon(depenses));
    }
}
```

```text
[Salon : 6200, Écrans : 1500, Brochures : 780]
```

**Une question à se poser dans la vraie vie :** deux dépenses au même libellé et au même montant sont-elles forcément la même ? Pas toujours. Une vraie application donne à chaque dépense un numéro unique, et compare ce numéro.

</details>

## 7. Vérifier ses acquis

1. Que contient une interface ?
2. Combien d'interfaces une classe peut-elle implémenter ? Et combien de classes mères peut-elle avoir ?
3. Que fait `equals` si on ne l'écrit pas ?
4. Pourquoi écrire `hashCode` en même temps que `equals` ?
5. Que veut dire `T` dans `Releve<T>` ?

<details>
<summary>Réponses</summary>

1. Une liste de méthodes à fournir, sans leur contenu.
2. Autant que nécessaire, mais une seule classe mère.
3. Elle compare les adresses, comme `==`.
4. `HashSet` et `HashMap` utilisent d'abord `hashCode` pour savoir où chercher.
5. Un type que l'on choisit au moment d'utiliser la classe.

</details>

## À retenir

- Une interface décrit un savoir-faire. Le programme dépend du contrat, et non d'une classe précise.
- `equals` et `hashCode` s'écrivent ensemble, avec les mêmes champs, de préférence `final`.
- `<T>` permet d'écrire une seule classe pour plusieurs types.

**Module suivant :** [les erreurs](../module-12/README.md). Que faire quand un montant est négatif, ou quand la personne tape n'importe quoi ?

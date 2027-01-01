# Module 3 : prendre une décision

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- exécuter une instruction seulement si une condition est vraie ;
- combiner plusieurs conditions ;
- comparer deux textes sans tomber dans le piège de `==` ;
- choisir entre `if` et `switch`.

**Avant de commencer :** faites le [module 2](../module-02/README.md).

## 1. Le problème de départ

**Le fichier : `SansDecision.java`**

```java
void main() {
    int budget = 12000;
    int depense = Integer.parseInt(IO.readln("Dépense : "));
    IO.println("Reste : " + (budget - depense));
    IO.println("Dépense acceptée");
}
```

```bash
java SansDecision.java
```

```text
Dépense : 15000
Reste : -3000
Dépense acceptée
```

Le reste est négatif, et le programme accepte quand même la dépense. Il fait **toujours la même chose**, quelles que soient les données. Il nous faut un moyen de dire : « si la dépense dépasse le budget, alors préviens ».

## 2. Poser une question : la comparaison

Une comparaison est une question dont la réponse est `true` (vrai) ou `false` (faux). C'est donc un `boolean`.

| Écriture | Question |
| --- | --- |
| `a == b` | `a` est-il égal à `b` ? |
| `a != b` | `a` est-il différent de `b` ? |
| `a < b` | `a` est-il plus petit que `b` ? |
| `a > b` | `a` est-il plus grand que `b` ? |
| `a <= b` | `a` est-il plus petit que `b`, ou égal ? |
| `a >= b` | `a` est-il plus grand que `b`, ou égal ? |

**Le fichier : `Comparaisons.java`**

```java
void main() {
    int budget = 12000;
    int depense = 4800;

    boolean depasse = depense > budget;
    IO.println("Dépasse : " + depasse);
    IO.println("Égal : " + (depense == budget));
    IO.println("Différent : " + (depense != budget));
}
```

```bash
java Comparaisons.java
```

```text
Dépasse : false
Égal : false
Différent : true
```

> [!IMPORTANT]
> `=` **range** une valeur dans une boîte. `==` **compare** deux valeurs. Les confondre est l'une des erreurs les plus courantes.

## 3. Décider : `if` et `else`

`if` veut dire « si », et `else` veut dire « sinon » :

**Le fichier : `AvecDecision.java`**

```java
void main() {
    int budget = 12000;
    int depense = Integer.parseInt(IO.readln("Dépense : "));

    if (depense > budget) {
        IO.println("Refusée : il manque " + (depense - budget));
    } else {
        IO.println("Acceptée : il reste " + (budget - depense));
    }
}
```

```bash
java AvecDecision.java
```

```text
Dépense : 15000
Refusée : il manque 3000
```

```text
Dépense : 4800
Acceptée : il reste 7200
```

Java calcule la condition entre parenthèses. Si elle est vraie, il exécute le premier bloc. Sinon, il exécute le second. **Jamais les deux.** Le bloc `else` est facultatif.

### Plus de deux cas : `else if`

**Le fichier : `Niveaux.java`**

```java
void main() {
    int depense = Integer.parseInt(IO.readln("Dépense : "));

    if (depense >= 5000) {
        IO.println("À valider par la direction");
    } else if (depense >= 1000) {
        IO.println("À valider par le responsable");
    } else {
        IO.println("Acceptée sans validation");
    }
}
```

```bash
java Niveaux.java
```

```text
Dépense : 6200
À valider par la direction
```

Java essaie les conditions **de haut en bas et s'arrête à la première qui est vraie**. L'ordre compte donc beaucoup. Si l'on commençait par `depense >= 1000`, une dépense de 6200 irait au responsable, et la direction ne la verrait jamais.

### Deux pièges

**Oublier les accolades.** Java les accepte absentes, mais le `if` ne concerne alors que l'instruction qui suit :

**Le fichier : `Accolades.java`**

```java
void main() {
    int depense = 100;
    if (depense > 1000)
        IO.println("Grosse dépense");
        IO.println("Prévenir la direction");
}
```

```bash
java Accolades.java
```

```text
Prévenir la direction
```

Malgré l'indentation, la seconde ligne s'exécute toujours. **Mettez des accolades, même pour une seule instruction.**

**Ajouter un point-virgule après la condition.** `if (depense > 1000);` se termine aussitôt : le bloc qui suit s'exécute dans tous les cas.

## 4. Combiner plusieurs conditions

| Écriture | Se lit | Vrai quand |
| --- | --- | --- |
| `a && b` | a **et** b | les deux sont vraies |
| `a \|\| b` | a **ou** b | au moins une est vraie |
| `!a` | **non** a | `a` est fausse |

**Le fichier : `Combiner.java`**

```java
void main() {
    int age = Integer.parseInt(IO.readln("Âge : "));
    boolean etudiant = true;

    if (age >= 12 && age <= 17) {
        IO.println("Adolescent");
    }
    if (age < 12 || etudiant) {
        IO.println("Tarif réduit");
    }
    if (!etudiant) {
        IO.println("Plein tarif");
    }
}
```

```bash
java Combiner.java
```

```text
Âge : 15
Adolescent
Tarif réduit
```

En mathématiques, on écrit `12 <= age <= 17`. **Java le refuse** : il faut deux comparaisons, reliées par `&&`.

### `&&` passe avant `||`

Comme `*` passe avant `+`, `&&` passe avant `||`. Pour ne pas avoir à y penser, mettez des parenthèses : `(a && b) || c`.

### Java s'arrête dès qu'il connaît la réponse

**Le fichier : `Prudence.java`**

```java
void main() {
    int total = 4800;
    int quantite = 0;

    if (quantite != 0 && total / quantite > 1000) {
        IO.println("Produit cher");
    } else {
        IO.println("Pas de calcul possible, ou produit bon marché");
    }
}
```

```bash
java Prudence.java
```

```text
Pas de calcul possible, ou produit bon marché
```

Diviser par zéro arrête normalement le programme. Ici, `quantite != 0` est faux : la réponse de `&&` est donc déjà connue, et Java ne fait pas la division. Placez toujours la condition qui protège **en premier**.

## 5. Comparer des textes : `equals`

**Le fichier : `ComparerTextes.java`**

```java
void main() {
    String reponse = IO.readln("Continuer ? ");

    IO.println("Avec == : " + (reponse == "oui"));
    IO.println("Avec equals : " + reponse.equals("oui"));
}
```

```bash
java ComparerTextes.java
```

```text
Continuer ? oui
Avec == : false
Avec equals : true
```

On a bien tapé « oui », et `==` répond `false` !

**Pourquoi ?** Une variable `int` contient le nombre lui-même. Une variable `String` contient seulement **l'endroit** où se trouve le texte, comme une adresse. `==` compare les deux adresses. `equals` va voir les deux textes et compare leurs lettres.

**La règle :** pour les nombres, `char` et `boolean`, utilisez `==`. Pour un `String`, utilisez `equals`.

Le piège est sournois, car `==` donne parfois le bon résultat par hasard. Pour ignorer les majuscules, il existe aussi `reponse.equalsIgnoreCase("oui")`. Le module 7 revient sur cette idée d'adresse.

## 6. Choisir entre deux valeurs : `? :`

Quand on veut seulement choisir une valeur, un `if` est long. L'opérateur `? :` tient sur une ligne :

**Le fichier : `Choisir.java`**

```java
void main() {
    int nombre = Integer.parseInt(IO.readln("Nombre de dépenses : "));
    String mot = nombre > 1 ? "dépenses" : "dépense";
    IO.println(nombre + " " + mot);
}
```

```bash
java Choisir.java
```

```text
Nombre de dépenses : 5
5 dépenses
```

On lit : « `nombre` est-il plus grand que 1 ? Si oui, `"dépenses"`, sinon `"dépense"`. » Gardez-le pour les cas simples. Deux `? :` l'un dans l'autre deviennent illisibles.

## 7. Comparer une valeur à une liste de cas : `switch`

**La difficulté.** Quand on compare toujours la même variable, les `else if` se répètent :

```java
if (jour == 1) {
    IO.println("Lundi");
} else if (jour == 2) {
    IO.println("Mardi");
} else if (jour == 3) {
    ...
```

`switch` écrit la variable une seule fois, puis la liste des cas :

**Le fichier : `Jours.java`**

```java
void main() {
    int jour = Integer.parseInt(IO.readln("Jour, de 1 à 7 : "));

    switch (jour) {
        case 1:
            IO.println("Lundi : réunion du budget");
            break;
        case 5:
            IO.println("Vendredi : envoi du rapport");
            break;
        case 6:
        case 7:
            IO.println("Week-end");
            break;
        default:
            IO.println("Journée normale");
            break;
    }
}
```

```bash
java Jours.java
```

```text
Jour, de 1 à 7 : 7
Week-end
```

- **`case 1:`** donne une valeur possible.
- **`break;`** sort du `switch`.
- **`case 6:` suivi de `case 7:`** réunit deux cas.
- **`default:`** s'exécute si aucun cas ne correspond.

`switch` marche avec les entiers, les `char` et les `String`. Avec un `String`, il compare les lettres, comme `equals`.

### L'oubli de `break`

**Le fichier : `OubliBreak.java`**

```java
void main() {
    int jour = 1;
    switch (jour) {
        case 1:
            IO.println("Lundi");
        case 2:
            IO.println("Mardi");
            break;
        default:
            IO.println("Autre jour");
            break;
    }
}
```

```bash
java OubliBreak.java
```

```text
Lundi
Mardi
```

Sans `break`, Java continue dans le cas suivant. Beaucoup de bugs viennent de là. Les versions récentes de Java proposent une écriture qui supprime ce piège : vous la découvrirez dans le [module 2 de JavaModerne](../../gestion-budget/cours/module-02/README.md). Mais la forme ci-dessus est partout dans le code existant, et il faut savoir la lire.

### `if` ou `switch` ?

| Situation | Choix |
| --- | --- |
| Comparer une variable à des valeurs précises | `switch` |
| Tester un intervalle, comme `depense >= 1000` | `if` |
| Combiner plusieurs conditions | `if` |
| Deux cas seulement | `if` |

## 8. Erreurs fréquentes

| Message ou symptôme | Cause | Solution |
| --- | --- | --- |
| `incompatible types: int cannot be converted to boolean` | `if (a = 5)` | Écrire `==` |
| `bad operand types for binary operator '<='` | `12 <= age <= 17` | `age >= 12 && age <= 17` |
| `'else' without 'if'` | Accolade ou point-virgule mal placé | Vérifier les blocs `{ }` |
| Deux textes identiques jugés différents | `==` entre deux `String` | Utiliser `equals` |
| Plusieurs cas s'exécutent | `break` oublié | Ajouter `break;` |

## 9. À vous de jouer

### Exercice 1 : la catégorie d'âge

Demandez un âge, puis affichez « Enfant » avant 12 ans, « Adolescent » de 12 à 17 ans, et « Adulte » à partir de 18 ans. Testez avec 11, 12, 17 et 18 : les erreurs se cachent presque toujours aux limites.

<details>
<summary>Solution</summary>

```java
void main() {
    int age = Integer.parseInt(IO.readln("Âge : "));

    if (age < 12) {
        IO.println("Enfant");
    } else if (age < 18) {
        IO.println("Adolescent");
    } else {
        IO.println("Adulte");
    }
}
```

```text
Âge : 17
Adolescent
```

Dans le `else if`, inutile de vérifier `age >= 12` : si Java arrive là, c'est que l'âge n'est pas inférieur à 12.

</details>

### Exercice 2 : un menu

Affichez ce menu, lisez le choix, puis répondez avec un `switch`. Un choix inconnu affiche « Choix inconnu ».

```text
1. Ajouter une dépense
2. Voir le total
3. Quitter
Votre choix : 2
Total : 13400
```

<details>
<summary>Solution</summary>

```java
void main() {
    IO.println("1. Ajouter une dépense");
    IO.println("2. Voir le total");
    IO.println("3. Quitter");
    String choix = IO.readln("Votre choix : ");

    switch (choix) {
        case "1":
            IO.println("Dépense ajoutée");
            break;
        case "2":
            IO.println("Total : 13400");
            break;
        case "3":
            IO.println("Au revoir");
            break;
        default:
            IO.println("Choix inconnu");
            break;
    }
}
```

On garde ici le choix sous forme de texte. Si la personne tape « a », le programme répond « Choix inconnu » au lieu de s'arrêter.

</details>

### Exercice 3 : le plafond de mini-budget

Chaque département a un plafond : 12000 pour Informatique, 7000 pour Commercial et 2000 pour RH. Pour un département inconnu, le plafond est 0. Demandez le département et le montant, puis dites si la dépense dépasse le plafond, et de combien :

```text
Département : Commercial
Montant : 7600
Dépassement de 600
```

<details>
<summary>Indice</summary>

Déclarez `int plafond;` avant le `switch`, et donnez-lui une valeur dans chaque cas. Ensuite, un `if` suffit.

</details>

<details>
<summary>Solution</summary>

```java
void main() {
    String departement = IO.readln("Département : ");
    int montant = Integer.parseInt(IO.readln("Montant : "));

    int plafond;
    switch (departement) {
        case "Informatique":
            plafond = 12000;
            break;
        case "Commercial":
            plafond = 7000;
            break;
        case "RH":
            plafond = 2000;
            break;
        default:
            plafond = 0;
            break;
    }

    if (montant > plafond) {
        IO.println("Dépassement de " + (montant - plafond));
    } else {
        IO.println("Dans le budget");
    }
}
```

Sans le cas `default`, Java refuserait de compiler : `plafond` pourrait rester sans valeur.

</details>

## 10. Vérifier ses acquis

1. Quelle est la différence entre `=` et `==` ?
2. Que vaut `5 > 3 && 2 > 4` ? Et `5 > 3 || 2 > 4` ?
3. Pourquoi ne faut-il pas comparer deux `String` avec `==` ?
4. Dans une suite de `if`, `else if`, `else`, combien de blocs s'exécutent ?
5. Que se passe-t-il si l'on oublie `break` dans un `case` ?

<details>
<summary>Réponses</summary>

1. `=` range une valeur, `==` compare deux valeurs.
2. `false`, puis `true`.
3. `==` compare l'endroit où se trouvent les textes, et non leurs lettres.
4. Un seul : le premier dont la condition est vraie, ou le `else`.
5. Java continue dans le cas suivant.

</details>

## À retenir

- `if` exécute un bloc seulement si sa condition est vraie.
- Dans une suite de conditions, l'ordre compte : Java s'arrête à la première qui est vraie.
- On compare des nombres avec `==`, et des textes avec `equals`.

**Module suivant :** [répéter](../module-04/README.md). Votre programme traitera cent dépenses aussi facilement qu'une seule.

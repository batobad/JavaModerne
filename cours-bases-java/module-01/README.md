# Module 1 : premiers pas

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- expliquer pourquoi Java existe ;
- installer Java et IntelliJ, puis lancer un programme ;
- écrire un programme qui affiche du texte ;
- écrire un code que les autres peuvent lire ;
- comprendre un message d'erreur et corriger le programme.

**Avant de commencer :** rien. Il suffit de savoir créer un fichier et un dossier sur votre ordinateur.

Les programmes de ce module sont [dans ce dossier](.). Le mieux est de les taper vous-même : on apprend beaucoup en faisant des fautes de frappe, puis en les corrigeant.

## 1. Qu'est-ce qu'un programme ?

Un **programme** est une suite d'instructions que l'ordinateur exécute, comme une recette que l'on suit étape par étape.

L'ordinateur ne comprend que des nombres, le **langage machine**. Personne ne veut écrire un programme ainsi. On écrit donc dans un **langage de programmation**, avec des mots, et un outil le traduit. Le texte que l'on écrit s'appelle le **code source**.

Java est l'un de ces langages. On l'utilise beaucoup pour les applications d'entreprise : banques, sites de vente, gestion de budget.

## 2. Pourquoi Java existe-t-il ?

**La difficulté.** Windows, Linux et macOS n'exécutent pas les mêmes programmes. Au début des années 1990, on traduisait souvent un programme pour un seul système. Pour trois systèmes, il fallait trois traductions, et souvent des morceaux de code différents à écrire et à corriger.

**L'idée de Java**, présenté en 1995 : ne pas traduire directement pour un système. On traduit une seule fois, vers un langage intermédiaire appelé **bytecode**. Sur chaque ordinateur, un programme nommé **machine virtuelle Java**, ou **JVM**, exécute ce bytecode.

```mermaid
flowchart LR
    A["Votre code<br>Bienvenue.java"] -->|compilation| B["Bytecode<br>Bienvenue.class"]
    B --> C["JVM sur Windows"]
    B --> D["JVM sur Linux"]
    B --> E["JVM sur macOS"]
```

Imaginez un film. Au lieu de fabriquer un film différent pour chaque marque de télévision, on fabrique un seul film, et chaque télévision a son lecteur.

| Avant | Avec Java |
| --- | --- |
| Une traduction par système | Une seule traduction, le bytecode |
| Du code souvent différent d'un système à l'autre | Le même code partout |

**Ce que Java ne règle pas :** il faut une JVM sur chaque ordinateur, et assez récente pour votre programme. Le résultat peut aussi changer un peu d'un système à l'autre, par exemple pour les accents dans le terminal.

## 3. Installer Java 25

Pour écrire des programmes, il faut le **JDK** (*Java Development Kit*). Il contient :

- le **compilateur**, `javac`, qui traduit votre code en bytecode ;
- la **JVM**, que l'on démarre avec la commande `java` ;
- des milliers d'outils déjà écrits, comme celui qui affiche un texte.

Ce cours utilise **Java 25**, une version prise en charge pendant plusieurs années.

### Le plus simple : télécharger l'installateur

Plusieurs organismes proposent gratuitement le JDK. Pour ce cours, ils se valent : choisissez-en un seul.

| Votre ordinateur | Eclipse Temurin (conseillé) | Oracle JDK |
| --- | --- | --- |
| Windows | [Télécharger le `.msi`](https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5.1%2B2/OpenJDK25U-jdk_x64_windows_hotspot_25.0.5.1_2.msi) | [Télécharger le `.msi`](https://download.oracle.com/java/25/latest/jdk-25_windows-x64_bin.msi) |
| Mac avec une puce Apple | [Télécharger le `.pkg`](https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5.1%2B2/OpenJDK25U-jdk_aarch64_mac_hotspot_25.0.5.1_2.pkg) | [Télécharger le `.dmg`](https://download.oracle.com/java/25/latest/jdk-25_macos-aarch64_bin.dmg) |
| Mac avec un processeur Intel | [Télécharger le `.pkg`](https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5.1%2B2/OpenJDK25U-jdk_x64_mac_hotspot_25.0.5.1_2.pkg) | [Télécharger le `.dmg`](https://download.oracle.com/java/25/latest/jdk-25_macos-x64_bin.dmg) |
| Autre système, ou version plus récente | [Page de Temurin](https://adoptium.net/temurin/releases/) | [Page d'Oracle](https://www.oracle.com/java/technologies/downloads/) |

Eclipse Temurin est gratuit et libre. Oracle JDK est gratuit pour apprendre ; en entreprise, lisez d'abord sa licence.

Avec Eclipse Temurin sous Windows :

1. Ouvrez le fichier `.msi` téléchargé.
2. Gardez l'option **Add to PATH**, déjà cochée. Elle permet au terminal de trouver la commande `java`.
3. Cliquez sur **Next**, puis sur **Install** et **Finish**.

> [!WARNING]
> **Ne téléchargez pas Java sur java.com.** Ce site propose Java 8 pour les personnes qui veulent seulement lancer d'anciennes applications. Pour apprendre à programmer, il vous faut un **JDK 25**. Si vous passez par une page de téléchargement, vérifiez que vous avez choisi **JDK** et la version **25**.

### Autre possibilité : une commande

Si vous êtes à l'aise avec le terminal, une seule commande suffit :

| Système | Commande |
| --- | --- |
| Windows | `winget install Microsoft.OpenJDK.25` |
| macOS, avec [Homebrew](https://brew.sh) | `brew install --cask temurin@25` |
| Ubuntu 24.04 | `sudo apt update`, puis `sudo apt install openjdk-25-jdk` |

Sous Windows, cette commande installe le JDK de Microsoft. Il convient tout aussi bien.

### Vérifier l'installation

Ouvrez un **terminal**, la fenêtre où l'on tape des commandes. Sous Windows, cherchez « PowerShell » dans le menu Démarrer. S'il était déjà ouvert pendant l'installation, fermez-le et rouvrez-le. Tapez :

```bash
java -version
```

La première ligne doit contenir le nombre **25**. La suite change selon votre installation :

```text
openjdk version "25.0.5.1" 2026-11-17
```

**Le nombre n'est pas 25, ou `java` n'est pas reconnu ?** Fermez puis rouvrez le terminal. Si cela ne suffit pas, une autre version de Java est sans doute installée. Désinstallez-la si vous n'en avez plus besoin, puis réinstallez le JDK 25.

**Sous Windows,** tapez aussi `chcp 65001` au début de chaque session. Sans cela, les accents peuvent s'afficher mal.

## 4. Choisir et installer son IDE

**La difficulté.** On peut écrire du Java dans le Bloc-notes. Mais rien n'y signale une faute de frappe, et il faut passer par une autre fenêtre pour lancer le programme.

**Ce qu'un IDE change.** Un **IDE** est un éditeur fait pour les développeurs. Il souligne les erreurs pendant que vous tapez, complète les mots et lance le programme en un clic. Presque tous les développeurs Java en utilisent un.

Trois IDE gratuits sont très utilisés, et vous pouvez choisir celui que vous voulez :

| IDE | Télécharger |
| --- | --- |
| **IntelliJ IDEA** | [Page de JetBrains](https://www.jetbrains.com/idea/download/) |
| **Eclipse** | [Page d'Eclipse](https://www.eclipse.org/downloads/packages/), puis « Eclipse IDE for Java Developers » |
| **Apache NetBeans** | [Page de NetBeans](https://netbeans.apache.org/front/main/download/) |

**Ce cours se concentre sur IntelliJ IDEA** : les étapes détaillées sont données pour lui. Si vous débutez, prenez-le. Si vous préférez Eclipse ou NetBeans, le code Java est exactement le même. Seuls les menus changent, et vous pouvez toujours lancer les exemples dans le terminal.

### Installer IntelliJ IDEA

1. Ouvrez la page [Télécharger IntelliJ IDEA](https://www.jetbrains.com/idea/download/).
2. Vérifiez que votre système est choisi : Windows, macOS ou Linux. Prenez la version **2025.2 ou une plus récente**.
3. Cliquez sur **Download**, puis ouvrez le fichier téléchargé. Sous Windows, c'est un fichier `.exe`.
4. Suivez les étapes de l'installation. Vous pouvez garder tous les choix proposés.
5. Ouvrez IntelliJ depuis le menu Démarrer de Windows, ou depuis vos applications.

IntelliJ active au début un essai de 30 jours de ses fonctions payantes. Ensuite, les fonctions de base restent gratuites, et elles suffisent pour ce cours.

IntelliJ n'installe pas Java à votre place : gardez bien le JDK 25 de la partie 3.

## 5. Votre premier programme

Voici le programme. **Le fichier : `Bienvenue.java`**

```java
void main() {
    IO.println("Bienvenue dans le monde Java !");
}
```

> [!IMPORTANT]
> **Commencez toujours par créer un projet Java dans IntelliJ.** Ne créez pas un dossier vide pour l'ouvrir ensuite : IntelliJ ne saurait pas qu'il doit contenir du Java. En créant le projet, vous lui indiquez le JDK, et il prépare le dossier `src`, où vont vos programmes.

Suivez les étapes une par une. L'explication, mot par mot, vient juste après.

### Créer le projet et le programme

1. Sur l'écran d'accueil, cliquez sur **New Project**. Si un projet est déjà ouvert, choisissez **File > New > Project**.
2. Dans le menu de gauche, choisissez **Java**. Les réglages du projet s'affichent au centre. Suivez-les de haut en bas.
3. **Name** : donnez un nom au projet, par exemple `bases-java`.
4. **Location** : c'est le dossier où le projet sera créé. Gardez celui qu'IntelliJ propose.
5. Sur la ligne **Build system**, trois choix apparaissent : IntelliJ, Maven et Gradle. **Choisissez IntelliJ.**

   Maven et Gradle servent surtout aux projets qui utilisent du code écrit par d'autres. Ils ajoutent des fichiers à comprendre, dont vous n'avez pas besoin pour débuter. Vous utiliserez Maven au module 14.

6. **JDK** : vérifiez que la version affichée est celle que vous avez installée, la **25** pour ce cours. Si elle n'est pas dans la liste, choisissez **Add JDK from Disk** et indiquez le dossier où vous l'avez installée.
7. Cliquez sur **Create**. Si une case **Add sample code** apparaît, décochez-la avant : elle ajoute un programme d'exemple. Selon les versions et les choix, elle n'est pas toujours affichée.
8. À gauche, ouvrez le projet : il contient un dossier `src`, de couleur bleue.
9. Faites un clic droit sur `src`, puis choisissez **New > Java Compact File**, et non *Java Class*. Écrivez `Bienvenue`.
10. IntelliJ a déjà écrit `void main()` et ses deux accolades. **Entre les accolades**, tapez l'instruction qui affiche le message :

    ```java
    IO.println("Bienvenue dans le monde Java !");
    ```

11. Cliquez sur le triangle vert à côté de `main`.

Si votre fichier commence par `public class Bienvenue`, vous avez choisi *Java Class*. *Java Class* crée une classe vide, dont nous n'avons pas besoin avant le module 7. Effacez tout, et tapez les trois lignes du programme ci-dessus.

<details>
<summary>« Java Class » et « Java Compact File » n'apparaissent pas dans le menu New ?</summary>

Vous avez sans doute ouvert un dossier vide au lieu de créer un projet. Vous pouvez garder ce dossier :

1. Faites un clic droit dessus, choisissez **New > Directory** et écrivez `src`.
2. Faites un clic droit sur `src`, puis choisissez **Mark Directory as > Sources Root**. Le dossier devient bleu.
3. Dans **File > Project Structure > Project**, vérifiez que **SDK** indique la version 25.
4. Faites un clic droit sur `src`, puis **New** : les deux choix sont là.

</details>

### Le résultat

Le texte s'affiche en bas de la fenêtre :

```text
Bienvenue dans le monde Java !
```

Vous venez d'écrire votre premier programme Java.

### Sans IntelliJ, dans le terminal

Les autres exemples de ce module montrent aussi la commande à taper, car elle est la même pour tout le monde. Essayez-la une fois : allez dans le dossier qui contient `Bienvenue.java` avec la commande `cd`, puis tapez :

```bash
java Bienvenue.java
```

Dans IntelliJ, un clic droit sur `src`, puis **Open In > Terminal**, ouvre le terminal au bon endroit.

> [!TIP]
> Avec le Bloc-notes de Windows, choisissez le type « Tous les fichiers » en enregistrant. Le fichier doit s'appeler `Bienvenue.java`, et non `Bienvenue.java.txt`.

### Lire le programme mot par mot

- **`void main()`** annonce le début du programme. Java cherche toujours `main`, qui veut dire « principal », et commence là. Le mot `void` veut dire « vide » : `main` ne donne pas de résultat. Le module 6 l'explique en détail.
- **`{` et `}`** entourent les instructions, comme la première et la dernière page d'un chapitre.
- **`IO.println(...)`** affiche ce qui est entre les parenthèses, puis passe à la ligne. `IO` vient de *input/output*, « entrée et sortie ». `println` vient de *print line*, « afficher une ligne ».
- **`"Bienvenue dans le monde Java !"`** est un texte. Les guillemets droits `"` disent où il commence et où il finit. Ils ne s'affichent pas.
- **`;`** termine l'instruction, comme un point termine une phrase.

### Plusieurs instructions

Java exécute les instructions **dans l'ordre, de haut en bas**. **Le fichier : `Affichage.java`**

```java
void main() {
    IO.print("Budget ");
    IO.print("2025");
    IO.println();
    IO.println("Informatique");
    IO.println("Commercial");
}
```

```bash
java Affichage.java
```

```text
Budget 2025
Informatique
Commercial
```

`IO.print` affiche sans passer à la ligne : `Budget` et `2025` restent donc ensemble. `IO.println()`, avec des parenthèses vides, passe seulement à la ligne.

**À essayer :** échangez deux lignes et relancez le programme. Que se passe-t-il ?

## 6. Que se passe-t-il quand on lance le programme ?

Quand vous cliquez sur le triangle vert, ou tapez `java Bienvenue.java`, deux choses se passent à la suite. Dans le terminal, on peut les faire séparément.

**Étape 1, la compilation.** `javac` lit votre code, vérifie qu'il est correct, puis le traduit :

```bash
javac Bienvenue.java
```

S'il n'y a pas d'erreur, rien ne s'affiche. Un nouveau fichier est apparu : `Bienvenue.class`. C'est le bytecode.

**Étape 2, l'exécution.** La JVM lit le bytecode et exécute les instructions :

```bash
java Bienvenue
```

```text
Bienvenue dans le monde Java !
```

Cette fois, on écrit `Bienvenue` sans `.java` et sans `.class`.

| Commande | Ce qu'elle fait | Fichier créé |
| --- | --- | --- |
| `javac Bienvenue.java` | Compile | `Bienvenue.class` |
| `java Bienvenue` | Exécute le bytecode | Aucun |
| `java Bienvenue.java` | Compile en mémoire, puis exécute | Aucun |

**Que faut-il utiliser ?** IntelliJ fait les deux étapes pour vous. Dans le terminal, `java Bienvenue.java` suffit. Les deux étapes restent utiles à connaître, car une erreur peut arriver pendant l'une ou pendant l'autre. La partie 8 le montre.

Supprimez maintenant `Bienvenue.class` : il ne sert plus.

## 7. Écrire un code que les autres peuvent lire

**La difficulté.** Java accepte ce programme, qui marche :

```java
void main(){IO.println("Informatique");IO.println("RH");}
```

Mais on relit un programme bien plus souvent qu'on ne l'écrit. Avec cent lignes de ce genre, trouver une erreur devient très long. Les développeurs suivent donc des règles communes.

### L'indentation

L'**indentation** est l'espace au début d'une ligne. Elle montre ce qui est à l'intérieur de quoi :

- une instruction par ligne ;
- quatre espaces de plus après chaque `{` ;
- `{` à la fin de la ligne, et `}` seule sur la sienne.

Java ne regarde pas l'indentation. Elle sert seulement aux humains.

### Les noms

| Élément | Règle | Exemple |
| --- | --- | --- |
| Fichier et classe | Une majuscule au début de chaque mot | `RapportBudget` |
| Variable et méthode | Pareil, mais la première lettre est minuscule | `totalPrix`, `afficherMenu` |
| Constante | Tout en majuscules, avec `_` entre les mots | `TAUX_TVA` |

Les classes, les variables, les méthodes et les constantes arrivent dans les modules suivants. Pour l'instant, retenez la première ligne du tableau.

Dans un nom, évitez les accents et n'utilisez pas d'espace. **Java distingue les majuscules des minuscules :** `main` et `Main` sont deux noms différents.

### Les commentaires

Un **commentaire** est une note pour le lecteur. Java l'ignore. **Le fichier : `Commentaires.java`**

```java
// Affiche les départements de l'entreprise.
void main() {
    IO.println("Informatique"); // Le premier département
    // IO.println("Commercial");
    /*
     * Ce commentaire
     * tient sur plusieurs lignes.
     */
    IO.println("RH");
}
```

```bash
java Commentaires.java
```

```text
Informatique
RH
```

- `//` met en commentaire la fin de la ligne.
- `/*` et `*/` entourent un commentaire sur plusieurs lignes.
- `Commercial` ne s'affiche pas : son instruction est dans un commentaire.

**Un bon commentaire dit pourquoi, pas quoi.** `// Affiche RH`, à côté de `IO.println("RH");`, n'apprend rien. `// La paie n'accepte que l'ancien nom du département` évite une erreur.

## 8. Lire un message d'erreur

Tout le monde fait des erreurs, tous les jours, même après vingt ans de métier. La différence, c'est de savoir lire le message.

### Une erreur de compilation

Dans ce programme, il manque un point-virgule. **Le fichier : `pannes/PointVirgule.java`**

```java
void main() {
    IO.println("Ordinateurs : 4800")
    IO.println("Salon : 6200");
}
```

```bash
java pannes/PointVirgule.java
```

```text
pannes/PointVirgule.java:2: error: ';' expected
    IO.println("Ordinateurs : 4800")
                                    ^
1 error
error: compilation failed
```

Le message est en anglais, mais il a toujours la même forme :

| Partie | Ce qu'elle dit |
| --- | --- |
| `pannes/PointVirgule.java` | Le fichier |
| `2` | La ligne |
| `';' expected` | Le problème : « `;` attendu » |
| `^` | L'endroit où Java a remarqué le problème |

Java vérifie **tout le programme avant de commencer**. C'est pourquoi rien ne s'est affiché, pas même la ligne correcte.

**Et dans IntelliJ ?** L'endroit est souligné en rouge avant même de lancer le programme. Passez la souris dessus pour lire le même genre de message.

### La méthode en quatre étapes

1. **Lisez la première erreur seulement.** Une faute en provoque parfois plusieurs autres.
2. **Allez à la ligne indiquée.** Si elle semble correcte, regardez la fin de la ligne précédente.
3. **Corrigez une seule chose.**
4. **Relancez le programme.**

### Les messages les plus courants

| Message | Traduction | Cause fréquente |
| --- | --- | --- |
| `';' expected` | `;` attendu | Point-virgule oublié |
| `unclosed string literal` | Texte non fermé | Guillemet oublié |
| `cannot find symbol` | Nom introuvable | Faute de frappe, ou majuscule oubliée |
| `reached end of file while parsing` | Fin du fichier atteinte trop tôt | `}` oubliée |
| `Could not find or load main class` | Programme introuvable | Mauvais dossier, ou mauvais nom de fichier |

### Une erreur pendant l'exécution

Parfois, le code est bien écrit, mais une instruction est impossible. Ici, on divise par zéro. **Le fichier : `Arret.java`**

```java
void main() {
    IO.println("Avant");
    IO.println(10 / 0);
    IO.println("Après");
}
```

```bash
java Arret.java
```

```text
Avant
Exception in thread "main" java.lang.ArithmeticException: / by zero
	at Arret.main(Arret.java:3)
```

La compilation a réussi, donc le programme a démarré et affiché `Avant`. Il s'est arrêté à la ligne 3, et `Après` ne s'affiche jamais. Le message donne le problème, `/ by zero` (« division par zéro »), puis l'endroit, `Arret.java:3`.

| | Erreur de compilation | Erreur d'exécution |
| --- | --- | --- |
| Quand ? | Avant le démarrage | Pendant que le programme tourne |
| Qui la trouve ? | Le compilateur, toujours | Personne, tant que la ligne n'est pas exécutée |
| Exemple | `;` oublié | Division par zéro |

Le module 12 explique comment prévoir les erreurs d'exécution.

## 9. L'autre forme, que vous verrez partout

Dans les livres, sur Internet et dans les entreprises, le même programme ressemble souvent à ceci. **Le fichier : `BienvenueClassique.java`**

```java
public class BienvenueClassique {
    public static void main(String[] args) {
        System.out.println("Bienvenue dans le monde Java !");
    }
}
```

Il affiche exactement la même chose. Avant Java 25, sorti en 2025, cette forme était obligatoire. Un débutant devait donc recopier `public`, `class`, `static` et `String[] args` sans les comprendre, juste pour afficher une phrase.

La forme courte vous évite cela. **Ne cherchez pas à retenir la forme longue maintenant.** Vous l'écrirez à partir du module 7, et le module 8 explique chacun de ses mots. Pour l'instant, sachez seulement la reconnaître :

| Forme longue | Forme courte |
| --- | --- |
| `public class BienvenueClassique { ... }` | Rien à écrire |
| `public static void main(String[] args)` | `void main()` |
| `System.out.println(...)` | `IO.println(...)` |

## 10. À vous de jouer

Faites les exercices dans IntelliJ ou dans le terminal, comme vous préférez.

### Exercice 1 : se présenter

Écrivez un programme `MonProgramme.java` qui affiche votre prénom sur une ligne, puis « J'apprends Java. » sur la suivante.

<details>
<summary>Solution</summary>

```java
void main() {
    IO.println("Bonjour, je m'appelle Awa.");
    IO.println("J'apprends Java.");
}
```

```text
Bonjour, je m'appelle Awa.
J'apprends Java.
```

</details>

### Exercice 2 : l'en-tête du rapport de budget

Au fil de ce cours, vous allez construire **mini-budget**, une petite application qui suit les dépenses d'une entreprise. Voici sa première pierre.

Écrivez un programme `EnTete.java` qui affiche exactement ceci, avec un commentaire au début pour dire à quoi il sert :

```text
==============================
      RAPPORT DE BUDGET
==============================
Départements : Informatique, Commercial, RH
Nombre de dépenses : 5
```

<details>
<summary>Indice</summary>

Il faut cinq instructions, une par ligne. Les espaces au début d'un texte se mettent entre les guillemets.

</details>

<details>
<summary>Solution</summary>

```java
// Affiche l'en-tête du rapport de budget.
void main() {
    IO.println("==============================");
    IO.println("      RAPPORT DE BUDGET");
    IO.println("==============================");
    IO.println("Départements : Informatique, Commercial, RH");
    IO.println("Nombre de dépenses : 5");
}
```

</details>

### Exercice 3 : réparer trois programmes

Le dossier [pannes](pannes) contient trois programmes qui ne compilent pas. Téléchargez-les, ou recopiez-les ci-dessous dans un dossier `pannes`, **à côté** de `src` et non dedans : dans un projet, un seul fichier en panne peut empêcher de lancer les autres. Pour chacun, lancez-le depuis le terminal, lisez le message, puis corrigez le fichier. Essayez de ne pas chercher la faute dans le code avant d'avoir lu le message.

```java
void main() {
    IO.println("Rapport de budget);
}
```

```java
void main() {
    IO.printn("Total : 13400");
}
```

```java
void main() {
    IO.println("Dépenses");
    IO.println("Fin du rapport");
```

<details>
<summary>Solution de Panne1</summary>

```bash
java pannes/Panne1.java
```

```text
pannes/Panne1.java:2: error: unclosed string literal
    IO.println("Rapport de budget);
               ^
1 error
error: compilation failed
```

Le texte n'est pas fermé. Il manque un guillemet après `budget` : `IO.println("Rapport de budget");`

</details>

<details>
<summary>Solution de Panne2</summary>

```bash
java pannes/Panne2.java
```

```text
pannes/Panne2.java:2: error: cannot find symbol
    IO.printn("Total : 13400");
      ^
  symbol:   method printn(String)
  location: class IO
1 error
error: compilation failed
```

Java ne connaît pas `printn`. La ligne `symbol` donne le nom introuvable : il manque un `l`, et il faut écrire `println`.

</details>

<details>
<summary>Solution de Panne3</summary>

```bash
java pannes/Panne3.java
```

```text
pannes/Panne3.java:3: error: reached end of file while parsing
    IO.println("Fin du rapport");
                                 ^
1 error
error: compilation failed
```

Java est arrivé à la fin du fichier en attendant encore quelque chose. Il manque `}` sur une nouvelle ligne, à la fin. Le message montre la ligne 3, mais la correction se fait juste après.

</details>

## 11. Vérifier ses acquis

1. À quoi sert le bytecode ?
2. Quelle est la différence entre `javac` et `java` ?
3. Quelle est la différence entre `IO.print` et `IO.println` ?
4. Vrai ou faux : si l'indentation est mauvaise, Java refuse de compiler.
5. Un programme de dix lignes a une faute de frappe à la dernière. Les neuf premières s'exécutent-elles ?
6. Java annonce sept erreurs. Par laquelle commencez-vous ?

<details>
<summary>Réponses</summary>

1. C'est une traduction unique de votre code, que la JVM peut exécuter sur chaque système.
2. `javac` compile le code. `java` l'exécute. Avec un fichier `.java`, `java` fait les deux.
3. `IO.println` passe à la ligne après le texte, et `IO.print` non.
4. Faux. L'indentation sert aux humains.
5. Non. Java vérifie tout le programme avant de l'exécuter.
6. Par la première. Les autres disparaissent parfois avec elle.

</details>

## À retenir

- On écrit du code source, le compilateur le traduit en bytecode, et la JVM l'exécute.
- Un programme commence dans `main` et s'exécute de haut en bas.
- Un message d'erreur donne le fichier, la ligne et le problème. On commence par la première erreur.

**Module suivant :** [variables, types et calculs](../module-02/README.md). Vous y donnerez un nom à chaque valeur, pour ne plus la recopier partout.

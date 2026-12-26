# AUTOCAL - Le calculateur automatique

## À propos de ce document
Cette documentation est conçue pour être comprise même sans aucune notion de programmation. Elle couvre l'unité AUTOCAL ainsi que le langage de script MS-ES1 qui sert à la programmer.

Lisez ce document avec attention : toutes les notions décrites sont indispensables pour utiliser l'unité AUTOCAL.

## À propos de l'AUTOCAL
Le calculateur automatique AUTOCAL est une machine simple qui lit un script ligne par ligne et effectue des actions selon ces lignes. On peut donc programmer son comportement, lui faire faire des calculs et traiter des signaux. Il communique avec l'extérieur uniquement par signaux de redstone par radio (RoR) : la RoR lui fournit les valeurs à traiter, et il renvoie des signaux RoR à afficher ou destinés à commander des appareils récepteurs.

Le premier bouton est l'interrupteur marche/arrêt. À l'allumage, l'AUTOCAL démarre le script à la première ligne. Si le script se termine, si une erreur survient (sans l'option « ignorer les erreurs »), si la commande `shutdown` est utilisée ou si aucun programme n'est chargé, l'unité s'éteint automatiquement.

Le deuxième bouton est l'option « ignorer les erreurs ». La croix rouge signifie que l'option est désactivée : si le programme rencontre une erreur (commande inconnue, paramètres manquants ou incorrects, tout ce que le script ne sait pas traiter), l'unité s'éteint. Sinon, l'instruction fautive est simplement ignorée. Cela peut provoquer un comportement indéfini ou inattendu, même si c'est parfois sans importance. Il est conseillé de laisser cette option désactivée, car les erreurs évidentes du script sont alors plus faciles à trouver.

Le troisième bouton est l'option « redémarrage automatique ». Si l'unité s'éteint, quelle qu'en soit la raison, elle tente de redémarrer d'elle-même. On obtient ainsi une « boucle » simple : le même script recommence chaque fois qu'il se termine. Attention, cela efface toutes les variables enregistrées ; leur fonctionnement est expliqué plus loin.

Le quatrième bouton sert à envoyer le script. Le script se trouve dans le dossier d'installation de Minecraft, dans le dossier `geontmComputerUpload`, sous le nom `script.txt`. Cliquer sur ce bouton envoie le contenu de ce fichier à l'AUTOCAL.

Le cinquième bouton ouvre le fichier du script. S'il n'existe pas encore, le dossier et un script vide sont créés.

Le sixième bouton sert à récupérer un script. Le fichier `script.txt` existant est supprimé et remplacé par le script chargé dans l'AUTOCAL.

Pour programmer un AUTOCAL, il suffit donc d'ouvrir le fichier avec le bouton 5, d'écrire le programme, de l'envoyer à l'AUTOCAL avec le bouton 4, puis d'allumer l'unité avec le premier bouton.

## À propos de MS-ES1
Le script lu par l'AUTOCAL est écrit en *Machine Script - Equestrian Standard, Version 1*, ou MS-ES1. MS-ES1 propose des variables nommées, la comparaison de valeurs, les sauts (conditionnels ou non), l'évaluation d'expressions mathématiques et la lecture/écriture de signaux RoR. La vitesse de traitement des lignes dépend de la *vitesse d'horloge*, réglable dans le script. Elle indique le nombre de lignes traitées par tick : la vitesse par défaut de 1 correspond à 20 lignes par seconde (il y a 20 ticks dans une seconde). La vitesse maximale est fixée par le réglage serveur `AUTOCAL_MAX_CLOCK` (20 par défaut, soit 400 par seconde).

Exemple : `/ntmserver set AUTOCAL_MAX_CLOCK 10` -> Fixe la vitesse d'horloge maximale à 10.

## À propos de MS-ES v1.1
MS-ES v1.1 (ou MS-ES1 FEID, « premier jeu d'instructions étendu ») est la deuxième version publiée de l'interpréteur de scripts de l'AUTOCAL. Elle apporte plusieurs ajouts utiles : découpage de texte, sous-chaînes, pile et lecture de l'heure du monde. La pile permet par exemple une pile d'appels : les fonctions atteintes par saut peuvent désormais être imbriquées sans garder les derniers points de saut dans des variables dédiées. Le découpage et l'extraction de texte permettent de défaire un assemblage (concat), et donc de retrouver chaque coordonnée dans un texte qui en regroupe plusieurs. Un seul envoi RoR peut maintenant contenir des données sérialisées (plusieurs valeurs dans un même texte), que l'on peut enfin séparer à nouveau.

Les programmes écrits en MS-ES1 sont en grande partie compatibles avec les interpréteurs MS-ES1.1 ; MS-ES1.1 impose toutefois une limite de 256 caractères aux valeurs du tampon.

## À propos du tampon
Le tampon est un « emplacement » unique d'information, utilisable par de nombreuses commandes. Certaines commandes produisent un résultat enregistré dans le tampon, d'autres modifient son contenu, d'autres encore l'utilisent. Le contenu du tampon peut aussi être conservé dans une variable nommée, et une variable nommée peut être recopiée dans le tampon. Le tampon existe tant que l'AUTOCAL fonctionne ; s'il redémarre ou s'éteint, son contenu est perdu.

## À propos de la pile (v1.1)
La pile ressemble au tampon : il n'y en a qu'une par AUTOCAL et elle peut contenir n'importe quel texte. Mais là où le tampon ne garde qu'une valeur, la pile en garde jusqu'à 256. Elle suit le principe « dernier entré, premier sorti » : les valeurs ajoutées en dernier sont lues en premier. La pile accepte `push` (ajouter un élément), `pop` (lire et retirer un élément) et `peek` (lire sans retirer).

## À propos des variables
MS-ES1 permet d'enregistrer des variables nommées pour plus tard, sans limite de nombre. Toutes les variables sont du texte ; selon la commande et le contexte, ce texte peut être lu comme un nombre (entier ou décimal). Comme le tampon, les variables existent tant que le programme tourne ; si l'AUTOCAL s'éteint, elles sont toutes perdues.

## À propos de la substitution de variables
De nombreuses commandes acceptent la *substitution de variables* : une écriture particulière insère le contenu d'une ou plusieurs variables dans un paramètre. On peut ainsi utiliser rapidement une ou plusieurs variables dans la même instruction. La substitution s'écrit `$nom de la variable$` ; ce texte est remplacé par la valeur de la variable « nom de la variable ».

Exemple : `eval $val1$ + $val2$`, si `val1` vaut 4 et `val2` vaut 8, devient `eval 4 + 8`.

Cas particulier : le contenu du tampon est aussi accessible avec `$buffer$`. Une variable nommée « buffer » ne peut donc **pas** du tout être lue par substitution.

## À propos de la redstone par radio
La RoR a une limite : on ne peut pas envoyer plusieurs signaux sur le même canal pendant le même tick. Un signal envoyé ensuite sur le même canal dans le même tick remplace le précédent, sauf les signaux numériques (nombres entiers), qui s'additionnent (envoyer « 5 » et « 7 » dans le même tick crée le signal « 12 »). Comme la vitesse d'horloge de l'AUTOCAL permet en théorie plusieurs envois par tick sur un même canal, il peut être nécessaire de *terminer* les opérations de ce tick même s'il reste des cycles d'horloge. C'est le rôle de la commande `endtick`.

## Le script (commandes)

### Commentaires
Les lignes qui commencent par `# ` (dièse + espace) sont des commentaires et sont donc ignorées. Quand l'AUTOCAL en rencontre une, il la saute sans consommer de cycle d'horloge.

Exemple : `# Ceci est un commentaire` -> Une ligne qui ne fait rien, mais utile pour expliquer et annoter les autres commandes.

### nop
`nop` (aucune opération) consomme un cycle d'horloge sans autre effet. Utile seulement dans les cas particuliers où la synchronisation des cycles compte.

### clockspeed
`clockspeed <vitesse>` règle la vitesse d'horloge de l'AUTOCAL (nombre de lignes traitées par tick). Elle peut être changée n'importe où dans le script, mais il est en général plus pratique de la définir au début.

Exemple : `clockspeed 5` -> Règle la vitesse d'horloge à cinq lignes par tick (100 lignes par seconde).

### dest
`dest <nom>` crée une destination de saut. Avec les différents sauts, on peut faire revenir (ou avancer) l'AUTOCAL à ce point. Si une destination est atteinte par simple lecture de la ligne suivante et non par un saut, elle ne consomme pas de cycle d'horloge, comme un commentaire. Chaque destination doit avoir un nom unique ; si plusieurs portent le même nom, les dernières remplacent les premières.

Exemple : `dest start` -> Crée une destination nommée « start » ; tout saut vers « start » ramène le script à ce point.

### jmp
`jmp <destination>` fait passer le programme à la destination indiquée. Le saut a toujours lieu quand le script atteint cette instruction. Accepte la substitution de variables !

Exemple : `jmp start` -> Saute à la destination nommée « start ».
Exemple : `jmp $dest$` -> Saute à la destination dont le nom est le contenu de la variable « dest ».

### jmpif
`jmpif <destination>` fait passer le programme à la destination indiquée si le tampon contient `true`. Sinon, le programme continue à la ligne suivante, comme avec toute autre instruction. Accepte la substitution de variables !

Exemple :
`jmpif skip`
`nop`
`dest skip`
`nop`

-> Si le tampon vaut `true`, le programme saute à la destination « skip » et n'exécute que le second `nop`. Sinon, les deux `nop` sont exécutés.

### jmpnot
`jmpnot <destination>` fait passer le programme à la destination indiquée si le tampon ne contient **pas** `true`. C'est l'inverse de `jmpif`, prévu pour ceux qui ont l'habitude des instructions `if` des langages classiques. Accepte la substitution de variables !

Exemple :
`jmpnot skip` <- si
`nop`         <- alors
`jmp end`
`dest skip`
`nop`         <- sinon
`dest end`    <- fin

-> Avec deux sauts, l'un conditionnel et l'autre fixe, on reproduit la structure d'un bloc `if/else`. Si le tampon vaut `true`, le premier `nop` est exécuté. Sinon, c'est le second. Le deuxième saut (`jmp end`) permet de sauter la partie « sinon » après la partie « alors ».

### endtick
`endtick` arrête le script jusqu'au tick suivant. C'est important quand on envoie plusieurs signaux RoR à la suite sur le même canal, car un canal ne peut contenir qu'un signal par tick.

### shutdown
`shutdown` éteint l'AUTOCAL. Si le redémarrage automatique est actif, le script repart de zéro : toutes les variables et le tampon sont effacés. Sinon, l'AUTOCAL reste éteint jusqu'à ce qu'on le rallume à la main.

### load
`load <nom>` copie dans le tampon la valeur de la variable indiquée. Beaucoup de commandes travaillent directement sur le tampon ; avec la substitution, c'est donc le seul moyen de lire le contenu d'une variable.

Exemple : `load val` -> Si la variable « val » contient `5`, la valeur du tampon est remplacée par ce `5`.

### save
`save <nom>` enregistre la valeur du tampon dans la variable indiquée. C'est le seul moyen de modifier une variable et de garder une valeur pour plus tard en dehors du tampon.

Exemple : `save val` -> Si le tampon contient `12`, crée une variable « val » qui vaut `12`.

### buffer
`buffer <valeur>` écrit directement la valeur indiquée dans le tampon. Les commandes qui lisent le tampon peuvent ainsi recevoir des valeurs écrites dans le code.

Exemple :
`buffer Horseshoe`
`save item`

-> Met la valeur `Horseshoe` dans le tampon, puis l'enregistre dans la variable « item ».

### push (v1.1)
`push [valeur]` ajoute la valeur indiquée à la pile. Sans valeur, c'est le contenu du tampon qui est ajouté. La pile ne peut contenir que 256 valeurs ! Accepte la substitution de variables !

### pop (v1.1)
`pop` retire de la pile la dernière valeur ajoutée et l'écrit dans le tampon.

### peek (v1.1)
`peek` écrit dans le tampon la dernière valeur ajoutée à la pile, mais sans la retirer comme le ferait `pop`.

### eval
`eval [expression]` évalue une expression mathématique. En bref, cette fonction sait faire tout ce que comprend la calculatrice de NTM (celle qui s'ouvre avec N par défaut). L'expression est facultative : sans elle, c'est le contenu du tampon qui est évalué. `eval` produit des valeurs **décimales** et non des nombres **entiers** ; pour un signal RoR, le résultat doit donc être arrondi ! Le résultat est enregistré dans le tampon. Accepte la substitution de variables !

Exemple : `eval 4 + 5` -> Calcule « 4+5 » et enregistre `9` dans le tampon.
Exemple : `eval $val$ / 2` -> Divise la valeur de « val » par 2 et enregistre le résultat dans le tampon.

Exemple :
`load calc`
`eval`

-> Écrit la valeur de « calc » dans le tampon, puis la traite comme une expression mathématique. Si « calc » vaut `5+2`, `eval` écrit finalement `7` dans le tampon.

### evalr
`evalr [expression]` est identique à `eval`, mais arrondit le résultat à l'entier le plus proche. Les nombres entiers sont importants pour la RoR : les jauges, les afficheurs numériques et les récepteurs logiques ne gèrent pas les décimales.

### rounddown / floor
`rounddown` ou `floor` lit le contenu du tampon comme un nombre décimal, l'arrondit à l'entier **inférieur** et écrit le résultat dans le tampon.

Exemple : `rounddown` -> Si le tampon vaut `4.2`, il vaut ensuite `4`.
Exemple : `rounddown` -> Si le tampon vaut `4.6`, il vaut ensuite `4`.

### roundup / ceil
`roundup` ou `ceil` lit le contenu du tampon comme un nombre décimal, l'arrondit à l'entier **supérieur** et écrit le résultat dans le tampon.

Exemple : `roundup` -> Si le tampon vaut `4.2`, il vaut ensuite `5`.
Exemple : `roundup` -> Si le tampon vaut `4.6`, il vaut ensuite `5`.

### round / nearest
`round` ou `nearest` lit le contenu du tampon comme un nombre décimal, l'arrondit à l'entier **le plus proche** et écrit le résultat dans le tampon.

Exemple : `round` -> Si le tampon vaut `4.2`, il vaut ensuite `4`.
Exemple : `round` -> Si le tampon vaut `4.6`, il vaut ensuite `5`.

### concat
`concat <texte>` fonctionne comme `buffer <texte>`, mais accepte la substitution de variables. On peut donc assembler le texte de plusieurs variables.

Exemple : `concat $first$ et $second$` -> Si « first » vaut `Chats` et « second » vaut `chiens`, le tampon reçoit `Chats et chiens`.

### eq
`eq <valeur>` - égal : compare le tampon à la valeur indiquée. Le tampon devient `true` si les valeurs sont égales, `false` sinon. Accepte la substitution de variables !

Exemple : `eq Brick` -> Si le tampon vaut `Brick`, il devient `true`, sinon `false`.
Exemple : `eq $comp$` -> Si le tampon est égal à la valeur de la variable « comp », il devient `true`, sinon `false`.

### gtb
`gtb <valeur>` - plus grand que le tampon : compare le tampon à la valeur indiquée. Le tampon devient `true` si la valeur numérique indiquée est plus grande, `false` sinon. Accepte la substitution de variables !

Exemple : `gtb 4` -> Si le tampon vaut `3` ou moins, il devient `true`, sinon `false`.
Exemple : `gtb $comp$` -> Si le tampon est inférieur à la valeur de « comp », il devient `true`, sinon `false`.

### ltb
`ltb <valeur>` - plus petit que le tampon : compare le tampon à la valeur indiquée. Le tampon devient `true` si la valeur numérique indiquée est plus petite, `false` sinon. Accepte la substitution de variables !

Exemple : `ltb 4` -> Si le tampon vaut `5` ou plus, il devient `true`, sinon `false`.
Exemple : `ltb $comp$` -> Si le tampon est supérieur à la valeur de « comp », il devient `true`, sinon `false`.

### geb
`geb <valeur>` - supérieur ou égal au tampon.

### leb
`leb <valeur>` - inférieur ou égal au tampon.

### splitter (v1.1)
`splitter <valeur>` règle le caractère (ou le texte) séparateur utilisé pour les découpages. Il n'y en a qu'un par AUTOCAL, comme pour la vitesse d'horloge. Par défaut, le séparateur est `;`. Accepte la substitution de variables !

### split (v1.1)
`split <numéro>` découpe le contenu du tampon, prend le fragment portant ce numéro et l'écrit dans le tampon.

Exemple :
`buffer cats;and;dogs`
`split 3`

-> Met dans le tampon le troisième fragment, soit `dogs`.

### splitcount (v1.1)
`splitcount` découpe le contenu du tampon, compte les fragments obtenus et écrit ce nombre dans le tampon.

Exemple :
`buffer cats;and;dogs;and;birds`
`splitcount`

-> Met dans le tampon le nombre de fragments, soit `5`.

### length (v1.1)
`length` compte les caractères du texte contenu dans le tampon et écrit ce nombre dans le tampon.

Exemple :
`buffer cats and dogs`
`length`

-> Met dans le tampon le nombre de caractères de `cats and dogs`, soit `13`.

### first (v1.1)
`first <nombre>` prend les x premiers caractères du tampon et les écrit dans le tampon. L'extraction commence toujours à la première lettre.

Exemple :
`buffer cats and dogs`
`first 4`

-> Met dans le tampon ses quatre premiers caractères, `cats`.

### last (v1.1)
`last <nombre>` prend les x derniers caractères du tampon et les écrit dans le tampon. L'extraction finit toujours à la dernière lettre.

Exemple :
`buffer cats and dogs`
`last 4`

-> Met dans le tampon ses quatre derniers caractères, `dogs`.

### send
`send <canal>` envoie un signal de redstone par radio sur le canal indiqué ; le signal est la valeur actuelle du tampon. Pour envoyer plusieurs fois sur le même canal, il faut attendre un tick complet ; il est donc conseillé d'utiliser `endtick` après l'envoi. Accepte la substitution de variables !

Exemple :
`buffer Hello!`
`send transmission`

-> Envoie le signal RoR `Hello!` sur le canal « transmission ».

Exemple :
`buffer SOS`
`send $target$`

-> Envoie le signal RoR « SOS » sur le canal enregistré dans la variable « target ».

### listen
`listen <canal>` écoute le canal RoR indiqué et écrit le signal dans le tampon. Tous les signaux sont détectés, même expirés, et pas seulement ceux du tick précédent : capter un signal ne veut donc pas dire que l'information est nouvelle. Accepte la substitution de variables !

Exemple :
`listen input`
`eval $buffer$ * 100`
`send output`

-> Prend le signal du canal RoR « input », le multiplie par 100 et envoie le résultat sur le canal « output ».

### poll (v1.1)
`poll <canal>` écoute le canal RoR indiqué et écrit le signal dans le tampon. Contrairement à `listen`, ne détecte que les signaux du dernier tick. Accepte la substitution de variables !

### worldtime (v1.1)
`worldtime` enregistre dans le tampon le nombre de ticks écoulés depuis la création du monde. En gardant le résultat dans une variable, on peut le comparer plus tard et obtenir des minuteries précises, quelle que soit la vitesse d'horloge.

## Utilisation avancée

### Branches conditionnelles
Les conditions si/sinon sont la base de presque tous les programmes. Pour changer de comportement selon une valeur, il faut comparer, puis sauter sous condition.

Cet exemple crée un script qui traite un nombre « val » selon sa grandeur : à 4 ou moins, il est multiplié par 2, sinon il est divisé par 2 :

`buffer 4`       <- met `4` dans le tampon pour la comparaison
`gtb $val$`      <- « val » est-il plus grand que le tampon ?
`jmpnot else`    <- sinon, saute à « else »
`eval $val$ / 2` <- si oui, divise par 2
`save val`       <- ...et enregistre dans « val »
`jmp end`        <- saute à « end » pour éviter le bloc « else »
`dest else`      <- sinon...
`eval $val$ * 2` <- multiplie par 2
`save val`       <- ...et enregistre dans « val »
`dest end`       <- quelle que soit la branche suivie, on arrive toujours ici

### Méthodes
Ceux qui connaissent les langages évolués ont déjà vu ce principe : des morceaux de code réutilisables, avec des paramètres et une valeur de retour facultative. Pour cela, on utilise quelques variables et des sauts, afin d'appeler ce code depuis n'importe où :

Cet exemple réalise une fonction lerp (interpolation linéaire) simple.

`dest lerp`
`eval $a$ + ($b$ - $a$) * $i$`
`save result`
`jmp $return$`

Cette fonction attend les variables « a », « b » et « i » comme paramètres et enregistre le résultat dans la variable « result ». On peut maintenant l'appeler ainsi :

`buffer 4`          <- on prépare d'abord les paramètres de la fonction
`save a`
`buffer 7`
`save b`
`buffer 0.6`
`save i`
`buffer returnhere` <- puis on définit le nom du point de retour
`save return`
`jmp lerp`          <- on appelle la fonction
`dest returnhere`   <- une fois la fonction terminée, on revient ici

À la fin, la variable « result » contient la valeur voulue.

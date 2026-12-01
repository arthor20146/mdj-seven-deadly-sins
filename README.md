# UHC Seven Deadly Sins — plugin Spigot 1.8.8

**Documentation en ligne :** [arthor20146.github.io/mdj-seven-deadly-sins-docs](https://arthor20146.github.io/mdj-seven-deadly-sins-docs/)

![Icônes des pouvoirs](images/apercu-pouvoirs.png)

![Trésors Sacrés](images/apercu-armes.png)

![Restes de Hawk](images/apercu-restes.png)

UHC à rôles pour Minecraft 1.8.9 : 35 personnages répartis en 3 camps (Péchés Capitaux, Dix Commandements, Chevaliers Sacrés) et 6 solitaires, plus des Chevaliers Sacrés « simples villageois » et des Démons Écarlates répétables, pour 20 à 40 joueurs.

Les règles complètes du mode (rôles, pouvoirs, timings, Trésors Sacrés) sont dans [REGLES.md](REGLES.md).

## Installation rapide

1. Serveur **Spigot ou Paper 1.8.8**, Java 8.
2. Mettre `SevenDeadlySinsUHC.jar` dans le dossier `plugins/`.
3. Démarrer le serveur une fois : le fichier `plugins/SevenDeadlySinsUHC/config.yml` est créé.
4. En jeu, avec les joueurs connectés : `/sds start` (op).

## Resource pack (icônes des pouvoirs)

Le pack **ajoute** une icône à chaque objet de pouvoir, une texture à chaque Trésor Sacré et à chacun des 7 restes de Hawk, **sans toucher aux textures normales**. Il utilise la fonction CIT d'OptiFine (Custom Item Textures) : chaque objet est reconnu à son nom exact (« Pouvoir : Full Counter », « Lostvayne »…). Un vrai disque, une vraie épée en or ou une vraie houe gardent leur apparence vanilla, et le pack se combine avec n'importe quel pack PvP.

- **Il faut OptiFine**, ou un client qui lit les textures CIT d'OptiFine. Sans ça, les objets de pouvoir et les Trésors gardent simplement leur apparence vanilla : le jeu marche pareil.
- Lunar et Badlion : à tester. Leur prise en charge des CIT n'est pas garantie.
- Pour les joueurs : mettre le zip dans le dossier des packs, au-dessus de leur pack PvP.
- Pour l'imposer : mettre le lien direct du zip dans `server.properties` → `resource-pack=<lien>`.

Objet utilisé par chaque pouvoir (le pack ne change que celui qui porte le bon nom) :

| Rôle | Objet | Icône |
| --- | --- | --- |
| Meliodas | disque 13 | Full Counter |
| Diane | disque cat | Création |
| Ban | disque blocks | Snatch |
| King | disque chirp | Chastiefol |
| Gowther | disque far | Invasion |
| Merlin | disque mall | Perfect Cube |
| Escanor | disque mellohi | The One |
| Elizabeth | disque stal | Lumière de la Déesse |
| Hawk | restes (rôti, patate, biscuit, poisson, melon, pain, aile de démon) | Restes de Hawk |
| Elaine | disque ward | Lecture du Cœur |
| Zeldris | disque 11 | Ominous Nebula |
| Estarossa | disque wait | Ténèbres |
| Galand | wagonnet de stockage | Critical Over |
| Monspeet | wagonnet motorisé | Silence |
| Derieri | wagonnet à entonnoir | Élan |
| Drole | wagonnet de TNT | Ground Gladius |
| Gloxinia | wagonnet bloc de commande | Arbre Sacré |
| Grayroad | armure de cheval en fer | Nymphose |
| Fraudrin | armure de cheval en or | Forme Géante |
| Melascula | armure de cheval en diamant | Poison Mortel |
| Gilthunder | étiquette | Thunderbolt |
| Howzer | laisse | Tempête |
| Griamore | étoile de feu d'artifice | Mur |
| Guila | arc de Guila (vrai arc) | Flèches spéciales |
| Jericho | cristaux de prismarine | Ruée |
| Dreyfus | peau de lapin | Break |
| Slader | porte-armure | Dimension Sombre |
| Arthur | étoile du Nether | Chaos |
| Hendrickson | carotte sur un bâton | Acide |
| Chandler | selle | Feu Noir |
| Cusack | fusée de feu d'artifice | Berceuse |
| Roi des Démons | brique du Nether | Châtiment Démoniaque |
| Divinité Suprême | horloge | Jugement Divin |
| Démon Écarlate | brique | Forme Écarlate |
| Démon Gris | carte vierge | Forme Grise |

Les objets de pouvoir ne peuvent pas être jetés, utilisés comme ingrédient de craft, ni utilisés sur une entité ou un bloc.

Le pack est généré par `resourcepack-src/build_pack_cit.py`, qui lit les noms des pouvoirs dans le code : relance-le si tu ajoutes ou renommes un pouvoir.

## Trésors Sacrés

Seuls les 7 Péchés et Arthur ont une arme sacrée, donnée à la révélation des rôles. Elle est incassable, liée à son porteur (pas de drop à la mort, impossible à jeter) et ne marche qu'entre ses mains. Les dégâts sont fixés par le plugin (en points de vie, une épée en diamant Tranchant III fait 11,75) et les coups critiques comptent.

| Rôle | Trésor | Objet retexturé | Dégâts | Effet |
| --- | --- | --- | --- | --- |
| Meliodas | Lostvayne | épée en or | 12 | Clic droit : invoque 2 clones de Meliodas pendant 15 s (recharge 2 min) |
| Diane | Gideon | hache en or | 12 | Recul II |
| Ban | Courechouse | houe en or | 11 | 25 % de chances de voler un demi-cœur |
| King | Chastiefol | houe en bois | 11 | 25 % de chances de ralentir la cible 2 s |
| Gowther | Herritt | houe en pierre | 8 | Clic droit : flèche de lumière de 8 dégâts, sans munition (1,5 s) |
| Merlin | Aldan | houe en fer | 10 | 20 % de chances d'aveugler 2 s |
| Escanor | Rhitta | houe en diamant | 13 le jour, 9 la nuit | Enflamme la cible le jour |
| Arthur | Excalibur | pelle en or | 12 | Régénération II 5 s à chaque kill |

Les clones de Lostvayne portent la tête et le pseudo de Meliodas, tiennent Lostvayne, ont 5 cœurs et font 1,5 cœur par coup. Ils attaquent l'ennemi le plus proche et n'attaquent jamais Meliodas.

Les valeurs sont dans `SacredTreasures.java`.

Les textures des armes (64x64) sont tirées de `resourcepack-src/reference_armes.png` avec `from_ref.py` ; les icônes de pouvoir (32x32) sont dessinées par `icons.py`.

## Limites de stuff

Réglables dans la section `limits` du `config.yml` (`enabled: false` pour tout couper). Vérifiées à la table d'enchantement, à l'enclume et toutes les 5 secondes dans l'inventaire des joueurs (coffres, pêche, loot).

| Règle | Par défaut |
| --- | --- |
| Épée / hache en diamant | Tranchant III max |
| Autres épées | Tranchant III max |
| Armure en diamant | Protection II max, **seulement plastron et bottes** (casque et jambières en diamant non fabricables) |
| Autres armures | Protection III max |
| Arc | Puissance III, Frappe I |
| Interdits | Aura de feu, Flamme, potions de Force (poudre de blaze bloquée dans l'alambic), pomme de Notch |
| Incassables | Toutes les épées, haches et arcs, ainsi que les Trésors Sacrés |

Stuff type en fin de partie : plastron et bottes en diamant Protection II, casque et jambières en fer Protection III, épée en diamant Tranchant III (ou le Trésor Sacré), arc Puissance III.

## Compiler soi-même

```
mvn clean package
```

Le jar se trouve ensuite dans `target/SevenDeadlySinsUHC.jar`. Maven télécharge `spigot-api 1.8.8-R0.1-SNAPSHOT` depuis le dépôt de SpigotMC.

Dans IntelliJ : « Open » sur le dossier, il reconnaît le `pom.xml`, puis Maven > Lifecycle > package.

## Commandes et permissions

| Commande | Effet | Permission |
| --- | --- | --- |
| `/sds role` | Affiche son rôle | aucune |
| `/sds pouvoir` | Utilise son pouvoir | aucune |
| `/sds demon` | Transformation de Meliodas (Elizabeth morte et 3 kills) | aucune |
| `/sds compo` | Composition prévue, ou rôles en jeu pendant la partie | aucune |
| `/sds start` | Lance la partie avec les joueurs connectés | `sds.start` |
| `/sds stop` | Arrête la partie | `sds.stop` |
| `/sds alliance` | Accepter (ou retirer) la victoire commune Péchés + Chevaliers | aucune |
| `/sds scenarios` | Menu des scénarios (Cut Clean, Hasty Boys) | aucune pour voir, `sds.config` pour changer |
| `/sds config` | Menu des réglages : PvP, rôles, bordure, stuff, map | `sds.config` |
| `/sds compo edit` | Ouvre le menu de composition | `sds.compo` |
| `/sds compo reset` | Revient à la composition du config.yml | `sds.compo` |
| `/sds map create [graine]` | Crée une nouvelle map (sans océan au centre) | `sds.map` |
| `/sds map pregen [rayon]` | Pré-génère la map autour de 0,0 | `sds.map` |
| `/sds map roof [rayon]` | Ajoute la forêt noire sur une ancienne map (les nouvelles l'ont déjà) | `sds.map` |
| `/sds map stop` / `tp` / `info` | Arrête la pré-génération, téléporte sur la map, affiche l'état | `sds.map` |
| `/sds revive <joueur>` | Ressuscite un joueur mort, avec son stuff, à l'endroit de sa mort | `sds.revive` |
| `/sds stuff [joueur\|all]` | Donne le stuff maximum autorisé (à soi, à un joueur ou à tous) | `sds.stuff` |
| `/sds reload` | Recharge le config et la composition | `sds.reload` |

`sds.admin` donne toutes les permissions d'admin. Par défaut, elles sont réservées aux op. Pour donner l'admin à un joueur sans le mettre op, avec LuckPerms : `/lp user <pseudo> permission set sds.admin true`.

### Préparer une partie

1. `/sds map create` : crée une map neuve. Si le centre tombe dans l'océan, une autre graine est essayée (3 essais au maximum). La **forêt noire** (roofed forest) des 300 blocs autour de 0,0 est générée **directement avec les chunks** : biome Roofed Forest, sol en herbe, chênes noirs serrés et quelques champignons géants. Pas de deuxième passe à attendre.
2. `/sds map pregen` : pré-génère (forêt noire comprise) toute la zone de la bordure (environ 4 minutes pour 2000 × 2000). La progression s'affiche tous les 10 %. Baisse `map.pregen-chunks-per-tick` si le serveur rame.
3. `/sds config` : règle le PvP, les rôles, la bordure et les limites (voir plus bas).
4. `/sds compo edit` : dans le coffre, clic gauche pour ajouter un rôle, clic droit pour le retirer. Le Chevalier Sacré et le Démon Écarlate peuvent être mis plusieurs fois. Le bouton diamant prend automatiquement autant de rôles que de joueurs connectés. Le choix est enregistré dans `composition.yml` et passe avant la liste du config.
5. `/sds start` (ou le bouton vert du menu `/sds config`).

### Menu des réglages (`/sds config`)

`/sds config` ouvre un coffre pour régler la partie sans toucher au config.yml. Clic gauche = augmenter, clic droit = baisser, Shift + clic = grand pas ; les interrupteurs changent d'un clic.

| Ligne | Réglages |
| --- | --- |
| Timer | minute du PvP (et des pouvoirs), minute des rôles, durée d'un épisode, invincibilité au départ, joueurs minimum, steaks au départ, alliance Péchés + Chevaliers |
| Bordure | taille de départ, taille finale, minute du début de la réduction, durée de la réduction |
| Stuff | limites on/off, Sharpness diamant / fer, Protection diamant / fer, Power, Punch, Fire Aspect, Flame, potions de force, pomme de Notch, armes incassables |
| Map | forêt noire au centre on/off, rayon de la forêt noire, pas d'océan au centre |

En bas : réglages par défaut, scénarios, accès à la composition, résumé, bouton pour lancer la partie. Chaque clic est enregistré tout de suite dans `reglages.yml`, qui passe avant le config.yml (supprime-le pour revenir au config). Les réglages sont verrouillés pendant une partie. Les réglages de la map comptent au prochain `/sds map create`.

### Scénarios (`/sds scenarios`)

Menu ouvert par `/sds scenarios` ou par le bouton four du menu `/sds config`. Tout le monde peut voir les scénarios actifs ; il faut `sds.config` pour les changer. Ils se changent même pendant la partie (annonce dans le chat) et sont rappelés au lancement.

| Scénario | Effet |
| --- | --- |
| **Cut Clean** | Le minerai de fer et d'or tombe directement en lingots (avec l'XP). La viande des animaux tombe déjà cuite (bœuf, porc, poulet, mouton, lapin). Le Toucher de soie garde le minerai. |
| **Hasty Boys** | Les pioches et les haches fabriquées sont déjà enchantées Efficacité III et Solidité II. |

### Revive et stuff max

- `/sds revive <joueur>` : le joueur revient en survie à l'endroit de sa mort avec l'inventaire, l'armure, la vie max et le niveau qu'il avait en mourant (son rôle et son pouvoir aussi). Les objets restés au sol à moins de 8 blocs sont supprimés pour éviter les doublons. Il a 10 s de Résistance V au retour. Les kills et les effets de sa mort (par exemple Elizabeth morte pour Meliodas) ne sont pas annulés.
- `/sds stuff [joueur|all]` : donne le stuff max autorisé par les limites : casque et jambières en fer Prot III, plastron et bottes en diamant Prot II, 2 épées en diamant Sharpness III, 2 arcs Power III (sans Punch), 64 flèches, 64 pommes d'or, 64 carottes dorées, 4 seaux d'eau, pioche et hache en diamant Efficacité III Solidité II, 64 charbon, 64 fer, 64 diamants, 64 or, 6 stacks de bûches (rangés comme le kit de référence ; le pouvoir et les Trésors Sacrés sont gardés). Sans argument, c'est pour toi ; `all` le donne à tous les joueurs en vie. Les niveaux suivent la section `limits` du config.

## Configuration

Tout est dans `config.yml` : durée des épisodes, minute du PvP et des rôles, bordure, et surtout la liste `composition`. Le plugin prend les N premiers rôles de la liste (N = nombre de joueurs). Pour retirer un personnage, supprime sa ligne ; pour en forcer un, remonte-le en haut.

## Structure du dépôt

```
images/                  images d'aperçu du README
resourcepack-src/        scripts et image de référence du resource pack
REGLES.md                règles complètes du mode
fr/sds/uhc/
  SDSUHC.java            classe principale
  GameManager.java       timer, épisodes, jour/nuit, distribution des rôles, morts, victoire
  GameListener.java      dégâts, PvP, morts, clic sur l'étoile, flèches, potions
  SDSCommand.java        /sds
  ScoreboardHandler.java sidebar
  Util.java              ciblage, effets, dégâts de pouvoir
  PowerItems.java        objet vanilla de chaque pouvoir (lien avec le resource pack)
  SacredTreasures.java   armes sacrées (7 Péchés + Arthur)
  Limits.java            limites d'enchantement et objets interdits
  MapManager.java        création et pré-génération de la map
  CompoMenu.java         menu de composition (/sds compo edit)
  SettingsMenu.java      menu des réglages (/sds config), enregistré dans reglages.yml
  Scenarios.java         scénarios Cut Clean et Hasty Boys + leur menu (/sds scenarios)
  roles/
    Role.java            classe de base (méthodes à surcharger)
    RoleRegistry.java    identifiants du config.yml -> classes
    PechesRoles.java     Meliodas, Diane, Ban, King, Gowther, Merlin, Escanor, Elizabeth, Hawk, Elaine
    CommandementsRoles.java  Zeldris, Estarossa, Galand, Monspeet, Derieri, Drole, Gloxinia, Grayroad, Fraudrin, Melascula, Démon Écarlate, Démon Gris
    ChevaliersRoles.java     Bartra, Gilthunder, Howzer, Griamore, Guila, Jericho, Dreyfus, Slader, Chevalier Sacré (simple)
    SolitairesRoles.java     Arthur, Hendrickson, Chandler, Cusack, Roi des Démons, Divinité Suprême
```

### Ajouter un rôle

1. Crée une classe qui hérite de `Role` (dans le fichier de son camp).
2. Surcharge ce dont tu as besoin : `usePower`, `onSecond`, `onAttack`, `onDefend`, `onKill`, `onEpisode`...
3. Enregistre-la dans `RoleRegistry` avec un identifiant.
4. Ajoute l'identifiant dans `composition` du `config.yml`.
5. Choisis-lui un objet dans `PowerItems` et ajoute son icône au pack.

## Tester seul

Mets `min-players: 1`, `roles-minute: 1` et `pvp-minute: 1` dans le config pour avoir un rôle au bout d'une minute.

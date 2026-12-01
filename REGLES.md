# UHC Seven Deadly Sins — Règles du mode de jeu

UHC à rôles pour **Minecraft 1.8.9**, pour **20 à 40 joueurs**. Chaque joueur reçoit en secret un personnage de Seven Deadly Sins, avec un pouvoir actif et/ou un passif, et joue pour son camp.

> Projet de fan non officiel, sans lien avec Mojang, ni avec l'auteur ou l'éditeur de *Seven Deadly Sins*.

## Sommaire

- [Installation](#installation)
- [Présentation](#présentation)
- [Déroulement d'une partie](#déroulement-dune-partie)
- [Péchés Capitaux](#camp-des-péchés-capitaux-10-rôles)
- [Dix Commandements](#camp-des-dix-commandements-10-rôles)
- [Chevaliers Sacrés](#camp-des-chevaliers-sacrés)
- [Solitaires](#solitaires-et-transformation-de-meliodas)
- [Composition, victoire et commandes](#composition-victoire-et-commandes)
- [Stuff et limites](#stuff-et-limites)
- [Trésors Sacrés](#trésors-sacrés)
- [Resource pack](#resource-pack)

## Installation

1. Serveur **Spigot ou Paper 1.8.8** (les joueurs se connectent en 1.8.9, compatible Lunar et Badlion), Java 8.
2. Mettre `SevenDeadlySinsUHC.jar` dans `plugins/` et démarrer le serveur une fois.
3. Régler `plugins/SevenDeadlySinsUHC/config.yml` si besoin (timings, bordure, composition, limites).
4. Optionnel : imposer le resource pack avec `resource-pack=<lien direct du zip>` dans `server.properties`.
5. En jeu, avec tous les joueurs connectés : `/sds start`.

Compiler soi-même : `mvn clean package` (le jar sort dans `target/`).

## Présentation

- **3 camps** : les Péchés Capitaux (et leurs alliés), les Dix Commandements, les Chevaliers Sacrés de Liones.
- **6 solitaires** qui gagnent seuls : Arthur Pendragon, Hendrickson, Chandler, Cusack, le Roi des Démons et la Divinité Suprême.
- **35 rôles uniques**, plus 2 rôles répétables : le Chevalier Sacré (simple villageois, sans pouvoir) et le Démon Écarlate.
- Chaque pouvoir actif a son **propre objet**, avec une icône unique grâce au resource pack. Clic droit pour l'utiliser, ou `/sds pouvoir`. Chaque pouvoir a un temps de recharge.
- À la mort d'un joueur, son rôle et son camp sont annoncés à tout le serveur.

## Déroulement d'une partie

Une partie dure environ 1 h 30 à 2 h, découpée en épisodes de 20 minutes. Toutes ces valeurs se règlent dans `config.yml`.

| Moment | Ce qui se passe |
| --- | --- |
| 0:00 | Téléportation aléatoire, 30 s d'invincibilité, début de l'épisode 1 |
| 20:00 | **Révélation des rôles** et activation du **PvP** (début de l'épisode 2) |
| Toutes les 20 min | Nouvel épisode : certains rôles reçoivent une info ou un bonus |
| 60:00 | La bordure commence à rétrécir : de 2000 × 2000 à 200 × 200 blocs en 40 min |
| 100:00 | Bordure finale, combat jusqu'à la victoire d'un camp |

**Jour et nuit.** Le plugin contrôle le cycle : les 10 premières minutes de chaque épisode sont le jour, les 10 suivantes la nuit. C'est important pour Escanor (fort le jour, faible la nuit).

**Règles UHC.** Pas de régénération naturelle : on se soigne avec les pommes dorées. Le Nether est désactivé (pas de potions). Chaque joueur commence avec 10 cœurs. Un mort passe en spectateur.

**Ce que chaque camp sait au départ.**

- Les Dix Commandements connaissent les pseudos des autres Commandements.
- Gilthunder, Howzer et Griamore (amis d'enfance) se connaissent entre eux.
- Meliodas connaît les pseudos des autres Péchés Capitaux (Diane, Ban, King, Gowther, Merlin, Escanor), **sans leurs rôles**. Eux savent seulement que Meliodas les connaît : **ils ne savent pas qui il est** (en cas de trahison, il serait la cible). Gowther ne tombe jamais sur Meliodas.
- Chaque Péché (sauf Meliodas) apprend en plus le pseudo d'**un allié au hasard** du camp des Péchés (Péchés, Elizabeth, Hawk, Elaine), jamais Meliodas.
- King et Diane se connaissent. Escanor et Arthur connaissent Merlin.
- **Quête d'Arthur :** Si Merlin reste 10 min au total à moins de 10 blocs de lui (après l'activation du PvP), elle rejoint sa quête : ils gagnent ensemble (camp « Quête d'Arthur »). Merlin quitte alors les Péchés.
- Elizabeth et Hawk connaissent Meliodas ; Elaine connaît Ban et King.
- Les autres Péchés ne se connaissent pas : ils doivent se retrouver.

## Camp des Péchés Capitaux (10 rôles)

Les 7 Péchés et 3 alliés. Ils gagnent quand il ne reste plus que des membres de leur camp en vie.

| Personnage | Pouvoir actif (recharge) | Passif |
| --- | --- | --- |
| **Meliodas** (Colère) | *Full Counter* : pendant 5 s, renvoie à l'attaquant tous les dégâts de mêlée reçus, sans les subir (8 min) | *Marque du Démon* : si Elizabeth est morte et qu'il a 3 kills, peut faire `/sds demon` et passer solitaire (voir plus bas) |
| **Diane** (Envie) | *Création*, contrôle de la terre en 3 modes (4 min) : **Mur** de pierre de 5 × 4 pendant 20 s ; **Pilier** sous le joueur visé à 15 blocs, qui le projette en l'air (1,5 cœur) ; **Projectile** de terre qui explose à l'impact (3 cœurs à 3 blocs). Shift + clic droit pour changer de mode | Résistance I permanente |
| **Ban** (Avarice) | *Snatch* : vole 2 cœurs au joueur visé à 10 blocs et se soigne d'autant (5 min) | *Immortalité* : une fois par partie, survit à un coup mortel et revient à 4 cœurs |
| **King** (Paresse) | *Chastiefol* : vol libre pendant 8 s (6 min) | Aucun dégât de chute |
| **Gowther** (Luxure) | *Invasion* : apprend le rôle du joueur visé à 15 blocs et lui donne Nausée + Cécité 6 s (10 min) | À la révélation, connaît le pseudo d'un autre Péché |
| **Merlin** (Gourmandise) | *Perfect Cube* : Résistance V + Lenteur V pendant 8 s, quasi invulnérable mais immobile (12 min) | *Infinity* : les effets de ses pommes dorées (Régénération et Absorption) durent deux fois plus longtemps. Si elle reste 10 min au total à moins de 10 blocs d'Arthur, elle quitte les Péchés et gagne avec lui |
| **Escanor** (Orgueil) | *The One* : Force II + Résistance II pendant 60 s, seulement le jour (20 min) | *Sunshine* : le jour Force I + Résistance I, la nuit Faiblesse I. Connaît Merlin |
| **Elizabeth** (alliée) | *Lumière de la Déesse* : soigne de 4 cœurs le joueur visé à 8 blocs et de 2 cœurs elle-même (5 min) | Connaît Meliodas. Si elle meurt, Meliodas gagne Force I pendant 5 min |
| **Hawk** (alliée) | *Restes de Hawk* : à chaque épisode, un reste au hasard, mangé d'un clic droit. Rôti : Vitesse II 20 s ; patate au four : Résistance I 30 s ; biscuit : Régénération II 6 s ; poisson grillé : direction et distance du joueur le plus proche (100 blocs) ; tranche de melon : Saut III et pas de dégât de chute 30 s ; pain : Absorption I 2 min et faim remplie ; aile de démon : Fire Aspect 30 s (chaque coup enflamme 4 s). Les restes se cumulent, plusieurs par épisode possibles, **2 min** entre deux | Connaît Meliodas. Reçoit 1 pomme dorée à chaque épisode |
| **Elaine** (alliée) | *Lecture du Cœur* : apprend le camp du joueur visé à 15 blocs (15 min) | Connaît Ban et King. Vitesse I permanente |

## Camp des Dix Commandements (10 rôles)

Ils connaissent leurs pseudos dès la révélation, ce qui les rend dangereux en début de partie. Les effets de zone ne touchent jamais un autre Commandement.

| Personnage | Pouvoir actif (recharge) | Passif |
| --- | --- | --- |
| **Zeldris** (Piété) | *Ominous Nebula* : attire vers lui tous les joueurs à 8 blocs et leur inflige 1 cœur (8 min) | Les ennemis à 10 blocs qui lui tournent le dos ont Lenteur I + Faiblesse I |
| **Estarossa** (Amour) | *Ténèbres* : Cécité 5 s aux ennemis à 10 blocs (7 min) | Un joueur qui l'a frappé depuis moins de 30 s lui fait 30 % de dégâts en moins |
| **Galand** (Vérité) | *Critical Over* : Force II + Résistance I pendant 30 s (10 min) | Celui qui frappe Galand puis s'enfuit à plus de 15 blocs dans les 15 s est pétrifié 6 s et perd 3 cœurs |
| **Monspeet** (Réticence) | *Silence* : bloque le pouvoir du joueur visé à 20 blocs pendant 5 min (10 min) | Ses coups ont 20 % de chances d'enflammer |
| **Derieri** (Pureté) | *Élan* : Vitesse II pendant 20 s (8 min) | *Combo Star* : chaque coup enchaîné (moins de 2 s d'écart) fait +5 % de dégâts, jusqu'à +50 %. Remis à zéro si elle est touchée |
| **Drole** (Patience) | *Ground Gladius* : onde de choc, 3 cœurs et projection en l'air des ennemis à 6 blocs (8 min) | Résistance I quand il a 5 cœurs ou moins |
| **Gloxinia** (Repos) | *Arbre Sacré* : Régénération II 10 s pour lui et les Commandements à 10 blocs (10 min) | Ses coups ont 15 % de chances d'empoisonner 3 s |
| **Grayroad** (Pacifisme) | *Nymphose* : Invisibilité 20 s + Vitesse I (10 min) | Quiconque tue un joueur à 20 blocs de lui perd 1 cœur maximum pour toujours |
| **Fraudrin** (Abnégation) | *Forme Géante* : Force I + 4 cœurs d'absorption pendant 60 s (10 min) | *Possession* : face aux pouvoirs d'enquête (Gowther, Elaine, Bartra), il apparaît comme Dreyfus, Chevalier Sacré |
| **Melascula** (Foi) | *Poison Mortel* : Poison II 8 s sur le joueur visé à 15 blocs (8 min) | *Dévoreuse d'âmes* : +1 cœur maximum par kill, jusqu'à +3 |

## Camp des Chevaliers Sacrés

Le camp le plus offensif, avec des pouvoirs à distance et un roi qui enquête. Il compte aussi des **Chevaliers Sacrés simples**, l'équivalent des villageois : aucun pouvoir, aucun passif, ils ne connaissent personne.

| Personnage | Pouvoir actif (recharge) | Passif |
| --- | --- | --- |
| **Bartra** (roi de Liones) | Aucun | *Vision* : à chaque épisode, apprend le camp d'un joueur vivant au hasard |
| **Gilthunder** | *Thunderbolt* : éclair sur le joueur visé à 30 blocs, 3 cœurs (6 min) | Connaît Howzer et Griamore |
| **Howzer** | *Tempête* : repousse fort tous les joueurs à 8 blocs et leur inflige 1 cœur (6 min) | Connaît Gilthunder et Griamore |
| **Griamore** | *Mur* : Résistance II 10 s pour lui et tous les joueurs à 5 blocs (8 min) | Connaît Gilthunder et Howzer |
| **Guila** | *Arc de Guila* (reçu à l'annonce des rôles) : clic gauche avec l'arc pour choisir la flèche (accroupi : précédente), puis tirer normalement. Explosion sans casser de blocs (1 min 30), Lenteur II 6 s (45 s), Poison I 6 s (1 min), Cécité 4 s (1 min), Recul très fort (45 s). Une flèche en recharge part comme une flèche normale | Aucun |
| **Jericho** | *Ruée* : propulsion vers l'avant (3 min) | Vitesse I permanente |
| **Dreyfus** | *Break* : son prochain coup fait 2 cœurs de plus et retire l'absorption de la cible (5 min) | Aucun |
| **Slader** | *Dimension Sombre* : Cécité 6 s + Lenteur I sur le joueur visé à 15 blocs (8 min) | Aucun |
| **Chevalier Sacré** (répétable) | Aucun | Aucun : simple villageois |

## Solitaires et transformation de Meliodas

Les solitaires gagnent s'ils sont les derniers en vie. Ils reçoivent un bonus de survie pour compenser leur isolement.

| Personnage | Pouvoir actif (recharge) | Passif |
| --- | --- | --- |
| **Roi des Démons** | *Châtiment Démoniaque* : Wither I + Faiblesse I pendant 10 s aux joueurs à 8 blocs (10 min) | 14 cœurs maximum, Résistance I la nuit. Connaît les Commandements (eux ne le connaissent pas). Chaque Commandement mort lui rend +1 cœur maximum, jusqu'à +3 |
| **Divinité Suprême** | *Jugement Divin* : un éclair frappe les joueurs à 8 blocs (2 cœurs chacun), puis Régénération I 10 s pour elle (10 min) | 14 cœurs maximum, Résistance I le jour. Connaît Elizabeth, sa fille |
| **Arthur Pendragon** | *Chaos* : un effet au hasard parmi Force I 60 s, Résistance I 60 s, Régénération II 10 s, Vitesse II 60 s ou téléportation à 50 blocs (10 min) | 2 cœurs d'absorption à chaque épisode. Connaît Merlin ; si elle reste 10 min au total à moins de 10 blocs de lui, elle rejoint sa quête et ils gagnent ensemble |
| **Hendrickson** | *Acide* : Poison I + Faiblesse I 10 s aux joueurs à 6 blocs (6 min) | *Sang de démon* : 12 cœurs maximum au lieu de 10 |
| **Chandler** | *Feu Noir* : enflamme 8 s les joueurs à 6 blocs et leur inflige 1,5 cœur (7 min) | Connaît Meliodas. Si Meliodas devient Meliodas Démon, Chandler le rejoint |
| **Cusack** | *Berceuse* : le joueur visé à 15 blocs s'endort 5 s (Lenteur IV, Cécité, Faiblesse II) (8 min) | Connaît Zeldris. Si Zeldris meurt, Cusack gagne Force I pour toujours |

**Meliodas Démon.** Quand Elizabeth est morte et que Meliodas a 3 kills, il peut taper `/sds demon` (un message le prévient). Si Elizabeth n'est pas dans la partie, seuls les 3 kills comptent. Il quitte alors les Péchés et forme un camp « Meliodas Démon » avec Chandler. Il gagne 2 cœurs maximum et Force I permanente. Les Péchés sont prévenus qu'ils ont été trahis, sans savoir par qui. Ce camp est distinct du Roi des Démons, qui reste solitaire.

**Démons Écarlates et Démon Gris.** Ils fonctionnent comme les petits et grands titans d'Attack on Titan UHC : ils jouent pour les Commandements, connaissent les Commandements et sont connus d'eux. Leur pouvoir est une forme démoniaque, qui se déclenche aussi toute seule après 50 coups d'épée. Pendant la forme, ils ne peuvent pas tirer à l'arc.

| Personnage | Forme démoniaque (recharge) | Passif |
| --- | --- | --- |
| **Démon Écarlate** (répétable, petit) | *Forme Écarlate*, 45 s : Vitesse I, +15 % de dégâts de mêlée, ses coups enflamment 3 s (8 min) | 10 cœurs, transformation automatique à 50 coups d'épée |
| **Démon Gris** (grand) | *Forme Grise*, 60 s : Résistance I, 4 cœurs d'absorption, +25 % de dégâts de mêlée (10 min) | 12 cœurs, transformation automatique à 50 coups d'épée |

Le Démon Gris arrive à 37 joueurs. Au-delà, le Démon Écarlate alterne avec le Chevalier Sacré.

## Composition, victoire et commandes

**Composition.** Elle se choisit en jeu avec `/sds compo edit`, ou dans la liste `composition` du `config.yml`. Le plugin prend les N premiers rôles de la liste, N étant le nombre de joueurs, puis les distribue au hasard. L'ordre par défaut reste équilibré à chaque taille de partie.

| Joueurs | Péchés | Commandements | Chevaliers | Solitaires |
| --- | --- | --- | --- | --- |
| 20 | 6 | 6 | 6 | 2 |
| 24 | 7 | 7 | 7 | 3 |
| 28 | 8 | 8 | 8 | 4 |
| 32 | 9 | 9 | 9 | 5 |
| 36 | 10 | 10 | 10 | 6 |
| 40 | 10 | 12 | 12 | 6 |

Le Roi des Démons arrive à 24 joueurs et la Divinité Suprême à 28. Les Chevaliers Sacrés simples arrivent à 27 et 35 joueurs, le Démon Gris à 37. À 40 joueurs, les 3 dernières places vont à 2 Chevaliers Sacrés et 1 Démon Écarlate.

**Victoire.** La partie s'arrête quand tous les joueurs en vie appartiennent au même groupe : un camp, le duo Meliodas Démon (Meliodas + Chandler), le duo Quête d'Arthur (Arthur + Merlin) ou un seul solitaire.

**Alliance Péchés + Chevaliers (facultative).** S'il ne reste plus que des Péchés Capitaux et des Chevaliers Sacrés, ils *peuvent* gagner ensemble : chaque survivant tape `/sds alliance`. Si **plus des 3/4** des survivants acceptent (4 sur 4, 4 sur 5, 5 sur 6, 7 sur 8…), victoire commune. Sinon, le combat continue et le dernier camp debout gagne seul. On peut retirer son accord en retapant la commande. Se désactive dans `/sds config` (Alliance Péchés + Chevaliers).

**Commandes.**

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
| Map | forêt noire au centre on/off, rayon de la forêt noire, pas d'océan au centre, Nether (désactivé par défaut) |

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

## Stuff et limites

Les enchantements sont plafonnés à Tranchant III et Puissance III. Le plugin vérifie à la table d'enchantement, à l'enclume et toutes les 5 secondes dans l'inventaire. Tout se règle dans la section `limits` du `config.yml`.

| Règle | Limite |
| --- | --- |
| Épées et haches | Tranchant III |
| Armure en diamant | Protection II, seulement plastron et bottes |
| Autres armures | Protection III |
| Arc | Puissance III, Frappe I |
| Interdits | Aura de feu, Flamme, potions de Force, pomme de Notch |
| Incassables | Toutes les épées, haches et arcs, ainsi que les Trésors Sacrés |

**Stuff type en fin de partie :** plastron et bottes en diamant Protection II, casque et jambières en fer Protection III, épée en diamant Tranchant III (ou le Trésor Sacré), arc Puissance III, 8 à 12 pommes dorées.

L'effet Force est celui de la 1.8 : Force I multiplie les dégâts par 2,3. Les rôles qui en donnent (Escanor, Galand, Fraudrin, Meliodas Démon, Cusack) sont donc très forts.

## Trésors Sacrés

Seuls les 7 Péchés et Arthur ont une arme sacrée, donnée à la révélation des rôles. Elle est incassable, liée à son porteur (pas de drop à la mort) et ne marche qu'entre ses mains. Repère : une épée en diamant Tranchant III fait 11,75 points de dégâts.

| Rôle | Trésor | Dégâts | Effet |
| --- | --- | --- | --- |
| Meliodas | Lostvayne (épée) | 12 | Clic droit : invoque 2 clones de Meliodas pendant 15 s (recharge 2 min) |
| Diane | Gideon (marteau) | 12 | Recul II |
| Ban | Courechouse (bâton articulé) | 11 | 25 % de chances de voler un demi-cœur |
| King | Chastiefol (lance) | 11 | 25 % de chances de ralentir la cible 2 s |
| Gowther | Herritt (arc double) | 8 | Clic droit : flèche de lumière de 8 dégâts sans munition, toutes les 1,5 s |
| Merlin | Aldan (orbe) | 10 | 20 % de chances d'aveugler 2 s |
| Escanor | Rhitta (hache divine) | 13 le jour, 9 la nuit | Enflamme la cible le jour |
| Arthur | Excalibur (épée) | 12 | Régénération II 5 s à chaque kill |

Les clones de Lostvayne portent la tête et le pseudo de Meliodas, tiennent Lostvayne, ont 5 cœurs et font 1,5 cœur par coup. Ils attaquent l'ennemi le plus proche et n'attaquent jamais Meliodas.

## Resource pack

Le pack **ajoute** une icône à chaque objet de pouvoir, une texture à chaque Trésor Sacré et à chacun des 7 restes de Hawk, **sans toucher aux textures normales**. Il utilise la fonction CIT d'OptiFine (Custom Item Textures) : chaque objet est reconnu à son nom exact (« Pouvoir : Full Counter », « Lostvayne »…). Un vrai disque, une vraie épée en or ou une vraie houe gardent leur apparence vanilla, et le pack se combine avec n'importe quel pack PvP.

- **Il faut OptiFine**, ou un client qui lit les textures CIT d'OptiFine. Sans ça, les objets de pouvoir et les Trésors gardent simplement leur apparence vanilla : le jeu marche pareil.
- Lunar et Badlion : à tester. Leur prise en charge des CIT n'est pas garantie.
- Pour les joueurs : mettre le zip dans le dossier des packs, au-dessus de leur pack PvP.
- Pour l'imposer : mettre le lien direct du zip dans `server.properties` → `resource-pack=<lien>`.

| Camp | Objets utilisés |
| --- | --- |
| Péchés Capitaux | Les 10 premiers disques de musique (13, cat, blocks, chirp, far, mall, mellohi, stal, strad, ward) |
| Dix Commandements | Disques 11 et wait, les 5 wagonnets spéciaux, les 3 armures de cheval, brique (Démon Écarlate), carte vierge (Démon Gris) |
| Chevaliers Sacrés | Étiquette, laisse, étoile de feu d'artifice, éclat et cristaux de prismarine, peau de lapin, porte-armure |
| Solitaires | Étoile du Nether, carotte sur un bâton, selle, fusée, brique du Nether, horloge |
| Trésors Sacrés | Épée, hache et pelle en or, et les 5 houes |

Les objets de pouvoir et les Trésors ne peuvent pas être jetés ni servir d'ingrédient de craft.

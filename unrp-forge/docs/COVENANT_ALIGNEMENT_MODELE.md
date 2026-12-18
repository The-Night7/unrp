# Covenant — alignement des lois sur le modèle UnOrigin

Référence : `modèle/UnOrigin-1.6.3.1`, classes `com/sharkmos/unorigin/points/CovenantMath` et `events/CovenantEvents`.

État : ça compile et les 137 tests passent. Pas encore testé en jeu. Rien n'est commité.

## Forme d'une loi

Une loi = **un acte interdit + jusqu'à 3 pénalités**, écrite exactement comme le modèle :

```text
No one may run. Penalty: their Speed and their sight.
```

- Coût : **20 d'aura**.
- La loi compte **3 secondes** après avoir été écrite.
- Au plus **une collecte toutes les 5 s** par joueur et par loi.
- Une même loi ne peut pas être écrite deux fois dans une Cour.
- Les pénalités pas encore ouvertes au tier de la Cour sont retirées. S'il n'en reste aucune, la loi est refusée (« Every law needs a penalty. »).
- Une pénalité qui ne peut pas être prise devient une **dette**.
- Tout ce qu'une loi prend **revient tout seul**, à tous les tiers, y compris God.

## Les 15 actes

| Acte | Phrase | Infraction quand le signataire… | Tier |
|---|---|---|---|
| Run | No one may run. | sprinte | Low |
| Jump | No one may jump. | saute | Low |
| Strike | No one may strike. | frappe quelqu'un | Low |
| Harm the Sovereign | No one may harm the Sovereign. | blesse le Souverain de cette Cour | Low |
| Use a power | No one may use their power. | utilise une capacité | Low |
| Break | No one may break a block. | casse un bloc | Low |
| Place | No one may place a block. | pose un bloc | Low |
| Hold a weapon | No one may hold a weapon. | tient une épée, hache, trident, arc ou arbalète | Low |
| Open a container | No one may open a container. | ouvre un conteneur (hors son inventaire) | Low |
| Kill | No one may kill. | tue une créature | Low |
| Leave | No one may leave the Court. | sort de la Cour | Low |
| Speak | No one may speak. | écrit dans le chat | Low |
| Fly | No one may fly. | vole ou plane | Low |
| Eat | No one may eat. | finit de manger | Low |
| Hold an item | No one may hold *objet*. | tient cet objet dans une main ; toutes ses piles sont confisquées | High |

Pour « Hold an item », l'objet interdit est celui que le Souverain tient en main au moment d'écrire la loi.

« S'accroupir » n'existe plus.

## Les 15 pénalités

| Pénalité | Phrase | Tier | Effet |
|---|---|---|---|
| Power, Speed, Trick, Recovery, Defense | their Power… | Low | −1 point (Low à Elite) ou −2 (High, God), 3 points max par stat, jamais sous 1. Revient après 1 h. |
| Footing | their footing | Low | Plus de sprint ni de saut, avec Slowness : 10 / 15 / 20 / 25 / 30 s selon le tier. |
| Weapon | their weapon | Low | Une arme (celle en main d'abord) part chez le Souverain pendant 1 h. |
| Held item | what they hold | Low | La pile en main part chez le Souverain pendant 1 h. |
| Whereabouts | their whereabouts | Low | Le Souverain reçoit la position du joueur ; le ledger l'affiche pendant 10 min. |
| Freedom | their freedom | Mid | Immobilisé (ni déplacement ni saut) : 5 / 8 / 10 / 12 s. |
| Ability | their ability | Mid | Un mouvement est saisi : 1 min (Mid), 5 min (Elite), 10 min (High), 1 h (God). Moitié moins si le joueur est d'un niveau plus élevé. |
| Sight | their sight | Elite | Blindness et Darkness : 10 / 15 / 20 s. |
| Soul | their soul | Elite | Âme détenue 1 h (−4 PV max). |
| Memory | a night's memory | High | Le point de respawn (lit) est confisqué 1 h, puis rendu : « Your bed is yours again. » |
| Forfeit | their whole power | God | Le pouvoir entier est saisi 1 h. |

Les anciennes pénalités ouïe, toucher, saut et marche ne sont plus acceptées dans les lois (elles restent possibles dans les Pacts et le tribut).

Les objets et le lit attendent que leur propriétaire soit connecté pour revenir. **Return Collateral** rend une prise en avance ; **Spend Collateral** sur un objet le donne au Souverain.

## Seuils de tier

Le modèle calcule le tier sur `power_level` (25 / 50 / 70 / 90), et le portage écrit `power_level` = niveau × 10.

| Tier | Niveau | Rayon | Lois max | Branches détenues | Branches maniées |
|---|---|---|---|---|---|
| Low | moins de 2.5 | 10 m | 2 | 0 | 0 |
| Mid | 2.5 | 24 m | 5 | 3 | 0 |
| Elite | 5.0 | 48 m | 8 | 3 | 1 |
| High | 7.0 | 72 m | 10 | 4 | 1 |
| God | 9.0 | 100 m | 12 | 5 | 2 |

Conséquences :

- Toutes les capacités God (Constitution, Retroactive Law, Class Action, Sovereign Pact, Sovereign's Due, Jurisdiction, Writing on the Hand) demandent le **niveau 9**. Le profil Myriam (niveau 10) reste God.
- Terms of Entry et Arbitration passent à Mid ; Escrow à Elite ; l'invocation d'âme et la revendication de territoire à High (7.0).
- Les `min_level` du JSON (`ability_powers.json`) ont été mis à jour en conséquence.

## Formulaire de loi

L'écran reprend « WRITE A LAW » du modèle :

- grille des actes ouverts au tier ;
- trois cases de pénalité : clic gauche pour le choix suivant, clic droit pour le précédent ;
- aperçu de la phrase exacte envoyée au serveur ;
- bouton **Enact (20 aura)**.

## Écarts qui restent

- **Stats arrondies.** Les stats du portage sont des entiers : les prélèvements du modèle (0.5 / 0.8 / 1.2 / 1.6 / 2.0) deviennent 1 ou 2 points, avec un plafond de 3 points par stat.
- **Gardé de la spec d'auteur** (pas d'équivalent dans le modèle) : Indemnity permanente dès 5.0, la contrainte au-delà de 10 âmes, la Jurisdiction `here` de 500 m.
- **Pas porté** (hors lois) : l'écran Codex complet (Holdings, sièges, vault), les terres de groupe, les Pacts du modèle.

## Fichiers modifiés

- `ability/CovenantParse.java` — grammaire : 15 actes, 3 pénalités, objet interdit.
- `ability/CovenantRules.java` — tables de tier du modèle.
- `ability/CovenantLawChoices.java` — noms et phrases du modèle.
- `ability/Specials17.java` — collecte des pénalités, nouveaux actes, retours.
- `ability/AbilityEvents.java` — événements tuer, conteneur, manger, mort.
- `client/CovenantLawScreen.java`, `client/CovenantRegistryScreen.java` — formulaire.
- `data/unrp/unodex/ability_powers.json` — `min_level` et descriptions.
- Tests : `CovenantParseTest`, `CovenantLawChoicesTest`, `CovenantRulesTest`, `CovenantPersistenceTest`.
- Docs : `COVENANT.md`, `fidelity/covenant.md`, `COVENANT_CODE_EXPLAINED.txt`, et `exports/covenant-code.zip` régénéré.

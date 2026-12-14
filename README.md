# Climat & Solaire

Dépôt Git : https://github.com/abdujob/ClimatSolaire

Application mobile native **Android** (Kotlin + Jetpack Compose) qui répond à quatre questions pour n'importe quel lieu :

1. De combien ce lieu s'est-il réchauffé depuis 1981 ?
2. Combien d'énergie produiraient des panneaux solaires installés sur un toit ?
3. En combien d'années une telle installation serait-elle amortie ?
4. Combien de départs de feux les satellites y ont-ils détectés sur une période donnée ?

## Fonctionnement de l'application

- **Position de l'appareil** : bouton « Utiliser ma position » (LocationManager, permissions `ACCESS_COARSE_LOCATION` / `ACCESS_FINE_LOCATION` demandées à l'exécution ; en cas de refus, un message invite à chercher le lieu autrement).
- **Choix du lieu** (partagé par les 4 écrans, dans un `LieuViewModel` créé au niveau de l'activité) :
  recherche par texte (adresse, ville, pays) via **Nominatim**, avec une liste quand plusieurs lieux correspondent,
  ou **appui long sur une carte** OpenStreetMap (osmdroid). Tant qu'aucun lieu n'est choisi, chaque écran affiche une invitation.
- **Navigation** : barre en bas vers les 4 questions (`NavigationSuiteScaffold` : barre sur téléphone, rail latéral sur écran large/tablette).
- **Menu hamburger** (`ModalNavigationDrawer`) : choisir un lieu, gérer les favoris, accès direct à chaque favori.
- **Favoris** : ajout/suppression (cœur dans la barre du haut ou écran « Gérer mes favoris »), sauvegardés en JSON dans les `SharedPreferences` (persistés entre deux lancements ; plus simple que DataStore pour une petite liste).
- **Chaque écran** : indicateur de chargement, message d'erreur avec bouton « Réessayer », source des données citée.
- **Architecture MVVM** : les écrans n'appellent jamais le réseau ; ils observent un `StateFlow` exposé par leur ViewModel. Les calculs sont des fonctions pures (`domain/`).

## Structure du code

```
app/src/main/java/fr/climatsolaire/
├── domain/            calculs purs, sans Android ni réseau (réchauffement, feux, amortissement…) + modèles
├── data/remote/       accès aux API (Retrofit) et lecture des réponses (JSON, CSV)
├── data/nasa/         service et calcul de production solaire NASA POWER (Q2)
├── data/repository/   cache, favoris, choix de la source et du tarif
└── ui/                écrans Compose + ViewModels (q1 à q4, lieu, favoris, thème, composants communs)
app/src/test/          tests JUnit locaux (sans réseau)
```

## Framework

- Android natif, Kotlin, Jetpack Compose (Material 3)
- Architecture : `data/remote` (API) → `data/repository` → `domain` (modèles et calculs) → `ui` (écrans Compose)

## Compiler et lancer

- **Android Studio** : Koala Feature Drop (2024.1.2) ou plus récent
- **JDK** : 17 (fourni avec Android Studio)
- **Android minimum** : 8.0 (API 26) · **SDK cible** : API 35
- **Gradle** : 8.11.1 (wrapper fourni) · **Android Gradle Plugin** : 8.6.0

1. Cloner le dépôt et l'ouvrir dans Android Studio (*File → Open*).
2. Ajouter la clé NASA FIRMS (voir ci-dessous).
3. Laisser Gradle synchroniser, puis *Run ▶* sur un émulateur ou un téléphone.

### Clé NASA FIRMS

La clé (MAP_KEY) s'obtient gratuitement sur le site NASA FIRMS. Elle n'est **pas** versionnée.
Ajouter cette ligne dans le fichier `local.properties` à la racine du projet :

```
FIRMS_MAP_KEY=votre_cle_ici
```

Elle est exposée dans le code via `BuildConfig.FIRMS_MAP_KEY`.

## API utilisées

| API | Usage | Question |
|---|---|---|
| NASA POWER | Températures (`T2M`) depuis 1981 | Q1 |
| NASA POWER | Ensoleillement (`ALLSKY_SFC_SW_DWN`) | Q2 |
| Commission de régulation de l'énergie (CRE) | Prix du kWh : fichier `Option_Base.csv` de l'historique des tarifs réglementés (cre.fr, open data) | Q3 |
| NASA FIRMS `data_availability` | Dates couvertes par l'archive SP, pour choisir entre SP et NRT | Q4 |
| NASA FIRMS | Départs de feux détectés par satellite | Q4 |
| Nominatim (OpenStreetMap) | Recherche d'un lieu par son nom (1 requête/s max, User-Agent identifiant l'app) | Choix du lieu |
| Tuiles OpenStreetMap | Fond de carte (attribution « © OpenStreetMap contributors ») | Choix du lieu, Q4 |

## Bibliothèques

- Jetpack Compose, Material 3 (dont `material3-adaptive-navigation-suite`), Navigation Compose, Lifecycle ViewModel
- Retrofit 2 + OkHttp (logging)
- kotlinx.serialization (JSON), converter-scalars (CSV FIRMS)
- osmdroid 6.1.20 (carte OpenStreetMap, sans clé) : affichage des feux
- JUnit 4 (tests unitaires locaux, dossier `app/src/test`)

## Tests

Dans Android Studio : clic droit sur `app/src/test` → *Run 'Tests in…'*, ou `gradlew test`.
Ils couvrent les calculs (réchauffement, production, amortissement, rectangle, découpage de période, statistiques des feux, surface → kWc)
et la lecture des réponses NASA POWER (JSON), FIRMS (CSV) et Nominatim (JSON) à partir de réponses enregistrées, sans réseau.

## Hypothèses de calcul

> À compléter par chaque membre du binôme pour ses questions.

- **Q1 (réchauffement)**
  - Données : NASA POWER, API `monthly/point`, paramètre `T2M` (température à 2 m), de 1981 à la dernière année complète. Cette API renvoie directement la moyenne de chaque année (clé `AAAA13`), ce qui évite une requête journalière volumineuse. Les valeurs `-999` (manquantes) sont ignorées.
  - Mesure retenue : **pente de la droite de tendance** (régression linéaire par moindres carrés), affichée en °C par décennie, et réchauffement total = pente × (dernière année − 1981). Elle utilise toutes les années et dépend moins d'une année exceptionnelle qu'une simple différence entre deux années.
  - Cache : les réponses NASA POWER sont gardées en mémoire (clé = paramètre + coordonnées + années) ; un message s'affiche 2 s quand le cache est utilisé.
- **Q2 (production)**
  - Données : NASA POWER, paramètre `ALLSKY_SFC_SW_DWN` = rayonnement solaire réellement reçu au sol (ciel réel, nuages compris) sur une **surface horizontale**, en moyenne mensuelle en kWh/m²/jour. On le multiplie par le nombre de jours du mois pour obtenir des kWh/m² par mois.
  - Modèle : production (kWh) = ensoleillement (kWh/m²) × puissance crête (kWc) × ratio de performance. La puissance crête est définie sous 1 000 W/m², d'où la formule directe.
  - Ratio de performance (PR) = 0,80 par défaut (pertes onduleur, câbles, température, salissures), modifiable.
  - Surface → puissance : module de rendement 20 %, soit 0,20 kWc/m² (15 m² ≈ 3 kWc).
  - Limite : surface horizontale, sans orientation ni inclinaison du toit (un toit bien orienté produit un peu plus). Ordre de grandeur à comparer avec PVGIS.
- **Q3 (amortissement)** — valeurs regroupées dans `domain/HypothesesSolaires.kt`, toutes modifiables dans l'écran :
  - Production : celle de la Q2 (NASA POWER, dernière année complète, PR 0,80) pour la puissance saisie.
  - Prix du kWh : **lu dans le fichier CRE** « Option Base » (historique des tarifs réglementés résidentiels) : ligne `P_SOUSCRITE = 6` kVA en vigueur aujourd'hui (date de début la plus récente, sans date de fin dépassée), colonne `PART_VARIABLE_TTC`. Pièges gérés : séparateur `;`, virgule décimale (« 0,1952 »), dates JJ/MM/AAAA. Si le fichier est indisponible : valeur de secours 0,2001 €/kWh (grille du 1er août 2026). L'origine du prix est affichée à l'écran.
  - Tarif de rachat du surplus : 0,04 €/kWh (arrêté tarifaire, ≤ 9 kWc, photovoltaique.info) — à vérifier à la date du rendu.
  - Prix de l'installation : interpolation linéaire entre des points de référence (1 kWc : 3 500 € ; 3 kWc : 7 500 €, soit 2 500 €/kWc comme indiqué dans le sujet ; 6 kWc : 13 000 € ; 9 kWc : 18 000 €). L'utilisateur peut saisir le montant de son devis.
  - Autoconsommation : 50 % par défaut. Chaque kWh autoconsommé fait économiser le prix du kWh, chaque kWh injecté rapporte le tarif de rachat.
  - Évolution : +2 %/an pour le prix de l'électricité, −0,5 %/an de production (vieillissement des panneaux), sur 25 ans.
  - Temps de retour = première année où les gains cumulés dépassent le coût ; un graphique compare les gains cumulés au coût.
- **Q4 (feux)**
  - Données : NASA FIRMS, API `area` (CSV), capteur VIIRS de Suomi NPP (pixels de 375 m). L'API `data_availability` donne la dernière date de l'archive `VIIRS_SNPP_SP` : un morceau de période entièrement couvert utilise l'archive, sinon le quasi temps réel `VIIRS_SNPP_NRT` (si `data_availability` ne répond pas : archive d'abord, NRT si elle est vide).
  - Zone : rectangle de N km autour du lieu (50 km par défaut). 1° de latitude ≈ 111,32 km ; 1° de longitude ≈ 111,32 × cos(latitude) km (≈ 74,6 km à Orléans).
  - Période : libre. Elle est découpée en morceaux de 5 jours (limite sûre d'une requête `area`), interrogés en parallèle (`async` / `awaitAll`), **5 requêtes à la fois au maximum** (`Semaphore`) pour respecter le quota FIRMS (5 000 transactions par tranche de 10 minutes). Une longue période est donc plus lente, pas refusée.
  - Statistiques : nombre de détections, jour avec le plus de détections, puissance radiative maximale (FRP, en MW). Une détection est un pixel chaud, pas un incendie : un même feu peut en produire des dizaines.
  - Carte : osmdroid avec tuiles OpenStreetMap, User-Agent identifiant l'application, attribution « © OpenStreetMap contributors » ; points légers (`SimpleFastPointOverlay`) pour rester fluide avec des milliers de détections.

## Répartition

- Q1, Q3, Q4, choix du lieu, navigation et favoris : Abdou Diop
- Q2 (service NASA POWER, calcul de production, tests associés) : Corentin Hervochon

# Climat & Solaire

Projet du module Développement Nomade Natif (Master 2, Université d'Orléans).
Binôme : Abdou Diop et Corentin Hervochon.

Dépôt Git : https://github.com/abdujob/ClimatSolaire

## Présentation

Notre application Android répond à quatre questions pour un lieu choisi par l'utilisateur :

1. De combien ce lieu s'est-il réchauffé depuis 1981 ?
2. Combien produiraient des panneaux solaires installés sur un toit à cet endroit ?
3. En combien d'années l'installation serait-elle amortie ?
4. Combien de départs de feux les satellites ont-ils détectés sur une période donnée ?

Toutes les réponses viennent de données ouvertes (NASA, CRE) récupérées avec des API web.

## Framework choisi

Nous avons choisi **Android natif en Kotlin**, avec Jetpack Compose et Material 3.
Nous travaillons tous les deux sous Windows, donc Android Studio était plus simple que Xcode.

## Compiler et lancer l'application

Versions utilisées :

- Android Studio Koala Feature Drop (2024.1.2) ou plus récent
- JDK 17 (celui fourni avec Android Studio)
- Android 8.0 minimum (API 26), SDK cible API 35
- Gradle 8.11.1 (wrapper inclus) et Android Gradle Plugin 8.6.0

Étapes :

1. Ouvrir le dossier du projet dans Android Studio (*File → Open*).
2. Ajouter la clé NASA FIRMS (voir juste en dessous).
3. Attendre la synchronisation Gradle, puis lancer avec *Run ▶* sur un émulateur ou un téléphone.

### Fournir la clé NASA FIRMS

La clé FIRMS (MAP_KEY) est gratuite, on l'obtient avec une adresse e-mail sur le site NASA FIRMS.
Elle n'est pas dans le dépôt Git. Il faut l'ajouter dans le fichier `local.properties` à la racine du projet :

```
FIRMS_MAP_KEY=votre_cle_ici
```

Gradle la transforme en `BuildConfig.FIRMS_MAP_KEY`, que l'on lit dans le code. Sans clé, l'application fonctionne mais l'écran des feux affiche « Clé FIRMS manquante ».

## Ce que fait l'application

**Choix du lieu.** On peut choisir un lieu de trois façons :
- en tapant une adresse, une ville ou un pays (recherche avec Nominatim). S'il y a plusieurs résultats, on choisit dans une liste ;
- avec un appui long sur une carte OpenStreetMap ;
- avec le bouton « Utiliser ma position », qui demande l'autorisation de localisation. Si l'utilisateur refuse, un message lui propose les autres méthodes.

Le lieu choisi est gardé dans un ViewModel partagé (`LieuViewModel`), donc les quatre écrans utilisent le même lieu sans le ressaisir. Tant qu'aucun lieu n'est choisi, chaque écran affiche un message qui invite à en choisir un.

**Navigation.** Une barre en bas donne accès aux quatre questions. Sur un écran large (tablette), elle devient une barre verticale à gauche (`NavigationSuiteScaffold`).

**Favoris.** Le cœur dans la barre du haut ajoute ou retire le lieu des favoris. Le menu hamburger permet d'ouvrir un favori directement ou d'aller sur l'écran « Gérer mes favoris » (ajout, suppression). Les favoris sont enregistrés en JSON dans les `SharedPreferences`, donc ils restent après la fermeture de l'application. Nous avons pris les SharedPreferences plutôt que DataStore parce qu'il s'agit d'une petite liste et que c'est plus simple.

**Sur chaque écran** : un indicateur pendant le chargement, un message d'erreur avec un bouton « Réessayer », et la source des données en bas.

## Architecture

Nous avons suivi le modèle MVVM :
- les écrans (Compose) ne font ni appel réseau ni calcul, ils observent un `StateFlow` fourni par leur ViewModel ;
- les ViewModels appellent les services et les fonctions de calcul ;
- les calculs sont des fonctions pures dans `domain/`, sans dépendance à Android ni au réseau, ce qui permet de les tester facilement ;
- les appels réseau utilisent des coroutines (fonctions `suspend`) et ne bloquent jamais l'interface.

```
app/src/main/java/fr/climatsolaire/
├── domain/            calculs (réchauffement, feux, amortissement…) et modèles
├── data/remote/       appels aux API (Retrofit) et lecture des réponses JSON et CSV
├── data/nasa/         service NASA POWER et calcul de la production solaire (Q2)
├── data/repository/   cache, favoris, choix de la source FIRMS et du tarif CRE
└── ui/                écrans et ViewModels (q1 à q4, lieu, favoris, thème, composants communs)
app/src/test/          tests unitaires JUnit
```

## API utilisées

| API | Pour quoi faire | Écran |
|---|---|---|
| NASA POWER | Température à 2 m (`T2M`) depuis 1981 | Q1 |
| NASA POWER | Ensoleillement (`ALLSKY_SFC_SW_DWN`) | Q2 |
| CRE (open data) | Prix du kWh : fichier `Option_Base.csv` de l'historique des tarifs réglementés | Q3 |
| NASA FIRMS `area` | Détections de feux par satellite | Q4 |
| NASA FIRMS `data_availability` | Savoir jusqu'à quelle date l'archive est disponible | Q4 |
| Nominatim (OpenStreetMap) | Trouver les coordonnées d'un lieu à partir de son nom | Choix du lieu |
| Tuiles OpenStreetMap | Fond de carte | Choix du lieu, Q4 |

Pour respecter les services gratuits : chaque requête envoie un User-Agent qui identifie l'application, la recherche Nominatim ne part qu'au clic sur le bouton (au plus une par seconde), les cartes affichent « © OpenStreetMap contributors », et les réponses NASA POWER de la Q1 sont gardées en cache. Un petit message s'affiche pendant 2 secondes quand c'est le cache qui est utilisé.

## Bibliothèques

- Jetpack Compose, Material 3 (avec `material3-adaptive-navigation-suite`), Navigation Compose, Lifecycle ViewModel
- Retrofit 2 et OkHttp pour les requêtes HTTP
- kotlinx.serialization pour le JSON, et le convertisseur « scalars » de Retrofit pour récupérer le CSV en texte
- osmdroid 6.1.20 pour les cartes OpenStreetMap (pas besoin de clé, contrairement à Google Maps)
- JUnit 4 pour les tests

## Tests

Les tests sont dans `app/src/test` (tests locaux sur la JVM). On les lance avec un clic droit sur le dossier puis *Run Tests*, ou avec `gradlew test`.

Ils vérifient les calculs (réchauffement, production, amortissement, rectangle autour d'un point, découpage d'une période, statistiques des feux, conversion surface → kWc) et la lecture des réponses des API (JSON NASA POWER, CSV FIRMS, CSV CRE, JSON Nominatim). Ils utilisent des réponses enregistrées dans le code, sans appel réseau réel.

## Hypothèses de calcul

### Q1 — Réchauffement

- On utilise l'API NASA POWER `monthly/point` avec le paramètre `T2M`, de 1981 à la dernière année complète. Cette API donne directement la moyenne de chaque année (clé `AAAA13`), ce qui évite de télécharger 45 ans de données journalières.
- Les valeurs `-999` (données manquantes) sont ignorées.
- Pour répondre à « de combien ? », nous calculons la **pente de la droite de tendance** (régression linéaire par moindres carrés) sur toutes les années. Le réchauffement total vaut pente × (dernière année − 1981), et on l'affiche aussi en °C par décennie.
- Nous avons préféré la pente à une simple différence entre la première et la dernière année, parce qu'une seule année très chaude ou très froide pourrait fausser le résultat.

### Q2 — Production solaire

- Le paramètre `ALLSKY_SFC_SW_DWN` est le rayonnement solaire réellement reçu au sol (ciel réel, nuages compris), sur une surface horizontale. NASA POWER le donne en moyenne journalière pour chaque mois, en kWh/m²/jour. On le multiplie par le nombre de jours du mois.
- Formule : production (kWh) = ensoleillement du mois (kWh/m²) × puissance crête (kWc) × ratio de performance.
- Le ratio de performance vaut 0,80 par défaut. Il représente les pertes (onduleur, câbles, chaleur, saleté). L'utilisateur peut le modifier.
- Si l'utilisateur donne une surface au lieu d'une puissance, on suppose des modules avec un rendement de 20 %, soit 0,20 kWc par m² (15 m² ≈ 3 kWc).
- Limite : on ne tient pas compte de l'orientation ni de l'inclinaison du toit. Un toit bien orienté produirait un peu plus. Le résultat est un ordre de grandeur, à comparer avec le simulateur PVGIS.

### Q3 — Amortissement

Les valeurs de référence sont dans `domain/HypothesesSolaires.kt`, et l'utilisateur peut toutes les changer à l'écran.

- **Production** : celle de la Q2, pour la puissance saisie.
- **Prix du kWh** : lu dans le fichier CRE « Option Base ». On prend la ligne 6 kVA en vigueur aujourd'hui (date de début la plus récente) et la colonne `PART_VARIABLE_TTC`. Il a fallu gérer le séparateur `;`, la virgule décimale (« 0,1952 ») et les dates au format JJ/MM/AAAA. Si le fichier ne se télécharge pas, on utilise 0,2001 €/kWh (grille du 1er août 2026). L'écran indique d'où vient le prix.
- **Tarif de rachat du surplus** : 0,04 €/kWh (arrêté tarifaire pour les installations jusqu'à 9 kWc, d'après photovoltaique.info). Cette valeur peut changer.
- **Prix de l'installation** : interpolation linéaire entre des valeurs de référence : 1 kWc = 3 500 €, 3 kWc = 7 500 € (2 500 €/kWc, comme dans le sujet), 6 kWc = 13 000 €, 9 kWc = 18 000 €. Ce sont des ordres de grandeur ; l'utilisateur peut entrer le prix de son devis.
- **Autoconsommation** : 50 % par défaut. Un kWh autoconsommé fait économiser le prix du kWh, un kWh injecté rapporte le tarif de rachat.
- **Évolution dans le temps** : le prix de l'électricité augmente de 2 % par an et les panneaux perdent 0,5 % de production par an. On calcule sur 25 ans.
- **Temps de retour** : la première année où les gains cumulés dépassent le coût. Un graphique compare les gains cumulés au coût.

### Q4 — Départs de feux

- On utilise l'API FIRMS `area`, qui renvoie du CSV, avec le capteur VIIRS du satellite Suomi NPP (pixels de 375 m).
- Il existe deux versions des données : l'archive (SP) et le quasi temps réel (NRT). L'API `data_availability` nous dit jusqu'à quelle date l'archive existe. Pour chaque morceau de la période, on prend l'archive si elle couvre tout le morceau, sinon le quasi temps réel.
- **Zone** : un rectangle de N km autour du lieu (50 km par défaut). Un degré de latitude fait environ 111,32 km partout. Un degré de longitude fait 111,32 × cos(latitude) km, donc il rétrécit quand on s'éloigne de l'équateur (environ 74,6 km à Orléans).
- **Période** : pas de limite de durée. Comme une requête ne couvre que quelques jours, on découpe la période en morceaux de 5 jours. Les requêtes partent en parallèle (`async` / `awaitAll`), mais au plus 5 en même temps (`Semaphore`) pour respecter le quota FIRMS (5 000 transactions par tranche de 10 minutes). Une longue période prend donc plus de temps.
- **Résultats** : nombre de détections, jour avec le plus de détections et intensité du feu le plus fort (puissance radiative, FRP, en MW).
- Une détection est un pixel chaud vu par le satellite, pas un incendie : un même feu peut donner des dizaines de détections. L'application le précise à l'utilisateur.
- Sur la carte, on affiche les points avec `SimpleFastPointOverlay` d'osmdroid, pour que la carte reste fluide même avec des milliers de détections.

## Répartition du travail

- Abdou Diop : Q1, Q3, Q4, choix du lieu, navigation, favoris
- Corentin Hervochon : Q2 (service NASA POWER, calcul de la production, tests associés)

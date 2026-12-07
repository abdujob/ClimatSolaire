# Climat & Solaire

Application mobile native **Android** (Kotlin + Jetpack Compose) qui répond à quatre questions pour n'importe quel lieu :

1. De combien ce lieu s'est-il réchauffé depuis 1981 ?
2. Combien d'énergie produiraient des panneaux solaires installés sur un toit ?
3. En combien d'années une telle installation serait-elle amortie ?
4. Combien de départs de feux les satellites y ont-ils détectés sur une période donnée ?

## Framework

- Android natif, Kotlin, Jetpack Compose (Material 3)
- Architecture : `data/remote` (API) → `data/repository` → `domain` (modèles et calculs) → `ui` (écrans Compose)

## Compiler et lancer

- **Android Studio** : Ladybug (2024.2) ou plus récent
- **JDK** : 17 (fourni avec Android Studio)
- **Android minimum** : 8.0 (API 26) · **SDK cible** : API 35
- **Gradle** : 8.11.1 (wrapper fourni) · **Android Gradle Plugin** : 8.7.3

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
| Commission de régulation de l'énergie (CRE) | Prix de l'électricité / tarifs d'achat | Q3 |
| NASA FIRMS | Départs de feux détectés par satellite | Q4 |

## Bibliothèques

- Jetpack Compose, Material 3, Navigation Compose, Lifecycle ViewModel
- Retrofit 2 + OkHttp (logging)
- kotlinx.serialization (JSON), converter-scalars (CSV FIRMS)

## Hypothèses de calcul

> À compléter par chaque membre du binôme pour ses questions.

- **Q1** : _période de référence, méthode (régression linéaire / écart de moyennes)…_
- **Q2** : _rendement des panneaux, pertes (performance ratio), surface ou puissance…_
- **Q3** : _prix de l'installation, prix du kWh, tarif de revente, part autoconsommée…_
- **Q4** : _source satellite (VIIRS/MODIS), taille de la zone autour du lieu, période…_

## Répartition

- Q1 et Q4 : Abdou Diop
- Q2 et Q3 : binôme

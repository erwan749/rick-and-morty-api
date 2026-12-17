# Rick & Morty — Clean Architecture Android

## 1. Présentation

- L'application affiche une liste de personnages tirés de l'iconique série "RICK and MORTY"
- Elle vous permet de savoir le lieu de vie de vos personnages préférés ainsi que les personnages vivant dans ce lieu !
- Avec une vibration lors de l'appui sur le bouton pour consulter le lieu 
- Utilisation de l'API : [The Rick and Morty API](https://rickandmortyapi.com/documentation)

## 2. Stack technique
- Kotlin : langage de l'ap
- Jetpack Compose : l'interface de l'ap
- Koin : l'injection de dependances 
- Ktor : les appels réseau
- Room : le cache local
- DataStore : mémorise le numéro de la prochaine page de personnages à charger
- Navigation 3 : la pile d'écrans
- Coil : le chargement des images

## 3. Architecture en couches

Le projet a été construit en clean architecture 

    ┌──────────────┐        ┌───────────────────────┐
    │ ui           │ ─────► │ presentation          │
    │ (Compose,    │        │ (intentions de        │
    │  ViewModels, │        │  navigation)          │
    │  Managers)   │        └───────────────────────┘
    └──────┬───────┘
           │ dépend de
           ▼
    ┌──────────────┐        ┌───────────────────────┐
    │ domain       │ ◄───── │ data                  │
    │ (modèles,    │ implé- │ (Ktor, Room, DTO,     │
    │  interfaces) │ mente  │  entités, repos impl) │
    └──────────────┘        └───────────────────────┘

 - Le domain est au centre, il ne dépend de rien
 - Les couches `data` et `ui` dépendent de `domain`, et ne dépendent pas l'une de l'autre
 - Ça permet en cas de changement de touché que le fichier concerner sans telescoper les autre  
 - L'inversion de dépendance permet dépendance comme changer 'API par un mock sans toucher à l'écran ni au ViewModel

## 4. Rôle de chaque dossier

| Dossier | Rôle |
|---|---|
| `domain/models` | les modèles métier |
| `domain/repositories` | les interfaces |
| `data/remote` | Les appels API |
| `data/remote/responses` | Les DTO |
| `data/local` | base de données locale |
| `data/local/objects` | Les entités Room |
| `data/repositories` | Les implémentations des interfaces du domaine |
| `di` | Les modules Koin |
| `presentation/navigation` | Les intentions de navigation |
| `ui/navigation` | La pile d'écrans |
| `ui/screens` | Les écrans |
| `ui/core/composables` | Composants réutilisables |
| `ui/core/managers` | Encapsulation du matériel du téléphone |
| `ui/core/extensions` | Les fonctions d'extension |

## 5. Injection de dépendances (Koin)

Les dépendances sont déclarées dans des modules Koin et injectées là où on en a besoin.

| Module | Fichier | Ce qu'il fournit |
|---|---|---|
| `dataModule` | `di/DataModule.kt` | le client `HttpClient` (Ktor), la base Room et ses DAO, les services `CharacterApi` / `LocationApi`, les repositories (`CharacterRepository`, `LocationRepository`) et le `VibrationManager` |
| `domainModule` | `di/DomainModule.kt` |  |
| `navigationModule` | `ui/navigation/impl/NavigationModule.kt` | les intentions de navigation (`CharactersNavigation`, `CharacterDetailsNavigation`, `LocationDetailsNavigation`) |

- `single { }` : une seule instance pour toute l'application.
- `factory { }` : une nouvelle instance à chaque demande.

## 6. Choix techniques

- **Cache d'abord** : Vérification de l'existant en local du personnage avant d'appeler l'API
- **Pas de location dans la liste** : `getCharacters` passe `null`, sinon jusqu'à 20 appels par page car un risque de couper la connexion au serveur
- **Résidents en un seul appel** l'API renvoie  un objet au lieu d'une liste s'il n'y a qu'un seul id dans la requête.
- **`LocationCard` partagée** dans `ui/core/composables`, car elle est utilisée sur deux écrans.

## 7. Navigation
- [guide détaillé](docs/navigation.md)
  

## 8. Lancer le projet

### Prérequis
- Android Studio récent, avec le JDK qu'il embarque
- Un appareil ou un émulateur sous **Android 9 (API 28)** minimum
- Une connexion Internet (les données viennent de l'API)

### Versions
| Outil | Version |
|---|---|
| Kotlin | 2.4.21 |
| Android Gradle Plugin | 9.5.1 |
| Gradle | 9.9.1 |
| minSdk / targetSdk | 28 / 34 |

### Récupérer et compiler
```bash
git clone https://github.com/erwan749/rick-and-morty-api.git
cd rick-and-morty-api
git switch features/locations
./gradlew assembleDebug
```

Pour installer directement sur un appareil branché :
```bash
./gradlew installDebug
```
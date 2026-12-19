# Jeedom Auto — Android Auto pour Jeedom

Application Android compatible **Android Auto** pour piloter et consulter votre box domotique
[Jeedom](https://www.jeedom.com) depuis l'écran de la voiture.

> Projet communautaire, non affilié à Jeedom SAS.

## Télécharger

[**Télécharger le dernier APK**](https://github.com/abarthau/Jeedom-AndroidAuto/releases/latest/download/jeedom-auto.apk) — ou scannez avec le téléphone :

<img src="docs/qr-apk.png" alt="QR code du dernier APK" width="220">

## Pourquoi pas les designs HTML de Jeedom ?

Android Auto **n'autorise pas l'affichage de pages web** (WebView) dans les applications tierces :
seuls les gabarits natifs de la [Car App Library](https://developer.android.com/training/cars/apps)
sont permis. L'application recrée donc vos vues Jeedom avec ces gabarits, dans la catégorie officielle
[IoT](https://developer.android.com/training/cars/apps/iot) prévue pour la domotique :

| Écran voiture | Contenu |
|---|---|
| **Accueil** (grille) | Tuile *Favoris* + une tuile par objet Jeedom (pièce) |
| **Favoris** (grille) | Votre « design » voiture : les commandes choisies, valeurs et boutons |
| **Objet** (liste) | Équipements de l'objet avec un résumé de leurs valeurs |
| **Équipement** (liste) | Valeurs (infos) puis boutons d'action exécutables |

Chaque écran se rafraîchit à l'affichage et via le bouton ⟳.

## Configuration (sur le téléphone)

1. Dans Jeedom : **Réglages › Système › Configuration › API**, copiez la clé API et vérifiez que
   l'accès API JSON-RPC est activé.
2. Ouvrez *Jeedom Auto* sur le téléphone, saisissez l'URL (de préférence l'URL **externe HTTPS**,
   car le téléphone n'est pas sur votre Wi-Fi dans la voiture) et la clé API.
3. **Tester la connexion** liste les objets et commandes avec leurs IDs.
4. Facultatif : renseignez les IDs d'objets à afficher et les IDs des commandes favorites, puis
   **Enregistrer**.

Limites actuelles : seules les commandes action sans paramètre (`subType = other`) sont exécutables ;
les curseurs, couleurs, listes et messages ne sont pas encore pris en charge. Android Auto limite aussi
le nombre d'éléments par écran (souvent 6 sur une grille).

## Compiler

- **GitHub Actions** : chaque push sur `main` compile l'APK debug ; un tag `vX.Y.Z` publie une
  Release avec l'APK (`git tag v0.2.0 && git push origin v0.2.0`).
- **Android Studio** (Ladybug ou plus récent) : *File › Open* sur ce dossier, puis *Run*.
- En ligne de commande avec Gradle 8.11 et JDK 17 : `gradle assembleDebug`.

## Tester sans voiture

1. Sur le téléphone, Android Auto › Paramètres : touchez 10 fois *Version* pour activer le mode
   développeur, puis activez **Sources inconnues** (nécessaire pour une app non publiée sur le Play Store).
2. Menu ⋮ › *Démarrer le serveur de l'unité principale*.
3. Sur le PC, installez le **Desktop Head Unit** (SDK Manager › SDK Tools › *Android Auto Desktop Head Unit Emulator*), puis :
   ```
   adb forward tcp:5277 tcp:5277
   desktop-head-unit
   ```

## Structure

```
app/src/main/java/fr/jeedomauto/app/
├── MainActivity.kt          Réglages sur le téléphone
├── data/                    Client JSON-RPC Jeedom, modèles, cache, réglages
└── car/                     Service Android Auto, session et écrans (gabarits)
```

API utilisée : `core/api/jeeApi.php` (JSON-RPC 2.0) — `jeeObject::full`, `cmd::execCmd`, `ping`, `version`.

## Licence

MIT

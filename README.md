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

### 1. Récupérer la clé API dans Jeedom

1. Connectez-vous à Jeedom avec un compte **administrateur** (depuis un ordinateur, c'est plus confortable).
2. Ouvrez le menu **Réglages › Système › Configuration**.
3. Cliquez sur l'onglet **API**.
4. En haut de l'onglet se trouve la **clé API générale** du core (une longue suite de lettres et de
   chiffres). Cliquez dans le champ, sélectionnez tout et copiez-la.
   - Ne la confondez pas avec la clé « professionnels » (gestion de parc, souvent vide) ni avec
     les clés des plugins listées plus bas.
5. Dans le même onglet, réglez l'accès **JsonRPC** (c'est l'API qu'utilise l'application) :

   | Valeur | Fonctionne dans la voiture ? |
   |---|---|
   | **Désactivée** | Non : l'API est fermée |
   | **Localhost** | Non : seule la box Jeedom elle-même peut l'appeler |
   | **IP blanche** | Seulement depuis les IPs listées dans l'onglet *Sécurité* ; en 4G l'IP du téléphone change, donc en pratique non |
   | **Activé** | **Oui** : nécessaire pour l'usage en voiture |

6. Cliquez sur **Sauvegarder** (en haut à droite) si vous avez changé un réglage.

Pour transférer la clé sur le téléphone sans la recopier à la main, envoyez-la-vous dans une note
ou un message privé, collez-la dans l'application, puis supprimez ce message.

> **Sécurité.** La clé générale donne un accès complet à votre Jeedom : ne la partagez jamais et ne
> la publiez pas (capture d'écran, issue GitHub…). Avec l'accès JsonRPC sur *Activé*, utilisez une
> URL **HTTPS** (accès DNS Jeedom ou reverse proxy) pour que la clé ne circule pas en clair sur
> Internet. En cas de fuite, régénérez la clé dans ce même onglet puis saisissez la nouvelle dans
> l'application. La documentation Jeedom recommande d'éviter la clé générale « autant que possible » ;
> elle reste pour l'instant nécessaire, car l'application lit tous les objets via les méthodes du core.

Référence : [documentation Jeedom, onglet API](https://github.com/jeedom/core/blob/master/docs/fr_FR/administration.md#onglet-api).

### 2. Saisir les réglages dans l'application

1. Ouvrez *Jeedom Auto* sur le téléphone.
2. **URL de Jeedom** : de préférence l'URL **externe HTTPS** (ex. `https://xxxx.eu.jeedom.link`),
   car dans la voiture le téléphone n'est pas sur votre Wi-Fi. Une adresse locale
   (`http://192.168.x.x`) ne marchera qu'à la maison.
3. **Clé API** : collez la clé générale copiée à l'étape 1.
4. Touchez **Tester la connexion** : en cas de succès, l'application affiche la version de Jeedom et
   la liste des objets et commandes avec leurs IDs.
   - Erreur parlant de clé API ou d'autorisation : mauvaise clé, ou accès JsonRPC pas sur *Activé*.
   - `Réponse invalide de Jeedom` : l'URL ne pointe pas vers Jeedom (vérifiez-la dans un navigateur).
   - Délai dépassé : Jeedom n'est pas joignable depuis ce réseau (essayez l'URL externe).
5. Facultatif : renseignez les IDs d'objets à afficher et les IDs des commandes favorites, puis
   **Enregistrer**.

Limites actuelles : seules les commandes action sans paramètre (`subType = other`) sont exécutables ;
les curseurs, couleurs, listes et messages ne sont pas encore pris en charge. Android Auto limite aussi
le nombre d'éléments par écran (souvent 6 sur une grille).

## Compiler

- **GitHub Actions** : chaque push sur `main` compile l'APK debug ; un tag `vX.Y.Z` publie une
  Release avec l'APK (`git tag v0.2.0 && git push origin v0.2.0`).
- **Android Studio** (Ladybug ou plus récent) : *File › Open* sur ce dossier, puis *Run*.
- En ligne de commande avec Gradle 8.11 et JDK 17 : `gradle assembleDebug`.

## Faire apparaître l'app dans Android Auto

Android Auto n'affiche dans la voiture que les applications installées depuis une **source de
confiance (Google Play)**. L'option développeur *Sources inconnues* ne s'applique **pas** aux
applications basées sur la Car App Library comme celle-ci
([doc Google](https://developer.android.com/training/cars/testing)). Un APK installé depuis le
navigateur fonctionne donc sur le téléphone, mais **n'apparaît pas dans la voiture**.

Solutions :

1. **Installer l'APK via ADB en le déclarant installé par le Play Store** (contournement courant
   chez les développeurs, non documenté par Google) :
   - activez le *débogage USB* du téléphone (Paramètres › À propos › touchez 7 fois *Numéro de build*,
     puis Options pour les développeurs › Débogage USB) ;
   - installez les [platform-tools Android](https://developer.android.com/tools/releases/platform-tools)
     sur le PC, branchez le téléphone, puis :
     ```
     adb uninstall fr.jeedomauto.app
     adb install -i com.android.vending jeedom-auto.apk
     ```
   - à refaire à chaque mise à jour (`adb install -r -i com.android.vending jeedom-auto.apk`).
2. **Google Play, piste de test interne** (solution officielle et durable) : compte développeur
   Google Play (25 $ une fois), puis publication de l'app en *test interne* pour vous seul.
   L'app s'installe et se met à jour depuis le Play Store et apparaît dans la voiture.
3. **Sur le PC avec le Desktop Head Unit** (pour développer sans voiture) :
   - dans Android Auto › Paramètres, touchez 10 fois *Version* pour activer le mode développeur ;
   - menu ⋮ › *Démarrer le serveur de l'unité principale* ;
   - installez le **Desktop Head Unit** (SDK Manager › SDK Tools ›
     *Android Auto Desktop Head Unit Emulator*), puis :
     ```
     adb forward tcp:5277 tcp:5277
     desktop-head-unit
     ```

Vérifiez aussi dans Android Auto › Paramètres › *Personnaliser le lanceur* que l'app n'est pas masquée.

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

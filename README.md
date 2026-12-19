# Phoenix2000 Radio

Application Android pour écouter des streams radio, aux couleurs de Phoenix2000.

## Fonctions

- **Lecteur** : lecture/pause, station précédente/suivante, égaliseur animé.
- **Stations** : ajout d'un lien de stream (mp3, aac, HLS .m3u8, playlists .m3u/.pls), test avant enregistrement, modification et suppression.
- **Arrêt programmé** : 15 min à 2 h ou durée personnalisée (5 min à 4 h), +15 min, son qui baisse sur la dernière minute.
- Lecture en arrière-plan, écran éteint, avec contrôles dans la notification et sur l'écran de verrouillage. Pause automatique si le casque est débranché.

Android 7.0 minimum.

## Obtenir l'APK

### Option A : Android Studio (sur un ordinateur)
1. Ouvrir Android Studio → *Open* → choisir le dossier `Phoenix2000Radio`.
2. Attendre la fin de la synchronisation Gradle.
3. Menu *Build* → *Build App Bundle(s) / APK(s)* → *Build APK(s)*.
4. L'APK se trouve dans `app/build/outputs/apk/debug/app-debug.apk`.

Téléphone branché en USB avec le débogage USB activé : le bouton ▶ *Run* installe directement l'appli.

### Option B : GitHub (sans rien installer)
1. Créer un dépôt GitHub et y envoyer ce dossier.
2. L'onglet *Actions* construit l'APK automatiquement (fichier `.github/workflows/build-apk.yml`).
3. Télécharger l'artefact `Phoenix2000Radio-apk` depuis le résumé de l'exécution.

### Option C : ligne de commande
Avec le SDK Android installé (`ANDROID_HOME` défini) : `./gradlew assembleDebug`

## Installer sur le téléphone
1. Copier `app-debug.apk` sur le téléphone (câble, e-mail, Drive…).
2. L'ouvrir ; Android demande d'autoriser l'installation depuis cette source → accepter.
3. Lancer **Phoenix2000 Radio**, aller dans *Stations* et coller le lien de votre stream.

## Structure
- `PlaybackService.kt` : lecteur Media3/ExoPlayer en service, résolution des playlists.
- `SleepTimer.kt` : minuteur d'arrêt avec fondu.
- `Stations.kt` : stockage des stations sur l'appareil.
- `ui/` : écrans Compose (Lecteur, Stations, Minuteur) et charte de couleurs (`Theme.kt`).

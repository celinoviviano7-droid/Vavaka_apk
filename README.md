# 🙏 Vavaka — Application Android

Application de prière chrétienne avec 4 fonctionnalités principales.

## Fonctionnalités
- **Prières** : 9 prières classiques (Notre Père, Je vous salue Marie, prières du matin/soir, etc.) avec verset du jour
- **Méditation** : Minuteur avec cercle de progression (5 à 30 minutes)
- **Journal** : Enregistrement des intentions de prière (base de données Room locale)
- **Rappels** : Notifications quotidiennes pour 5 horaires de prière

---

## Importer dans Android Studio

### Étape 1 — Ouvrir le projet
1. Ouvrez **Android Studio**
2. Cliquez sur **File → Open**
3. Naviguez jusqu'au dossier `PriereApp` extrait
4. Cliquez **OK**

### Étape 2 — Synchroniser Gradle
- Android Studio va automatiquement détecter les fichiers Gradle
- Attendez que la barre de progression en bas termine
- Si une erreur apparaît, cliquez **File → Sync Project with Gradle Files**

### Étape 3 — Ajouter les icônes de l'application (ic_launcher)
- Faites clic droit sur `res` → **New → Image Asset**
- Choisissez une icône (ou laissez celle par défaut)
- Cliquez **Next → Finish**

### Étape 4 — Lancer l'application
- Connectez votre téléphone Android en **USB avec le débogage USB activé**
- Ou lancez un **émulateur** (AVD Manager)
- Cliquez sur le bouton **▶ Run** vert

---

## Résolution des problèmes courants

**Erreur "Room compiler" :** Ouvrez `app/build.gradle` et remplacez :
```
annotationProcessor 'androidx.room:room-compiler:2.6.1'
```
par :
```
kapt 'androidx.room:room-compiler:2.6.1'
```
Et ajoutez en haut du fichier : `id 'kotlin-kapt'`

**Erreur de minSdk :** Si votre téléphone est ancien (Android < 7), changez `minSdk 24` en `minSdk 21` dans `app/build.gradle`

**Notifications non reçues :** Sur Android 13+, acceptez la permission de notifications quand l'application la demande.

---
[[ Réel demo apk](https://github.com/celinoviviano7-droid/Vavaka_apk/blob/main/R%C3%A9el_demo_apk.mp4)](https://github.com/celinoviviano7-droid/Vavaka_apk/blob/20fff2c794d23ab9f8bc9e110ee17f56ad082092/R%C3%A9el_demo_apk.mp4)
---
## Structure du projet
```
PriereApp/
├── app/src/main/
│   ├── java/com/priereapp/
│   │   ├── MainActivity.kt
│   │   ├── prayers/
│   │   │   ├── PrayerData.kt
│   │   │   └── PrayersFragment.kt
│   │   ├── timer/
│   │   │   └── TimerFragment.kt
│   │   ├── journal/
│   │   │   ├── JournalDatabase.kt
│   │   │   └── JournalFragment.kt
│   │   └── reminders/
│   │       └── RemindersFragment.kt
│   └── res/
│       ├── layout/      (écrans XML)
│       ├── drawable/    (icônes et styles)
│       ├── navigation/  (nav_graph.xml)
│       ├── menu/        (barre de navigation)
│       └── values/      (couleurs, textes, thèmes)
```

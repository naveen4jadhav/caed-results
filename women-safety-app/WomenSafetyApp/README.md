# Women Safety & Emergency Alert App (Android, Java)

A student project: an Android app with SOS alerts, live location sharing,
emergency contacts, and nearby police station information.

The step-by-step guides are in [`../docs`](../docs).

## Progress

| Week | Feature | Status |
|------|---------|--------|
| 1 | Project setup + Home screen (SOS button, quick actions, helpline buttons) | Done |
| 2 | Emergency Contacts (add, list, delete, Room database) | Next |
| 3 | Location + full SOS (SMS to all contacts, call 112) | — |
| 4 | Nearby police stations + live location sharing | — |
| 5 | Extras (shake to SOS, siren) + testing | — |

## How to open this project

1. Install **Android Studio** (free) from <https://developer.android.com/studio>.
2. In Android Studio choose **File → Open** and select this `WomenSafetyApp` folder.
3. Wait for **Gradle sync** to finish (the first time it downloads files, so it needs internet).
   If Android Studio suggests upgrading the Android Gradle Plugin, you can accept.
4. Connect an Android phone with **USB debugging** turned on, and press the green **Run ▶** button.

## Project details

| Item | Value |
|------|-------|
| Language | Java 11 |
| Package name | `com.example.womensafety` |
| Minimum Android | 7.0 (API 24) |
| Target Android | 15 (API 35) |
| Build system | Gradle 8.9, Android Gradle Plugin 8.7.3 |

## Files written in Week 1

```
app/src/main/
 ├── AndroidManifest.xml                    app name, icon, theme, screens
 ├── java/com/example/womensafety/
 │    └── MainActivity.java                 Home screen logic
 └── res/
      ├── layout/activity_main.xml          Home screen design
      ├── values/colors.xml                 all colours
      ├── values/strings.xml                all text
      ├── values/themes.xml                 app theme (Material 3, red)
      └── drawable/                         icons (contacts, location, police, app icon)
```

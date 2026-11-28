# Women Safety & Emergency Alert App (Android, Java)

A student project: an Android app with SOS alerts, live location sharing,
emergency contacts, and nearby police station information.

The step-by-step guides are in [`../docs`](../docs).

## Progress

| Week | Feature | Status |
|------|---------|--------|
| 1 | Project setup + Home screen (SOS button, quick actions, helpline buttons) | Done |
| 2 | Emergency Contacts (add, edit, delete, pick from phone book, Room database) | Done |
| 3 | Real SOS: location, SMS with map link to all contacts, dialer with 112, permissions | Done |
| 4 | Nearby police stations (OpenStreetMap) + live location sharing (foreground service) | Done |
| 5 | Shake to SOS (with countdown), loud siren, final testing, APK and demo plan | Done |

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

## Files

```
app/src/main/
 ├── AndroidManifest.xml                    app name, icon, theme, list of screens
 ├── java/com/example/womensafety/
 │    ├── MainActivity.java                 Home screen (Week 1, updated Week 2)
 │    ├── ContactsActivity.java             list of emergency contacts (Week 2)
 │    ├── AddContactActivity.java           add / edit a contact (Week 2)
 │    ├── ContactAdapter.java               fills the contacts list (Week 2)
 │    ├── InsetsUtil.java                   status bar padding helper (Week 2)
 │    ├── extras/
 │    │    ├── ShakeDetector.java           the shake rule (Week 5)
 │    │    ├── ShakeSensor.java             accelerometer connection (Week 5)
 │    │    └── SirenPlayer.java             loud siren (Week 5)
 │    ├── police/
 │    │    ├── PoliceStationsActivity.java  nearby police stations screen (Week 4)
 │    │    ├── PoliceStationFinder.java     searches OpenStreetMap (Week 4)
 │    │    ├── OverpassParser.java          reads the JSON answer (Week 4)
 │    │    ├── PoliceStationAdapter.java    fills the list (Week 4)
 │    │    ├── PoliceStation.java           one station (Week 4)
 │    │    └── GeoUtils.java                distance maths (Week 4)
 │    ├── live/
 │    │    └── LocationSharingService.java  live location foreground service (Week 4)
 │    ├── sos/
 │    │    ├── SosMessage.java              SMS text + Google Maps link (Week 3)
 │    │    ├── LocationHelper.java          finds the current location (Week 3)
 │    │    └── SosManager.java              sends the SMS to every contact (Week 3)
 │    └── data/
 │         ├── Contact.java                 Room Entity: contacts table (Week 2)
 │         ├── ContactDao.java              Room DAO: database actions (Week 2)
 │         └── AppDatabase.java             Room Database (Week 2)
 └── res/
      ├── layout/                           screen designs (activity_*.xml, item_contact.xml)
      ├── values/                           colours, text, theme
      └── drawable/                         icons and shapes

app/src/test/java/com/example/womensafety/
 ├── PhoneNumberTest.java                   automatic tests for phone number checks (Week 2)
 ├── sos/SosMessageTest.java                automatic tests for the SOS and live messages (Weeks 3-4)
 ├── extras/ShakeDetectorTest.java          shake rule tests (Week 5)
 ├── police/GeoUtilsTest.java               distance tests (Week 4)
 └── police/OverpassParserTest.java         OpenStreetMap JSON tests (Week 4)
```

Run the tests with `./gradlew testDebugUnitTest`, or in Android Studio right-click
`PhoneNumberTest` or `SosMessageTest` and choose **Run**.

## Testing the SOS safely (Week 3)

- Every SOS sends **real SMS** from the phone's SIM. Use test contacts who know you are testing.
- After the SOS the dialer opens with **112**. Do **not** press call while testing.
- Live location (Week 4) sends an SMS at the start, every 10 minutes, and at the end.
  Test with 30 minutes and one contact first.

## Building an APK

`./gradlew assembleDebug` (or **Build → Build APK(s)** in Android Studio) creates
`app/build/outputs/apk/debug/app-debug.apk`, which can be installed on any Android 7.0+ phone.

## Data credit

Police station data © [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors.
The siren sound (`res/raw/siren.wav`) was generated for this project (two sine tones) and is free to use.

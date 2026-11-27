# Women Safety & Emergency Alert App (Android, Java)

A student project: an Android app with SOS alerts, live location sharing,
emergency contacts, and nearby police station information.

The step-by-step guides are in [`../docs`](../docs).

## Progress

| Week | Feature | Status |
|------|---------|--------|
| 1 | Project setup + Home screen (SOS button, quick actions, helpline buttons) | Done |
| 2 | Emergency Contacts (add, edit, delete, pick from phone book, Room database) | Done |
| 3 | Location + full SOS (SMS to all contacts, call 112) | Next |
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
 │    └── data/
 │         ├── Contact.java                 Room Entity: contacts table (Week 2)
 │         ├── ContactDao.java              Room DAO: database actions (Week 2)
 │         └── AppDatabase.java             Room Database (Week 2)
 └── res/
      ├── layout/                           screen designs (activity_*.xml, item_contact.xml)
      ├── values/                           colours, text, theme
      └── drawable/                         icons and shapes

app/src/test/java/com/example/womensafety/
 └── PhoneNumberTest.java                   automatic tests for phone number checks (Week 2)
```

Run the tests with `./gradlew testDebugUnitTest`, or in Android Studio right-click
`PhoneNumberTest` and choose **Run**.

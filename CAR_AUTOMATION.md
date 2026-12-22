# Car Automation

An Android app that runs your own automation "flows" when your phone connects to Android Auto.

A flow is a named list of actions that run in order. Every flow that is switched on runs once each time the phone starts projecting to Android Auto. You can also run any flow by hand with **Run now**.

## Status

- The debug APK builds successfully (`BUILD SUCCESSFUL`, about 12.4 MB, signed with the debug key).
- **Not yet tested on a phone or in a car.** Treat it as an early version.

## Download

[`release/CarAutomation-1.0.0-debug.apk`](release/CarAutomation-1.0.0-debug.apk) is a debug build for testing, not for the Play Store. To install it on your phone:

1. Copy the APK to the phone and open it.
2. Allow **Install unknown apps** when asked.

Needs Android 8.0 (API 26) or newer.

## Using it

1. Open **Car Automation**. It comes with a sample flow called **Start driving**.
2. Tap **Run now** to test a flow without a car. The result of each action is shown at the bottom of the screen.
3. Tap **New flow**, give it a name, add actions, and tap **Save**.
4. Turn on **Run flows on Android Auto connect** and allow notifications.
5. Connect to Android Auto. Every enabled flow runs once. While monitoring is on, a notification shows *Waiting for Android Auto* or *Connected to Android Auto*.

## Actions

| Action | Parameter | What it does |
|--------|-----------|--------------|
| Notify | Message text | Shows a notification |
| Volume | Percent 0-100 | Sets media volume |
| Play / Pause / Next track | none | Sends a media button press |
| Navigate | Destination, e.g. `Home` | Starts Google Maps navigation |
| Open app | Package name, e.g. `com.spotify.music` | Launches an installed app |
| Vibrate | Milliseconds | Vibrates the phone |
| Wait | Milliseconds | Pauses before the next action |

## Known limitations

- Android may block **Navigate** and **Open app** when they run in the background. If that happens, the run log shows an error.
- **Play / Pause / Next track** only work if a music app is already active.
- Flows run when Android Auto connects. There are no other triggers yet (time, location, incoming call, and so on).
- You can't edit a flow after saving it. Delete it and create it again.

## How it works

| File | Role |
|------|------|
| `service/CarMonitorService.kt` | Foreground service that watches `CarConnection` and runs enabled flows when projection starts |
| `service/BootReceiver.kt` | Restarts monitoring after a reboot if it was turned on |
| `engine/FlowRunner.kt` | Runs a flow's actions in order and returns a log line for each one |
| `data/FlowStore.kt` | Saves flows as JSON in app-private storage |
| `data/model/AutomationFlow.kt` | Flow and action data model |
| `ui/` | Jetpack Compose screens: flow list and flow builder |

Under `app/src/main/java/com/carautomation/app/`.

## Building from source

Requirements: Android Studio (the bundled JBR) and Android SDK platform 37.

```
gradlew assembleDebug
```

Or in Android Studio: **Build → Build APK(s)**. The output is `app/build/outputs/apk/debug/app-debug.apk`.

Versions used: Gradle 9.6.0, Android Gradle Plugin 9.5.3, Kotlin 2.4.21, compileSdk 37, targetSdk 36, minSdk 26.

**Behind a corporate proxy that inspects HTTPS traffic**, Gradle may fail with *"Plugin … was not found"* or *"PKIX path building failed"*. To fix it, add your company's root certificate to a Java truststore, and point Gradle at it in `~/.gradle/gradle.properties`:

```
systemProp.javax.net.ssl.trustStore=C:/path/to/truststore.jks
systemProp.javax.net.ssl.trustStorePassword=changeit
```

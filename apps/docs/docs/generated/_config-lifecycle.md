{/* GENERATED from the Config Contract. Do not edit. */}

| Field | Type | Default | Platforms | Units | Description |
| --- | --- | --- | --- | --- | --- |
| `lifecycle.stopOnTerminate` | `boolean` | `true` | Android, iOS | — | Stop tracking when the application is terminated.<br/>**Android:** `true`: the service stops when the user removes the app from Recents or force-stops it. After a system kill (low memory, crash), Android restarts it (on Android 10 and older, it stops). Back, which finishes the Activity on Android 12+, does not stop it. `false`: the service also keeps running after the user removes the app. With `enableHeadless`, the headless handler gets the events while no app UI is alive.<br/>**iOS:** `false` enables native continuation after the app is terminated. |
| `lifecycle.startOnBoot` | `boolean` | `false` | Android | — | Start the background service when the device boots. |
| `lifecycle.enableHeadless` | `boolean` | `false` | Android | — | Send events to the `registerHeadlessHandler` handler while no app UI is alive: after the app is closed with `stopOnTerminate: false`, or after the service restarts or the device boots. While the app is alive, events go only to the `onX` listeners. |

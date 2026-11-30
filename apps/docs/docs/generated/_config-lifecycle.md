{/* GENERATED from the Config Contract. Do not edit. */}

| Field | Type | Default | Platforms | Units | Description |
| --- | --- | --- | --- | --- | --- |
| `lifecycle.stopOnTerminate` | `boolean` | `true` | Android, iOS | — | Stop tracking when the application is terminated.<br/>**Android:** `false` keeps the service alive after the app is closed and restarts it after Android kills the process. `true` stops it in both cases. With `false` and `enableHeadless`, the headless handler gets the events while no app UI is alive.<br/>**iOS:** `false` enables native continuation after the app is terminated. |
| `lifecycle.startOnBoot` | `boolean` | `false` | Android | — | Start the background service when the device boots. |
| `lifecycle.enableHeadless` | `boolean` | `false` | Android | — | Send events to the `registerHeadlessHandler` handler while no app UI is alive: after the app is closed with `stopOnTerminate: false`, or after the service restarts or the device boots. While the app is alive, events go only to the `onX` listeners. |

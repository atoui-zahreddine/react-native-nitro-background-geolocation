---
sidebar_position: 6
---

# Headless Tasks

Headless tasks run while no app UI is alive but background tracking continues. The native service spins up a lightweight JS context to execute the registered handler on each location, stationary, or activity event.

> **Platform:** Android only. iOS does not support killed-state JS execution — see [Native Continuation](./platform-quirks#ios-native-continuation) for the iOS pattern.

## How it works

The handler runs only when you set `lifecycle.enableHeadless: true` and no app UI is alive. That is the case:

- after the app is closed (all Activities destroyed) with `stopOnTerminate: false`,
- after Android kills the process and restarts the service (`stopOnTerminate: false`),
- after the device boots (`startOnBoot: true`).

In those states:

1. The Android service keeps tracking.
2. On each event, the service starts a fresh JS context.
3. It invokes your handler with a typed `HeadlessEvent` payload.

When the app UI comes back, events go to the `onX` listeners again and the handler stops.

## Upgrading from 2.x

- Add `lifecycle.enableHeadless: true` to `configure`. Without it, the handler no longer runs.
- The handler no longer runs while the app is alive. Use the `onX` listeners for that time.
- With `stopOnTerminate: true`, when Android kills the process, the service now stops instead of restarting with no app.

## Registration

Call `registerHeadlessHandler` **at module load** in your entry file — top-level, before `registerRootComponent` (Expo) or `AppRegistry.registerComponent` (bare RN). The native service re-runs your entry file in a fresh JS context per event; if registration is gated behind a React effect or any async work, it arrives too late.

```ts
// index.js
import { registerRootComponent } from 'expo';
import { registerHeadlessHandler } from 'react-native-nitro-background-geolocation';

import App from './src/App';

registerHeadlessHandler(async (event) => {
  switch (event.event) {
    case 'location':
      console.log('Location:', event.location.latitude, event.location.longitude);
      break;
    case 'stationary':
      console.log('Stationary:', event.location.radius);
      break;
    case 'activity':
      console.log('Activity:', event.activity.type);
      break;
  }
});

registerRootComponent(App);
```

The handler receives a typed discriminated union — narrow on `event.event` to access the correct payload.

```ts
type HeadlessEvent =
  | { event: 'location'; location: Location }
  | { event: 'stationary'; location: StationaryLocation }
  | { event: 'activity'; activity: Activity };
```

## Configuration

Opt in with `enableHeadless`. Without it, the handler never runs and the service starts no JS context:

```ts
await BackgroundGeolocation.configure({
  lifecycle: {
    stopOnTerminate: false,
    startOnBoot: true,
    enableHeadless: true,
  },
  // ... other groups
});
```

In development, `configure` warns when `enableHeadless` is `true` but no handler is registered.

> The library owns the headless task name internally — you do not pass a `headlessTaskName` option. The library registers `AppRegistry.registerHeadlessTask` against its own internal name when you call `registerHeadlessHandler`.

## Calling `registerHeadlessHandler` more than once

The latest call replaces the previous handler. There is one active handler at a time.

## Headless handler vs onLocation

Each event goes to exactly one of them.

| | `onLocation` | Headless handler |
|---|---|---|
| App foreground | Fires | Does not fire |
| App background | Fires | Does not fire |
| App closed or killed | Does not fire | Fires (Android only, with `enableHeadless`) |
| Use case | UI updates, in-app logic | Background persistence, server sync |

## Constraints

- Do not rely on module-level state from your running app. After a process kill, restart or boot, the handler runs in a fresh JS context. After the app is only closed, React Native may reuse the existing context.
- Long-running async work may be killed by the OS. Keep handlers fast (sub-second).
- If you only need to POST to a server, the plugin's built-in [HTTP posting](./http-posting) is usually a better fit — no JS round-trip required.

## Without a handler

`stopOnTerminate: false` is a valid configuration without `registerHeadlessHandler`. The native service keeps running and persisting locations; on the next app launch, drain them via `getLocations()` or `getValidLocationsAndDelete()`. This matches the iOS [Native Continuation](./platform-quirks#ios-native-continuation) pattern.

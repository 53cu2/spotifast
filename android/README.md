# Spotifast for Android

This is the first native Android part of the fork. It is intentionally separate
from the Rust desktop application while the mobile architecture is established.

## What works

- Reads music the user has allowed Android to share with the app.
- Lists audio in the device's media library.
- Plays a selected song, keeps playing in the background, and publishes Android
  system media controls through a `MediaSessionService`.

This is a local music player. It does not yet sign in to Spotify, browse a
Spotify library, or stream Spotify audio.

## Build and run

1. Open the `android/` directory in Android Studio Ladybug or later.
2. Let Android Studio install the Android 35 SDK if it is missing.
3. Run the `app` configuration on a phone or emulator running Android 8.0 or
   newer.
4. Grant the audio-library permission when prompted, then tap a track.

Android 13 and newer asks for `READ_MEDIA_AUDIO`; Android 8 through 12 uses
the older `READ_EXTERNAL_STORAGE` permission. The app reads only the music
library that permission exposes. It does not upload or scan files outside it.

## Next Android milestones

1. Album, artist, playlist, search and queue views over the local library.
2. Artwork, lock-screen seek controls and resumption tests.
3. Spotify account and playback integration, designed independently of local
   library playback and without weakening Android's storage permission model.

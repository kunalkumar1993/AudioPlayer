# AudioPlayer

![AudioPlayer banner](docs/audio-player-banner.svg)

**AudioPlayer** is a simple Android audio player built with Java and Android's native `MediaPlayer` API. It supports playing an audio file selected from the device or streaming audio from a direct URL, with essential playback and seeking controls.

## Features

- Play audio from a direct HTTPS URL.
- Pick an audio file from the device using the Android document picker.
- Play, pause, stop, and replay audio.
- Seek through a track with a progress bar.
- Display the current playback position and total duration.
- Handle loading, completion, and playback errors.
- Release player resources with the Activity lifecycle.

## Tech Stack

- Java
- Android SDK
- Android `MediaPlayer` API
- Android Support Library / AppCompat
- Android Gradle Plugin 3.0.1 and Gradle 4.1 (legacy project configuration)

## Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/kunalkumar1993/AudioPlayer.git
   ```
2. Open the project in Android Studio.
3. Allow Gradle to sync using the project's legacy Gradle configuration.
4. Run the `app` configuration on an Android device or emulator.

## How to Use

**Stream audio:** Enter a direct HTTPS URL to an audio file in the source field and tap **Stream from URL**. The sample screen is prefilled with a public MP3 demo URL; replace it with an HTTPS audio URL you control when testing. Cleartext HTTP is disabled by default in the app manifest.

**Play a local file:** Tap **Choose local audio file** and select an audio file using the Android file picker.

Use **Play**, **Pause**, and **Stop** to control playback. Drag the seek bar to move to a different position in the track.

## Notes and Limitations

- Supported audio formats depend on the Android device's platform decoders.
- URL streaming requires an internet connection and a direct, reachable audio resource. A web page or HTML player URL is not an audio stream URL.
- This is a basic foreground player. Playback is paused when the Activity stops; background playback, a media notification, playlists, and audio focus management are not implemented yet.
- The repository uses an older Android Gradle Plugin, Gradle wrapper, and Support Library. A modernization pass may be required for current Android Studio versions.

---

Built with Java and Android `MediaPlayer`.
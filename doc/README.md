# Tubular

Tubular is a privacy-friendly Android app for watching and listening to YouTube and other
supported services. It is a fork of [NewPipe](https://github.com/TeamNewPipe/NewPipe) with
extra features for SponsorBlock, ReturnYouTubeDislike, playback control and search.

It is based on NewPipe 0.29.3. The app does not require a Google account and does not use the
official YouTube API.

## Features

Everything from NewPipe, plus:

- **SponsorBlock:** skip sponsors, intros, outros, self-promotion and other segments, per
  category. Segments can be skipped automatically, manually, or only highlighted. Categories have
  their own colours on the seek bar, and you can submit and vote on segments. Channels can be
  whitelisted.
- **ReturnYouTubeDislike:** show dislike counts for YouTube videos, optionally as a percentage,
  and optionally override like and view counts.
- **Channel blacklist:** long press a video and choose *Blacklist channel* to hide that channel
  from search results. Manage the list under *Settings > Channel blacklist*.
- **Search filter:** *Exclude videos under 5 minutes* in the search menu hides short videos from
  the results. Channels and playlists are not affected.
- **Playback speed:** extra speeds up to 5x, and a maximum playback speed setting.
- **Tempo gestures:** a middle gesture area in the main player for changing tempo (and pitch),
  with a configurable area width.
- **Seek and skip options:** allow seeking instead of skipping when an external media button is
  pressed, adjustable swipe areas, and chain skipping.
- **Kiosk toggle:** show or hide kiosks in the drawer.

## Installation

Build Tubular yourself (see below) and install the resulting APK.

Debug builds get a different application id from the release build (`.debug`, or
`.debug.<branch>` when built from a branch), so they can be installed next to each other.

Minimum Android version: 6.0 (API 23). Target SDK: 35.

## Building

Requirements:

- JDK 21 (the Gradle toolchain is set to 21)
- Android SDK with platform 37 installed
- Git (the build reads the current branch name for the debug suffix)

```bash
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`. Run the unit tests with:

```bash
./gradlew testDebugUnitTest
```

### Extractor dependency

Tubular uses a patched NewPipe Extractor that adds the SponsorBlock and ReturnYouTubeDislike
API support. It is built from [Robinnaiitor/TubularExtractor](https://github.com/Robinnaiitor/TubularExtractor)
(on top of NewPipe Extractor v0.27.1) and is pulled in through JitPack. The version is pinned in
`gradle/libs.versions.toml`:

```toml
teamnewpipe-newpipe-extractor = "<commit>"
```

To use a local checkout of the extractor instead, add an `includeBuild` for it in
`settings.gradle.kts` and substitute `com.github.Robinnaiitor:TubularExtractor` with its
`:extractor` project.

## Contributing

Bug reports and pull requests are welcome on this fork. NewPipe-specific issues should go to the
[NewPipe project](https://github.com/TeamNewPipe/NewPipe), unless they only affect Tubular's
additions.

## License

Tubular is licensed under the GNU General Public License v3.0 or later, the same as NewPipe. See
[LICENSE](../LICENSE).

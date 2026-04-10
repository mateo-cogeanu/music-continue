# Music Continue

Don't cut the song short.

Music Continue is a small client-side Fabric mod for Minecraft `26.1.2` that keeps in-game music playing when you leave a world and return to the menu.

If a track is already playing while you are in-game, it can keep going on the title screen instead of getting cut off immediately. If no track is playing, the menu behaves normally and vanilla menu music can start as usual. When you join or create a world from the menu, menu music fades out smoothly instead of hard-cutting.

## Features

- Keeps currently playing in-game music going when you exit to the menu
- Preserves normal menu music behavior when nothing is already playing
- Fades menu music out when joining or creating a world
- Purely client-side, with no server installation required

## Requirements

- Minecraft `26.1.2`
- Fabric Loader `0.18.6` or newer
- Fabric API
- Java `25`

## Installation

1. Install Fabric Loader for Minecraft `26.1.2`
2. Install Fabric API
3. Place `music-continue-1.0.0.jar` in your `mods` folder
4. Launch the game

## For Players

This mod is client-side only. You can use it on vanilla servers, Fabric servers, and singleplayer without requiring the server to install it.

## Building

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 25) ./gradlew build
```

The built jar will be available in `build/libs`.

## License

This project is licensed under `CC0-1.0`.

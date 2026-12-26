# ShareWorld

A client-side Fabric mod for Minecraft Java Edition 1.21.11 that creates world-sharing sessions with invitation codes.

**Version 1 has no real multiplayer.** Codes are stored on your own computer, and joining shows a simulated connection attempt that always fails. Nothing is sent over the network.

## Requirements

- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.4 or newer
- Fabric API for 1.21.11
- Java 21 to play, JDK 25 to build (the version used by the Fabric template)

## Build

```sh
./gradlew build        # Windows: gradlew.bat build
```

The mod is written to `build/libs/shareworld-1.0.0.jar`.

You can also push this repository to GitHub: the included workflow builds it, and the JAR appears under **Actions → build → Artifacts**.

## Install

1. Install Fabric Loader for Minecraft 1.21.11.
2. Put Fabric API and `shareworld-1.0.0.jar` in your `mods` folder.

## Use

- **Create:** Title screen → ShareWorld → Create World → pick a world and player limit → Start Session. The world opens and your code appears on screen and in chat (click to copy).
- **View your code:** pause menu → ShareWorld Code.
- **New code:** type `/code`. The previous code stops working.
- **Join:** Title screen → ShareWorld → Join World → enter the code.
- The session ends when you leave the world.

A session only exists while its owner is in the world, so to test Join, keep that game open and start a **second game instance on the same computer and OS user**.

## Limitations

- The player limit is stored and displayed, not enforced.
- `/code` is a client command, so it takes priority over a server's own `/code` command while this mod is installed.
- Sessions are kept in `.shareworld/sessions.properties` in your home folder.

## Tests

The session and code logic has no Minecraft dependency:

```sh
javac -d out src/main/java/shareworld/session/*.java src/test/CoreTest.java
java -cp out CoreTest
```

## Verification status

The core tests pass. The full Gradle build and in-game behavior have **not** been tested yet.

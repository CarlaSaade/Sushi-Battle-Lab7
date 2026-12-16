# Sushi Battle — Software Engineering Lab 7

A two-player networked Tic-Tac-Toe game presented as a sushi-themed desktop application. Built from the instructor's three-module OCSF starter using JavaFX and GreenRobot EventBus.

**Repository:** https://github.com/CarlaSaade/Sushi-Battle-Lab7
**Authors:** Carla Saade (ID: 212527121); Ameer Khoury (ID: 214611121)

**Late submission note:** Submitted after the deadline with prior approval from Dor (course teaching assistant).

## What the game does

- One server hosts a room with exactly two players. A single connected player waits for an opponent; a third player is rejected.
- Each new round randomly assigns X/O roles and independently chooses the starting mark.
- The server checks turns, occupied squares, and game termination; it broadcasts a personalized state snapshot to both clients.
- The client displays X as crossed chopsticks and O as a sushi roll, using PNG assets rather than platform-dependent emoji.
- Winning squares are visually highlighted. A completed round can be restarted only after both players request a rematch.
- If a player disconnects, the remaining player is notified and waits for a new opponent.

## Prerequisites

- Windows 10/11, with Java 21 or newer; tested with Java 25 on the development PC.
- Maven for rebuilding from source. **Maven is not required when running the ready-made JARs.**
- For a two-computer match, both computers must be on a reachable local network. If necessary, permit inbound TCP port 3000 on the server computer for the client computer only.

## Run with packaged JAR files (recommended for demonstration)

The included artifacts are in [`release/`](release/):

- `release/SushiBattle-Server.jar`
- `release/SushiBattle-Client.jar`

On the host computer, open CMD at the repository root and run:

```cmd
java -jar "release\SushiBattle-Server.jar"
```

Keep the server terminal open; it listens on TCP port `3000`.

On the same computer, open a new CMD and run:

```cmd
java -jar "release\SushiBattle-Client.jar"
```

Launch a **second client instance** the same way (or run that client JAR on a second computer). At each client's connection form, enter a nickname and port `3000`. Use `127.0.0.1` on the server computer; on a separate client computer use the host computer's Wi-Fi IPv4 address from `ipconfig` (the address may change between networks). Do not use `127.0.0.1` on a remote computer.

JavaFX may print compatibility or native-access warnings when using newer Java versions. The JAR execution was tested despite these warnings.

## Build and run from source

From the repository root, run Maven's install goal:

```cmd
mvn install
```

If Maven is not on PATH, supply the full location of `mvn.cmd`, e.g.:

```cmd
"%USERPROFILE%\tools\apache-maven-3.10.1\bin\mvn.cmd" install
```

A clean rebuild is also possible with `mvn clean install` when the project's `target/` folders are not locked. On OneDrive-synced Windows directories, `clean` may fail due to file locks; `mvn install` was used successfully.

To start the server and clients via Maven:

```cmd
mvn -f server\pom.xml exec:java
```

```cmd
mvn -f client\pom.xml javafx:run
```

Run the client command in two distinct CMD windows for two local clients. The `SERVER.cmd` and `CLIENT.cmd` convenience scripts are also provided for the original development environment.

## Architecture

| Module | Responsibility |
|---|---|
| `entities` | Serializable protocol classes: `ArenaCommand`, `ArenaSnapshot`, `ArenaNotice` |
| `server` | `ArenaServer` handles the two-seat OCSF room, player assignment, requests, rematch and disconnect; `MatchEngine` validates moves and detects wins/draws |
| `client` | `ArenaClient` receives OCSF messages and posts to GreenRobot EventBus; `ArenaController` updates JavaFX UI on the JavaFX Application Thread; `ArenaApp` launches the interface |

The server is authoritative: clients submit actions, but cannot directly change the shared board.

## Verification

Verified during local testing:

- Two local clients connect and receive different symbols.
- Turn-by-turn moves synchronize on both client windows.
- A win is detected on both clients; the winning line is highlighted.
- A full-board draw is detected on both clients.
- Both players can approve a new round and receive a fresh board.
- Disconnection and reconnection return the remaining client to waiting and start a new match.
- A match was played using **two separate physical laptops on the same home network**.
- Both the client shaded JAR and the server assembled JAR launched independently of Maven.

Server-side `MatchEngineTest` also covers a row win, draw, wrong-turn rejection, occupied-cell rejection and board reset. The third-client rejection path is implemented in `ArenaServer`; it was not independently demonstrated in the two-laptop photos.

## Evidence

These are the **original, unedited phone photographs** of the two physical computers playing together:

- [Round 1 — draw](evidence/Round1_Draw_Original.jpg)
- [Round 2 — sushi roll wins](evidence/Round2_Win_Original.jpg)

## Submission

See [`report.md`](report.md). The final PDF must include the implementation, run instructions, repository link and a physical two-computer photo, and use the student IDs as its filename according to the lab instructions.

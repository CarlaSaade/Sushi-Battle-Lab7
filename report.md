# Software Engineering — Lab 7
## Sushi Battle: Two-Player Tic-Tac-Toe with OCSF and EventBus

**Students:** Carla Saade — **212527121**; Ameer Khoury — **214611121**

**Late submission note:** This assignment is being submitted after the deadline with prior approval from Dor (course teaching assistant).
**Repository:** https://github.com/CarlaSaade/Sushi-Battle-Lab7
**Environment:** Windows 10/11, Java 25, Maven, JavaFX, GreenRobot EventBus, OCSF

## 1. Project overview

Sushi Battle is a networked two-player Tic-Tac-Toe application built by extending the instructor's OCSF multi-module starter. The game uses a compact Japanese food theme: a sushi roll represents `O`, and crossed chopsticks represent `X`. Each player connects through a JavaFX desktop client to a common server.

## 2. System structure and implementation

- **`entities`** defines serializable messages shared by the client and server. `ArenaCommand` represents join/move/rematch requests, `ArenaSnapshot` is the player's current board and match state, and `ArenaNotice` represents informational or rejected requests.
- **`server`** contains `ArenaServer`, based on the OCSF server implementation, and `MatchEngine`, a board-rules class independent from the GUI/network. The server accepts up to two players, randomly assigns X/O and separately chooses the starting player, checks legal turns and board cells, detects wins or draws, sends state updates, coordinates rematches and handles disconnections.
- **`client`** contains the OCSF adapter `ArenaClient`, which publishes server messages through GreenRobot EventBus. `ArenaController` subscribes to updates and schedules interface changes using JavaFX `Platform.runLater`. `ArenaApp` launches the JavaFX UI. The board uses two packaged PNG graphics for sushi and chopsticks.

**Authority model:** Clients submit requests. The server owns and validates the board and sends synchronized, player-specific snapshots back to both clients.

## 3. How to run

### Ready-made JAR files

1. Download the repository with its `release/` directory.
2. On the server computer, run `java -jar "release\SushiBattle-Server.jar"`. The server listens on port `3000`.
3. Run `java -jar "release\SushiBattle-Client.jar"` on each client computer. On one computer, launch two separate client instances.
4. Enter a different nickname for each player. For a local client, use `127.0.0.1` and port `3000`. For a different computer on the same local network, use the server computer's actual Wi-Fi IPv4 address and port `3000`.
5. Keep the server running. Ensure the firewall permits the intended local client to reach TCP port `3000`.

### Build from source

From the project root, run `mvn install` (or the full path to `mvn.cmd`). To launch through Maven, use `mvn -f server\pom.xml exec:java` and `mvn -f client\pom.xml javafx:run`. The project retains the required `entities`, `server`, and `client` modules.

## 4. Demonstration and results

The program was tested with two separate physical Windows laptops on the same home Wi-Fi network. The server ran on Carla's computer, with separate client windows on Carla's and Maria's computers. Both screens displayed the same state. One test ended in a draw; another ended with a sushi-roll (`O`) diagonal win highlighted on both screens.

Other local tests verified waiting for the second player, alternating turns, rematch after both players agree, and reconnection after a player leaves. The Java source also includes `MatchEngineTest` coverage for win, draw and illegal moves.

### Round 1 — Draw on both physical computers

![Original phone photo: synchronized draw on two laptops](evidence/Round1_Draw_Original.jpg)

### Round 2 — Sushi Roll wins on both physical computers

![Original phone photo: synchronized sushi-roll diagonal win on two laptops](evidence/Round2_Win_Original.jpg)

**Photo integrity:** Both photographs above are the original, unmodified captures of the physical two-computer demonstration.

## 5. Repository and submitted files

Repository: https://github.com/CarlaSaade/Sushi-Battle-Lab7
Packaged executables: `release/SushiBattle-Client.jar` and `release/SushiBattle-Server.jar`
Source directories: `client/`, `server/`, and `entities/`.

**PDF submission:** `212527121_214611121.pdf`. The PDF includes the implementation summary, launch instructions, repository URL, the two original two-computer photographs, and the late-submission approval note.

**Repository access:** Ensure that course staff can access the repository if it remains private.

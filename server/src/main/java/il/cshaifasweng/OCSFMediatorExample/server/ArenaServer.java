package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import il.cshaifasweng.OCSFMediatorExample.entities.ArenaCommand;
import il.cshaifasweng.OCSFMediatorExample.entities.ArenaNotice;
import il.cshaifasweng.OCSFMediatorExample.entities.ArenaSnapshot;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;

/** Authoritative two-seat game room. All room transitions are synchronized. */
public final class ArenaServer extends AbstractServer {
    private static final class Seat {
        final String name;
        char mark = '-';
        boolean rematch = false;
        Seat(String name) { this.name = name; }
    }

    private final Map<ConnectionToClient, Seat> seats = new LinkedHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private final MatchEngine match = new MatchEngine();
    private int round = 0;

    public ArenaServer(int port) { super(port); }

    @Override
    protected synchronized void handleMessageFromClient(Object message, ConnectionToClient connection) {
        if (!(message instanceof ArenaCommand)) {
            inform(connection, "Unknown request.", false);
            return;
        }
        ArenaCommand command = (ArenaCommand) message;
        switch (command.getAction()) {
            case JOIN: join(connection, command.getPlayerName()); break;
            case PLAY: makeMove(connection, command.getSquare()); break;
            case REMATCH: requestRematch(connection); break;
            default: inform(connection, "Unknown action.", false);
        }
    }

    private void join(ConnectionToClient connection, String rawName) {
        if (seats.containsKey(connection)) {
            inform(connection, "You are already in this room.", false);
            return;
        }
        if (seats.size() == 2) {
            inform(connection, "This room already has two players. Try again later.", true);
            return;
        }
        String name = rawName == null ? "" : rawName.trim();
        if (name.isEmpty() || name.length() > 24) {
            inform(connection, "Please enter a name of 1–24 characters.", true);
            return;
        }
        seats.put(connection, new Seat(name));
        System.out.println("Player joined: " + name + " (" + seats.size() + "/2)");
        if (seats.size() == 2) beginRound();
        else publishState();
    }

    private void beginRound() {
        List<Seat> players = new ArrayList<>(seats.values());
        char firstMark = random.nextBoolean() ? 'X' : 'O';
        players.get(0).mark = random.nextBoolean() ? 'X' : 'O';
        players.get(1).mark = players.get(0).mark == 'X' ? 'O' : 'X';
        for (Seat seat : players) seat.rematch = false;
        match.reset(firstMark);
        round++;
        System.out.println("Round " + round + " started (first mark: " + firstMark + ")");
        publishState();
    }

    private void makeMove(ConnectionToClient connection, int square) {
        Seat seat = seats.get(connection);
        if (seat == null) { inform(connection, "Join the room before playing.", false); return; }
        if (seats.size() < 2) { inform(connection, "Waiting for the second player.", false); return; }
        try {
            match.play(square, seat.mark);
            publishState();
        } catch (IllegalArgumentException ex) {
            inform(connection, ex.getMessage(), false);
        }
    }

    private void requestRematch(ConnectionToClient connection) {
        Seat seat = seats.get(connection);
        if (seat == null) { inform(connection, "Join the room first.", false); return; }
        if (seats.size() != 2 || !match.isFinished()) {
            inform(connection, "Finish this round before starting another.", false);
            return;
        }
        seat.rematch = true;
        boolean bothReady = true;
        for (Seat player : seats.values()) bothReady &= player.rematch;
        if (bothReady) beginRound();
        else publishState();
    }

    private void publishState() {
        for (Map.Entry<ConnectionToClient, Seat> entry : seats.entrySet()) {
            Seat self = entry.getValue();
            String opponent = "Waiting for opponent";
            for (Seat other : seats.values()) if (other != self) opponent = other.name;
            boolean active = seats.size() == 2 && !match.isFinished();
            boolean finished = seats.size() == 2 && match.isFinished();
            String headline;
            if (seats.size() < 2) headline = "Waiting for a second player to connect...";
            else if (finished) {
                switch (match.getOutcome()) {
                    case DRAW: headline = "It's a draw!"; break;
                    case X_WON: headline = self.mark == 'X' ? "You won this round!" : "Your opponent won this round."; break;
                    case O_WON: headline = self.mark == 'O' ? "You won this round!" : "Your opponent won this round."; break;
                    default: headline = "Round finished.";
                }
                if (self.rematch) headline += " Waiting for opponent to accept the rematch.";
            } else headline = match.getTurn() == self.mark ? "Your turn! Choose a square." : "Opponent's turn. Watch the board.";

            ArenaSnapshot view = new ArenaSnapshot(match.getBoard(), self.mark, match.getTurn(),
                opponent, headline, round, active, finished, self.rematch);
            send(entry.getKey(), view);
        }
    }

    private void inform(ConnectionToClient who, String text, boolean rejected) {
        send(who, new ArenaNotice(text, rejected));
    }

    private void send(ConnectionToClient who, Object payload) {
        try { who.sendToClient(payload); }
        catch (IOException ex) { System.err.println("Could not contact a player: " + ex.getMessage()); }
    }

    @Override
    protected synchronized void clientDisconnected(ConnectionToClient connection) {
        Seat left = seats.remove(connection);
        if (left == null) return;
        System.out.println("Player disconnected: " + left.name);
        if (!seats.isEmpty()) {
            round = 0;
            match.reset('X');
            for (Seat remaining : seats.values()) {
                remaining.mark = '-';
                remaining.rematch = false;
            }
            publishState();
        } else round = 0;
    }

    @Override
    protected void serverStarted() { System.out.println("Tic-Tac-Toe Arena listening on port " + getPort()); }
}

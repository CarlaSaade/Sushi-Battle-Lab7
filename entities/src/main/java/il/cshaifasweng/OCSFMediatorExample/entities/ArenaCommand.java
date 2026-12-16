package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/** Commands travel from a player to the server, never directly to another player. */
public final class ArenaCommand implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum Action { JOIN, PLAY, REMATCH }

    private final Action action;
    private final String playerName;
    private final int square;

    private ArenaCommand(Action action, String playerName, int square) {
        this.action = action;
        this.playerName = playerName;
        this.square = square;
    }

    public static ArenaCommand join(String name) { return new ArenaCommand(Action.JOIN, name, -1); }
    public static ArenaCommand play(int square) { return new ArenaCommand(Action.PLAY, null, square); }
    public static ArenaCommand rematch() { return new ArenaCommand(Action.REMATCH, null, -1); }
    public Action getAction() { return action; }
    public String getPlayerName() { return playerName; }
    public int getSquare() { return square; }
}

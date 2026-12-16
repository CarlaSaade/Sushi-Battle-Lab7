package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/** Immutable, player-specific view of the authoritative server state. */
public final class ArenaSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String squares;
    private final char myMark;
    private final char nextMark;
    private final String rivalName;
    private final String headline;
    private final int round;
    private final boolean active;
    private final boolean finished;
    private final boolean requestedRematch;

    public ArenaSnapshot(String squares, char myMark, char nextMark, String rivalName,
                         String headline, int round, boolean active,
                         boolean finished, boolean requestedRematch) {
        this.squares = squares;
        this.myMark = myMark;
        this.nextMark = nextMark;
        this.rivalName = rivalName;
        this.headline = headline;
        this.round = round;
        this.active = active;
        this.finished = finished;
        this.requestedRematch = requestedRematch;
    }

    public String getSquares() { return squares; }
    public char getMyMark() { return myMark; }
    public char getNextMark() { return nextMark; }
    public String getRivalName() { return rivalName; }
    public String getHeadline() { return headline; }
    public int getRound() { return round; }
    public boolean isActive() { return active; }
    public boolean isFinished() { return finished; }
    public boolean hasRequestedRematch() { return requestedRematch; }
    public boolean isMyTurn() { return active && nextMark == myMark; }
}

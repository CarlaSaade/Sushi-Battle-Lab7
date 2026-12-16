package il.cshaifasweng.OCSFMediatorExample.server;

import java.util.Arrays;

/** Pure tic-tac-toe rules; it does not depend on sockets or JavaFX. */
public final class MatchEngine {
    public enum Outcome { PLAYING, X_WON, O_WON, DRAW }
    private static final int[][] WIN_LINES = {
        {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
        {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
        {0, 4, 8}, {2, 4, 6}
    };
    private final char[] cells = new char[9];
    private char turn = 'X';
    private Outcome outcome = Outcome.PLAYING;

    public MatchEngine() { reset('X'); }

    public void reset(char openingMark) {
        if (openingMark != 'X' && openingMark != 'O')
            throw new IllegalArgumentException("Opening mark must be X or O");
        Arrays.fill(cells, '.');
        turn = openingMark;
        outcome = Outcome.PLAYING;
    }

    public void play(int index, char mark) {
        if (outcome != Outcome.PLAYING) throw new IllegalArgumentException("The round has ended.");
        if (mark != turn) throw new IllegalArgumentException("It is not your turn.");
        if (index < 0 || index >= cells.length) throw new IllegalArgumentException("Invalid square.");
        if (cells[index] != '.') throw new IllegalArgumentException("That square is already taken.");
        cells[index] = mark;
        if (hasWinningLine(mark)) outcome = mark == 'X' ? Outcome.X_WON : Outcome.O_WON;
        else if (new String(cells).indexOf('.') < 0) outcome = Outcome.DRAW;
        else turn = mark == 'X' ? 'O' : 'X';
    }

    private boolean hasWinningLine(char mark) {
        for (int[] line : WIN_LINES) {
            if (cells[line[0]] == mark && cells[line[1]] == mark && cells[line[2]] == mark) return true;
        }
        return false;
    }

    public String getBoard() { return new String(cells); }
    public char getTurn() { return turn; }
    public Outcome getOutcome() { return outcome; }
    public boolean isFinished() { return outcome != Outcome.PLAYING; }
}

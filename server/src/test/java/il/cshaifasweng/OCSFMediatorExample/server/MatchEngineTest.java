package il.cshaifasweng.OCSFMediatorExample.server;

import org.junit.Test;
import static org.junit.Assert.*;

public class MatchEngineTest {
    @Test public void detectsRowWin() {
        MatchEngine m = new MatchEngine();
        m.play(0,'X'); m.play(3,'O'); m.play(1,'X'); m.play(4,'O'); m.play(2,'X');
        assertEquals(MatchEngine.Outcome.X_WON, m.getOutcome());
        assertTrue(m.isFinished());
    }
    @Test public void detectsDraw() {
        MatchEngine m = new MatchEngine();
        int[] order = {0,1,2,4,3,5,7,6,8};
        for (int i=0;i<order.length;i++) m.play(order[i], i%2==0?'X':'O');
        assertEquals(MatchEngine.Outcome.DRAW, m.getOutcome());
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsOccupiedSquare() {
        MatchEngine m = new MatchEngine(); m.play(4,'X'); m.play(4,'O');
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsWrongTurn() {
        MatchEngine m = new MatchEngine(); m.play(0,'O');
    }
    @Test public void resetClearsBoardAndSelectsStarter() {
        MatchEngine m = new MatchEngine();m.play(0,'X');m.reset('O');
        assertEquals(".........",m.getBoard());assertEquals('O',m.getTurn());
    }
}

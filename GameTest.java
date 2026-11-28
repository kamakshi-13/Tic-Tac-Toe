package com.tictactoe;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class GameTest {
    @Test void xWinsOnTopRow() {
        Game g = new Game();
        g.makeMove(0); g.makeMove(3); g.makeMove(1); g.makeMove(4);
        String json = g.makeMove(2);
        assertTrue(json.contains("\"winner\":\"X\""));
        assertTrue(json.contains("\"line\":[0,1,2]"));
    }

    @Test void drawIsDetected() {
        Game g = new Game();
        int[] moves = {0, 1, 2, 4, 3, 5, 7, 6, 8};
        String json = "";
        for (int m : moves) json = g.makeMove(m);
        assertTrue(json.contains("\"draw\":true"));
        assertTrue(json.contains("\"winner\":null"));
    }

    @Test void rejectsOccupiedOutOfRangeAndMovesAfterGameOver() {
        Game g = new Game();
        g.makeMove(0);
        assertTrue(g.makeMove(0).contains("occupied"));
        assertTrue(g.makeMove(-1).contains("error"));
        assertTrue(g.makeMove(9).contains("error"));
        g.makeMove(3); g.makeMove(1); g.makeMove(4); g.makeMove(2);
        assertTrue(g.makeMove(8).contains("already over"));
    }

    @Test void resetClearsBoard() {
        Game g = new Game();
        g.makeMove(0);
        g.reset();
        assertTrue(g.toJson().contains("\"board\":[null,null,null,null,null,null,null,null,null]"));
    }

    @Test void computerTakesCenterAfterCornerOpening() {
        Game g = new Game();
        g.reset(true);
        assertTrue(g.makeMove(0).contains("\"board\":[\"X\",null,null,null,\"O\""));
    }

    @Test void computerNeverLoses() {
        // Try every possible human first move; human plays the first free cell afterwards.
        for (int first = 0; first < 9; first++) {
            Game g = new Game();
            g.reset(true);
            String json = g.makeMove(first);
            for (int i = 0; i < 9 && !json.contains("\"winner\":\"") && !json.contains("\"draw\":true"); i++) {
                String next = g.makeMove(i);
                if (!next.startsWith("{\"error\"")) json = next;
            }
            assertFalse(json.contains("\"winner\":\"X\""), "Human won after first move " + first);
        }
    }
}

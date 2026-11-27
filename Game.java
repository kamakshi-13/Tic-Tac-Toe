package com.tictactoe;

public class Game {
    private static final int[][] LINES = {
        {0,1,2}, {3,4,5}, {6,7,8}, {0,3,6}, {1,4,7}, {2,5,8}, {0,4,8}, {2,4,6}
    };
    private final String[] board = new String[9];
    private String currentPlayer = "X";
    private String winner = null;
    private boolean draw = false;
    private boolean vsComputer = false;
    private int[] winLine = null;

    /** Human is X. In vs-computer mode the computer is O and plays right after each human move. */
    public synchronized String makeMove(int index) {
        if (index < 0 || index >= 9) return error("Cell must be between 0 and 8");
        if (winner != null || draw) return error("The game is already over");
        if (board[index] != null) return error("That cell is already occupied");

        place(index);
        if (vsComputer && winner == null && !draw) place(bestMove());
        return toJson();
    }

    public synchronized void reset() { reset(vsComputer); }

    public synchronized void reset(boolean vsComputer) {
        java.util.Arrays.fill(board, null);
        currentPlayer = "X";
        winner = null;
        draw = false;
        winLine = null;
        this.vsComputer = vsComputer;
    }

    private void place(int index) {
        board[index] = currentPlayer;
        int[] line = lineOf(board, currentPlayer);
        if (line != null) { winner = currentPlayer; winLine = line; }
        else if (isFull(board)) draw = true;
        else currentPlayer = currentPlayer.equals("X") ? "O" : "X";
    }

    // ---- Computer player: minimax (O maximises, X minimises) ----
    private int bestMove() {
        int bestScore = Integer.MIN_VALUE, bestIndex = -1;
        for (int i = 0; i < 9; i++) {
            if (board[i] != null) continue;
            board[i] = "O";
            int score = minimax("X", 1);
            board[i] = null;
            if (score > bestScore) { bestScore = score; bestIndex = i; }
        }
        return bestIndex;
    }

    private int minimax(String turn, int depth) {
        if (lineOf(board, "O") != null) return 10 - depth;
        if (lineOf(board, "X") != null) return depth - 10;
        if (isFull(board)) return 0;
        boolean max = turn.equals("O");
        int best = max ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (int i = 0; i < 9; i++) {
            if (board[i] != null) continue;
            board[i] = turn;
            int score = minimax(max ? "X" : "O", depth + 1);
            board[i] = null;
            best = max ? Math.max(best, score) : Math.min(best, score);
        }
        return best;
    }

    private static int[] lineOf(String[] b, String p) {
        for (int[] l : LINES)
            if (p.equals(b[l[0]]) && p.equals(b[l[1]]) && p.equals(b[l[2]])) return l;
        return null;
    }

    private static boolean isFull(String[] b) {
        for (String c : b) if (c == null) return false;
        return true;
    }

    public synchronized String toJson() {
        StringBuilder j = new StringBuilder("{\"board\":[");
        for (int i = 0; i < 9; i++) {
            if (i > 0) j.append(",");
            j.append(board[i] == null ? "null" : "\"" + board[i] + "\"");
        }
        j.append("],\"currentPlayer\":\"").append(currentPlayer).append("\"");
        j.append(",\"winner\":").append(winner == null ? "null" : "\"" + winner + "\"");
        j.append(",\"draw\":").append(draw);
        j.append(",\"vsComputer\":").append(vsComputer);
        j.append(",\"line\":").append(winLine == null ? "null"
                : "[" + winLine[0] + "," + winLine[1] + "," + winLine[2] + "]");
        return j.append("}").toString();
    }

    private String error(String message) {
        return "{\"error\":\"" + message.replace("\"", "\\\"") + "\"}";
    }
}

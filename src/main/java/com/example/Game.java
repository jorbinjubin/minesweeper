package com.example;

// import com.example.Cell;

import java.util.*;

public class Game {
    Cell[][] board;
    int rows, cols;
    boolean won;
    boolean end;
    int flags;

    /**
     * Creates a new Game object and populates with non-mine cells
     * @param numRows Number of rows
     * @param numCols Number of columns
     */
    public Game(int numRows, int numCols) {
        board = new Cell[numRows][numCols];
        rows = numRows;
        cols = numCols;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                board[i][j] = new Cell(false);
            }
        }
    }

    /**
     * Initializes the board based on the first move made by
     * placing the required number of mines, then BFSing the starting area and
     * revealing the edges of the starting area
     * @param r The row number of the initial move
     * @param c The col number of the initial move
     */
    public void init(int r, int c) {
        Random rand = new Random();
        int numMines = (int) (rows * cols * 0.3);
//        int numMines = 2;
        flags = numMines;

        // Place Mines
        while (numMines > 0) {
            int mr = rand.nextInt(rows);
            int mc = rand.nextInt(cols);

            // Place the required number of mines in unique squares and not around or in starting
            // square
            if (Math.abs(r - mr) > 2 || Math.abs(c - mc) > 2) {
                board[mr][mc].setMine();
                numMines--;
            }
        }

        // Populate Adjacency
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                board[i][j].setNumAdjacent(getAdj(i, j));
            }
        }
        // BFS Starting Area
        int[][] dirs = {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1},
                {1, 1}, {-1, 1}, {-1, -1}, {1, -1}
        };
        Deque<int[]> dq = new ArrayDeque<>();

        dq.add(new int[]{r, c});

        ArrayList<int[]> edges = new ArrayList<>();

        while (!dq.isEmpty()) {
            int[] front = dq.pollLast();
            int br = front[0], bc = front[1];
            for (int[] i : dirs) {
                int b2r = br + i[0];
                int b2c = bc + i[1];
                // Within bounds, 0 mines, is not uncovered
                if (b2r >= 0 && b2r < rows && b2c >= 0 && b2c < cols && board[b2r][b2c].getCount() == 0 && !board[b2r][b2c].isUncovered() && !board[b2r][b2c].isMine()) {
                    board[b2r][b2c].uncover();
                    dq.add(new int[]{b2r, b2c});
                }
                // Within bounds, is not uncovered
                else if (b2r >= 0 && b2r < rows && b2c >= 0 && b2c < cols && !board[b2r][b2c].isUncovered()) {
                    edges.add(new int[]{b2r, b2c});
                }
            }
        }

        // Uncover the edges of the BFS
        for (int[] i : edges) {
            uncover(i[0], i[1]);
        }

    }

    /**
     * Get the board for gameplay purposes - each cell returns either the number of mines or
     * '.' for uncovered cells
     * @return The board as described above
     */
    public Cell[][] getBoard() {
        return board;
    }

    /**
     * Get the board for testing purposes - each cell returns 'B' if it is a mine,
     * otherwise it returns as described in getBoard()
     * @return The board as described above
     */
    public char[][] getBoard2() {
        char[][] ret = new char[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                Cell c = board[i][j];
                // ret[i][j] = c.getIsUncovered() ? (c.getCount() + "").charAt(0) : '.';
                ret[i][j] = c.isMine() ? 'B' : (c.isUncovered() ? (c.getCount() + "").charAt(0) : '.');
            }
        }

        return ret;
    }

    /**
     * Get the number of adjacent mines without exiting the board (max 8)
     * @param mr Row number of the move
     * @param mc Col number of the move
     * @return Number of adjacent mines
     */
    public int getAdj(int mr, int mc) {
        int[] dirs = {-1, 0, 1};
        int cnt = 0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int nr = mr + dirs[i];
                int nc = mc + dirs[j];
                if (mr + dirs[i] >= 0 && mr + dirs[i] < rows && mc + dirs[j] >= 0 && mc + dirs[j] < cols) {
                    if (board[nr][nc].isMine())
                        cnt++;
                }
            }
        }
        return cnt;
    }


    public boolean uncover(int r, int c) {
        if(!board[r][c].isMine()) {
            board[r][c].uncover();
        } else {
            won = false;
            end = true;
        }


        return board[r][c].isMine();
    }

    public void flag(int r, int c) {
        board[r][c].flag();
        won = true;
        for(int i = 0; i < rows; i++) {
            for(int j = 0; j < cols; j++) {
                if(board[i][j].isMine()) {
                    if(!board[i][j].isFlag) {
                        won = false;
                    }
                }
            }
        }
    }
    public boolean isFlag(int r, int c) {
        return board[r][c].isFlag;
    }
    public int countMines() {
        int ret = 0;
        for(int i = 0; i < rows; i++) {
            for(int j = 0; j < cols; j++) {
                if(board[i][j].isMine()) ret++;
            }
        }
        return ret;
    }
}

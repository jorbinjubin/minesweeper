package com.example;

public class Cell {
    public int numAdjacent;
    public boolean isFlag;
    public boolean isMine;
    public boolean uncovered;

    public Cell(boolean isBomb) {
        this.isMine = isBomb;
        numAdjacent = 0;
        isFlag = false;
        uncovered = false;
    }

    public int getCount() {
        return numAdjacent;
    }

    public void setNumAdjacent(int n) {
        numAdjacent = n;
    }

    public void uncover() {
        uncovered = true;
    }

    public boolean isUncovered() {
        return uncovered;
    }

    public boolean isMine() {
        return isMine;
    }

    public void setMine() {
        isMine = true;
    }

    public void flag() {
        isFlag = !isFlag;
    }


}

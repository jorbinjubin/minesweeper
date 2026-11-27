package com.example;

import java.io.*;

import com.googlecode.lanterna.TerminalPosition;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import org.w3c.dom.Text;

public class Display {
    public static void main(String[] args) throws IOException {
        try (Screen sc = new DefaultTerminalFactory().createScreen()) {
            sc.startScreen();
            int mines = 0;
            sc.clear();
            sc.refresh();
            int cX = 0, cY = 0; // NOTE: Remember to convert between xy and rc
            int rows = 20, cols = 20;
            Game g = new Game(rows, cols);
            boolean isInitialized = false;
            boolean exit = false;
            printBoard(g, sc, cX, cY);
            sc.refresh();
            while (!g.end && !exit) {
                KeyStroke key = sc.readInput();
                if(key != null) {
                    char c = key.getCharacter();
                    switch(c) {
                        case 'h':
                            if(cX > 0) cX--;
                            else cX = 0;
                            break;
                        case 'j':
                            if(cY < g.rows) cY++;
                            else cY = g.rows;
                            break;
                        case 'k':
                            if(cY > 0) cY--;
                            else cY = 0;
                            break;
                        case 'l':
                            if(cX < g.cols) cX++;
                            else cX = g.cols;
                            break;
                        case 'f':
                            // TODO: Flag selected cell
                            if(isInitialized) {
                                g.flag(cY, cX);
                            }

                            break;
                        case ' ':
                            if(!isInitialized) {
                                g.init(cY, cX);
                                mines = g.countMines();
                                isInitialized = true;
                            } else {
                                if(g.uncover(cY, cX)) {
                                    exit = true;
                                }
                            }
                            break;
                        case 'q':
                            sc.close();
                            pause(300);
                            return;
                    }
                }
                // Print char[][] with cursor pos
                printBoard(g, sc, cX, cY);
                sc.refresh();
            }
            TextGraphics tg = sc.newTextGraphics();
            if(exit && g.won) {
                tg.putString(0, rows + 2, "Game Won!");
            } else {
                tg.putString(0, rows + 2, "Game Lost!");
            }
            pause(300);
            sc.close();
            sc.refresh();
        }

    }

    public static void printBoard(Game g, Screen sc, int cX, int cY) {
        Cell[][] board = g.getBoard();
        TextGraphics tg = sc.newTextGraphics();
        for(int i = 0; i < g.rows; i++) {
            for(int j = 0; j < g.cols; j++) {
//                tg.putString(j, i, board[i][j]+"");
//                tg.putString(j, i+1, " ");
                Cell c = board[i][j];
                if(c.isUncovered() && c.isMine()) {
                    tg.putString(j, i, "B");
                } else if(c.isUncovered()) {
                    tg.putString(j, i, c.getCount()+"");
                } else if(c.isFlag) {
                    tg.putString(j, i, "^");
                } else {
                    tg.putString(j, i, ".");
                }

            }
        }
        sc.setCursorPosition(new TerminalPosition(cX, cY));
    }

    public static void pause(int ms) {
        try {
            Thread.sleep(ms);
        } catch(InterruptedException ie) {}
    }
}
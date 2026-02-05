package com.example.sokoban2test;

import java.util.ArrayList;
import java.util.List;

/**
 * Třída reprezentující herní úroveň.
 * Obsahuje herní plochu a pozici hráče.
 */
public class Level {
    private String title;
    private char[][] board;
    private char[][] originalBoard;
    private int playerRow;
    private int playerCol;

    /**
     * Konstruktor pro vytvoření úrovně.
     *
     * @param title Název úrovně
     * @param board Herní plocha jako 2D pole znaků
     */
    public Level(String title, char[][] board) {
        this.title = title;

        // Vytvoříme hlubokou kopii herní plochy
        this.board = deepCopyBoard(board);
        this.originalBoard = deepCopyBoard(board);

        // Najdeme hráče
        findPlayer();
    }

    /**
     * Vytvoří hlubokou kopii herní plochy.
     */
    private char[][] deepCopyBoard(char[][] source) {
        char[][] copy = new char[source.length][];
        for (int i = 0; i < source.length; i++) {
            copy[i] = new char[source[i].length];
            System.arraycopy(source[i], 0, copy[i], 0, source[i].length);
        }
        return copy;
    }

    /**
     * Najde pozici hráče na herní ploše.
     */
    private void findPlayer() {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                if (board[i][j] == 'P' || board[i][j] == 'Q') {
                    playerRow = i;
                    playerCol = j;
                    return;
                }
            }
        }
    }

    /**
     * Resetuje úroveň do původního stavu.
     * ZÁSADNÍ OPRAVA: Kompletně obnoví původní stav.
     */
    public void reset() {
        // Nahradíme celou herní plochu původní verzí
        for (int i = 0; i < originalBoard.length; i++) {
            for (int j = 0; j < originalBoard[i].length; j++) {
                board[i][j] = originalBoard[i][j];
            }
        }

        // Znovu najdeme hráče
        findPlayer();
    }

    // Gettery a settery
    public String getTitle() {
        return title;
    }

    public char[][] getBoard() {
        return board;
    }

    public int getPlayerRow() {
        return playerRow;
    }

    public int getPlayerCol() {
        return playerCol;
    }

    public void setPlayerPosition(int row, int col) {
        this.playerRow = row;
        this.playerCol = col;
    }
    private Direction playerDirection = Direction.DOWN;

    public Direction getPlayerDirection() {
        return playerDirection;
    }

    public void setPlayerDirection(Direction dir) {
        this.playerDirection = dir;
    }

}
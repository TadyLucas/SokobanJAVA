package com.example.sokoban2test;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import java.io.InputStream;


import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Třída pro načítání herních úrovní z XML souborů.
 */
public class LevelLoader {

    /**
     * Načte úroveň z XML souboru.
     *
     * @param filePath Cesta k XML souboru
     * @return Načtená úroveň
     * @throws Exception Pokud dojde k chybě při načítání
     */
    public static Level loadLevel(String filePath) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new File(filePath));
        document.getDocumentElement().normalize();

        // Načtení názvu úrovně
        String title = document.getElementsByTagName("title").item(0).getTextContent();

        // Načtení herní plochy
        NodeList rows = document.getElementsByTagName("row");
        int numRows = rows.getLength();
        List<String> rowStrings = new ArrayList<>();

        for (int i = 0; i < numRows; i++) {
            rowStrings.add(rows.item(i).getTextContent());
        }

        // Vytvoření 2D pole znaků
        int numCols = rowStrings.get(0).length();
        char[][] board = new char[numRows][numCols];

        for (int i = 0; i < numRows; i++) {
            String row = rowStrings.get(i);
            for (int j = 0; j < numCols; j++) {
                board[i][j] = row.charAt(j);
            }
        }

        return new Level(title, board);
    }

    /**
     * Načte všechny úrovně ze složky.
     *
     * @param directoryPath Cesta k složce s XML soubory
     * @return Seznam načtených úrovní
     * @throws Exception Pokud dojde k chybě při načítání
     */
    public static Level loadFromStream(InputStream is, String sourceName) throws Exception {
        System.out.println("\n=== LOADING LEVEL: " + sourceName + " ===");

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(is);
        document.getDocumentElement().normalize();

        String title = document.getElementsByTagName("title").item(0).getTextContent().trim();
        System.out.println("Title: " + title);

        NodeList rows = document.getElementsByTagName("row");
        int numRows = rows.getLength();
        System.out.println("Row count: " + numRows);

        if (numRows == 0) {
            throw new IllegalArgumentException("NO <row> ELEMENTS");
        }

        List<String> rowStrings = new ArrayList<>();
        for (int i = 0; i < numRows; i++) {
            String row = rows.item(i).getTextContent();
            row = row.replace("\uFEFF", ""); // remove BOM
            System.out.println("Row " + i + ": \"" + row + "\"  len=" + row.length());
            rowStrings.add(row);
        }

        int numCols = rowStrings.get(0).length();
        System.out.println("Expected column count: " + numCols);

        char[][] board = new char[numRows][numCols];

        int players = 0, boxes = 0, targets = 0;

        for (int y = 0; y < numRows; y++) {
            String row = rowStrings.get(y);

            if (row.length() != numCols) {
                throw new IllegalArgumentException(
                        "ROW LENGTH MISMATCH at row " + y +
                                " expected=" + numCols +
                                " actual=" + row.length()
                );
            }

            for (int x = 0; x < numCols; x++) {
                char c = row.charAt(x);
                board[y][x] = c;

                if (c == 'P') players++;
                if (c == 'B') boxes++;
            }
        }

        System.out.println("Players=" + players + " Boxes=" + boxes + " Targets=" + targets);

        if (players != 1) {
            throw new IllegalArgumentException("INVALID PLAYER COUNT: " + players);
        }

        System.out.println("=== LEVEL OK ===");

        return new Level(title, board);
    }

}
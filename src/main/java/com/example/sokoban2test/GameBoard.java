package com.example.sokoban2test;

import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.layout.StackPane;

/**
 * Třída reprezentující herní plochu s obrázky a centrováním.
 */
public class GameBoard extends GridPane {
    private Level level;
    private Tile[][] tiles;
    private SokobanGame game;
    private StackPane gameContainer;

    /**
     * Konstruktor herní plochy.
     */
    public GameBoard(Level level, SokobanGame game) {
        this.level = level;
        this.game = game;
        this.tiles = new Tile[level.getBoard().length][level.getBoard()[0].length];

        // Vytvoříme kontejner pro herní plochu
        this.gameContainer = new StackPane();

        // Nastavíme styl pozadí herní plochy (wooden texture)
        this.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #d4a574, #b68d4c); " +
                        "-fx-background-image: url('data:image/svg+xml;utf8," +
                        "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"100\" height=\"100\" viewBox=\"0 0 100 100\">" +
                        "<rect width=\"100\" height=\"100\" fill=\"%23d4a574\"/>" +
                        "<circle cx=\"15\" cy=\"15\" r=\"2\" fill=\"%23c29b6d\" opacity=\"0.3\"/>" +
                        "<circle cx=\"40\" cy=\"25\" r=\"3\" fill=\"%23c29b6d\" opacity=\"0.4\"/>" +
                        "<circle cx=\"70\" cy=\"10\" r=\"2\" fill=\"%23c29b6d\" opacity=\"0.3\"/>" +
                        "<circle cx=\"85\" cy=\"30\" r=\"4\" fill=\"%23c29b6d\" opacity=\"0.5\"/>" +
                        "<circle cx=\"25\" cy=\"70\" r=\"3\" fill=\"%23c29b6d\" opacity=\"0.4\"/>" +
                        "<circle cx=\"60\" cy=\"80\" r=\"2\" fill=\"%23c29b6d\" opacity=\"0.3\"/>" +
                        "<circle cx=\"90\" cy=\"60\" r=\"4\" fill=\"%23c29b6d\" opacity=\"0.5\"/>" +
                        "</svg>'); " +
                        "-fx-background-repeat: repeat;"
        );

        // Nastavíme zarovnání gridu na střed
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(20)); // Odsazení od okrajů

        initKeyHandlers();
        drawBoard();
    }

    /**
     * Vrátí kontejner herní plochy pro umístění do BorderPane.
     */
    public StackPane getGameContainer() {
        return gameContainer;
    }

    /**
     * Inicializuje obsluhu klávesnice.
     */
    private void initKeyHandlers() {
        this.setFocusTraversable(true);

        this.setOnKeyPressed(event -> {
            KeyCode code = event.getCode();

            // 1️⃣ Determine facing direction (for sprite)
            Direction facing = getFacingDirection(code);
            if (facing == null) return;

            // 2️⃣ Always update player direction (even if move fails)
            level.setPlayerDirection(facing);

            // 3️⃣ Convert direction to movement vector
            int[] dir = getMoveVector(facing);

            int newRow = level.getPlayerRow() + dir[0];
            int newCol = level.getPlayerCol() + dir[1];

            // 4️⃣ Perform move if valid
            if (isMoveValid(newRow, newCol, dir)) {
                movePlayer(newRow, newCol, dir);
                checkWinCondition();
            }

            // 5️⃣ Redraw board so sprite updates immediately
            updateBoardDisplay();

            this.requestFocus();
            event.consume();
        });

        this.setOnMouseClicked(e -> {
            this.requestFocus();
            e.consume();
        });

        this.requestFocus();
    }

    /**
     * Vykreslí herní plochu s obrázky a správným škálováním.
     */
    public void updateTileSizeBasedOnWindow(double windowWidth, double windowHeight) {
        char[][] board = level.getBoard();

        // Compute maximum tile size to fit the window
        int tileWidth = (int)(windowWidth / board[0].length);
        int tileHeight = (int)(windowHeight / board.length);

        int newTileSize = Math.max(1, Math.min(tileWidth, tileHeight));

        // Update ImageManager and redraw tiles
        ImageManager.getInstance().setTileSize(newTileSize);

        drawBoard(); // redraw with new tile size
    }

    public void drawBoard() {
        getChildren().clear();
        char[][] board = level.getBoard();

        // Získej aktuální velikost dlaždice
        ImageManager imageManager = ImageManager.getInstance();
        int tileSize = imageManager.getTileSize();

        // Vypočítáme celkovou velikost herní plochy
        int gridWidth = board[0].length * tileSize;
        int gridHeight = board.length * tileSize;

        // Nastavíme preferovanou velikost gridu
        this.setMinSize(gridWidth, gridHeight);
        this.setPrefSize(gridWidth, gridHeight);
        this.setMaxSize(gridWidth, gridHeight);

        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {
                Tile tile = new Tile(board[row][col]);
                tiles[row][col] = tile;

                // Přidej dlaždici na správnou pozici
                add(tile, col, row);

                // Nastav velikost dlaždice
                tile.setMinSize(tileSize, tileSize);
                tile.setPrefSize(tileSize, tileSize);
                tile.setMaxSize(tileSize, tileSize);
            }
        }
        // 🔹 Initialize player direction if null
        if (level.getPlayerDirection() == null) {
            level.setPlayerDirection(Direction.DOWN); // default facing
        }

        updateBoardDisplay();
        // Aktualizuj kontejner
        updateGameContainer();

        this.requestFocus();
    }

    /**
     * Aktualizuje kontejner herní plochy.
     */
    private void updateGameContainer() {
        gameContainer.getChildren().clear();
        gameContainer.getChildren().add(this);
        gameContainer.setAlignment(Pos.CENTER);
        gameContainer.setStyle("-fx-background-color: transparent;");
    }

    /**
     * Aktualizuje zobrazení herní plochy (efektivnější než překreslení celé plochy).
     */
    private void updateBoardDisplay() {
        char[][] board = level.getBoard();
        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {
                tiles[row][col].updateTile(
                        board[row][col],
                        level.getPlayerDirection()
                );
            }
        }
    }


    /**
     * Explicitně nastaví velikost dlaždice v pixelech a překreslí plochu.
     */
    public void setTileSize(int tileSize) {
        ImageManager.getInstance().setTileSize(tileSize);
        drawBoard();
    }

    private Direction getFacingDirection(KeyCode code) {
        return switch (code) {
            case W, UP -> Direction.UP;
            case S, DOWN -> Direction.DOWN;
            case A, LEFT -> Direction.LEFT;
            case D, RIGHT -> Direction.RIGHT;
            default -> null;
        };
    }
    private int[] getMoveVector(Direction dir) {
        return switch (dir) {
            case UP -> new int[]{-1, 0};
            case DOWN -> new int[]{1, 0};
            case LEFT -> new int[]{0, -1};
            case RIGHT -> new int[]{0, 1};
        };
    }


    private boolean isMoveValid(int newRow, int newCol, int[] dir) {
        char[][] board = level.getBoard();
        if (newRow < 0 || newRow >= board.length ||
                newCol < 0 || newCol >= board[0].length) {
            return false;
        }

        char nextCell = board[newRow][newCol];

        if (nextCell == 'W') return false;

        if (nextCell == 'B' || nextCell == 'X') {
            int boxRow = newRow + dir[0];
            int boxCol = newCol + dir[1];

            if (boxRow < 0 || boxRow >= board.length ||
                    boxCol < 0 || boxCol >= board[0].length) {
                return false;
            }

            char beyondBox = board[boxRow][boxCol];
            return beyondBox != 'W' && beyondBox != 'B' && beyondBox != 'X';
        }

        return true;
    }

    private void movePlayer(int newRow, int newCol, int[] dir) {
        char[][] board = level.getBoard();
        int playerRow = level.getPlayerRow();
        int playerCol = level.getPlayerCol();

        char currentPlayerCell = board[playerRow][playerCol];
        char nextCell = board[newRow][newCol];

        if (nextCell == 'B' || nextCell == 'X') {
            int boxRow = newRow + dir[0];
            int boxCol = newCol + dir[1];
            char beyondBox = board[boxRow][boxCol];

            char newBoxState = (beyondBox == 'T' || beyondBox == 'Q') ? 'X' : 'B';
            board[boxRow][boxCol] = newBoxState;
        }

        char newPlayerState = (nextCell == 'T' || nextCell == 'X') ? 'Q' : 'P';
        board[newRow][newCol] = newPlayerState;

        char oldPlayerState = (currentPlayerCell == 'Q') ? 'T' : '.';
        board[playerRow][playerCol] = oldPlayerState;

        level.setPlayerPosition(newRow, newCol);
    }

    private void checkWinCondition() {
        char[][] board = level.getBoard();
        boolean allBoxesOnTargets = true;

        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {
                if (board[row][col] == 'B') {
                    allBoxesOnTargets = false;
                    break;
                }
            }
            if (!allBoxesOnTargets) break;
        }

        if (allBoxesOnTargets) {
            game.levelComplete();
        }
    }
}

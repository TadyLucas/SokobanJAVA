package com.example.sokoban2test;

import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.layout.StackPane;

/**
 * Třída reprezentující herní plochu Sokobanu.
 * Rozšiřuje GridPane a stará se o:
 * - vykreslení mapy
 * - obsluhu vstupu z klávesnice
 * - validaci pohybu
 * - aktualizaci herního stavu
 * - kontrolu výhry
 */
public class GameBoard extends GridPane {

    // Aktuální herní level (obsahuje mapu a stav hráče)
    private Level level;

    // 2D pole vizuálních dlaždic (UI reprezentace mapy)
    private Tile[][] tiles;

    // Reference na hlavní herní třídu (kvůli hlášení dokončení levelu)
    private SokobanGame game;

    // Kontejner umožňující centrování herní plochy
    private StackPane gameContainer;

    /**
     * Konstruktor herní plochy.
     * Inicializuje herní data, vytvoří kontejner,
     * nastaví vizuální styl a připraví ovládání.
     */
    public GameBoard(Level level, SokobanGame game) {
        this.level = level;
        this.game = game;

        // Inicializace pole dlaždic podle rozměru mapy
        this.tiles = new Tile[level.getBoard().length][level.getBoard()[0].length];

        // Vytvoření kontejneru pro centrování
        this.gameContainer = new StackPane();

        // Nastavení stylu pozadí (dřevěná textura pomocí SVG)
        this.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #d4a574, #b68d4c); " +
                        "-fx-background-image: url('data:image/svg+xml;utf8," +
                        "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"100\" height=\"100\">" +
                        "<rect width=\"100\" height=\"100\" fill=\"%23d4a574\"/>" +
                        "</svg>'); " +
                        "-fx-background-repeat: repeat;"
        );

        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(20));

        initKeyHandlers();
        drawBoard();
    }

    /**
     * Vrátí kontejner obsahující herní plochu.
     * Používá se při vkládání do hlavního layoutu aplikace.
     */
    public StackPane getGameContainer() {
        return gameContainer;
    }

    /**
     * Inicializuje obsluhu klávesnice a myši.
     * Zajišťuje:
     * - změnu směru hráče
     * - validaci pohybu
     * - posun hráče
     * - kontrolu výhry
     * - aktualizaci zobrazení
     */
    private void initKeyHandlers() {

        // Povolení focusu pro zachytávání kláves
        this.setFocusTraversable(true);

        this.setOnKeyPressed(event -> {

            KeyCode code = event.getCode();

            // 1️⃣ Zjištění směru podle klávesy
            Direction facing = getFacingDirection(code);
            if (facing == null) return;

            // 2️⃣ Aktualizace směru hráče (i když se nepohne)
            level.setPlayerDirection(facing);

            // 3️⃣ Převedení směru na pohybový vektor
            int[] dir = getMoveVector(facing);

            int newRow = level.getPlayerRow() + dir[0];
            int newCol = level.getPlayerCol() + dir[1];

            // 4️⃣ Pokud je tah validní, proveď pohyb
            if (isMoveValid(newRow, newCol, dir)) {
                movePlayer(newRow, newCol, dir);
                checkWinCondition();
            }

            // 5️⃣ Aktualizace zobrazení
            updateBoardDisplay();

            this.requestFocus();
            event.consume();
        });

        // Kliknutí myší vrátí focus herní ploše
        this.setOnMouseClicked(e -> {
            this.requestFocus();
            e.consume();
        });

        this.requestFocus();
    }

    /**
     * Přepočítá velikost dlaždic podle velikosti okna.
     * Zajistí, aby se mapa vždy vešla do dostupného prostoru.
     */
    public void updateTileSizeBasedOnWindow(double windowWidth, double windowHeight) {

        char[][] board = level.getBoard();

        int tileWidth = (int)(windowWidth / board[0].length);
        int tileHeight = (int)(windowHeight / board.length);

        int newTileSize = Math.max(1, Math.min(tileWidth, tileHeight));

        ImageManager.getInstance().setTileSize(newTileSize);

        drawBoard();
    }

    /**
     * Vykreslí celou herní plochu.
     * Vytvoří nové Tile objekty a nastaví jejich velikost.
     */
    public void drawBoard() {

        getChildren().clear();

        char[][] board = level.getBoard();
        ImageManager imageManager = ImageManager.getInstance();
        int tileSize = imageManager.getTileSize();

        int gridWidth = board[0].length * tileSize;
        int gridHeight = board.length * tileSize;

        this.setMinSize(gridWidth, gridHeight);
        this.setPrefSize(gridWidth, gridHeight);
        this.setMaxSize(gridWidth, gridHeight);

        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {

                Tile tile = new Tile(board[row][col]);
                tiles[row][col] = tile;

                add(tile, col, row);

                tile.setMinSize(tileSize, tileSize);
                tile.setPrefSize(tileSize, tileSize);
                tile.setMaxSize(tileSize, tileSize);
            }
        }

        if (level.getPlayerDirection() == null) {
            level.setPlayerDirection(Direction.DOWN);
        }

        updateBoardDisplay();
        updateGameContainer();

        this.requestFocus();
    }

    /**
     * Aktualizuje kontejner a vycentruje herní plochu.
     */
    private void updateGameContainer() {
        gameContainer.getChildren().clear();
        gameContainer.getChildren().add(this);
        gameContainer.setAlignment(Pos.CENTER);
        gameContainer.setStyle("-fx-background-color: transparent;");
    }

    /**
     * Aktualizuje obsah jednotlivých dlaždic bez vytváření nových objektů.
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
     * Převede klávesu na směr pohybu.
     */
    private Direction getFacingDirection(KeyCode code) {
        return switch (code) {
            case W, UP -> Direction.UP;
            case S, DOWN -> Direction.DOWN;
            case A, LEFT -> Direction.LEFT;
            case D, RIGHT -> Direction.RIGHT;
            default -> null;
        };
    }

    /**
     * Převede směr na pohybový vektor {deltaRow, deltaCol}.
     */
    private int[] getMoveVector(Direction dir) {
        return switch (dir) {
            case UP -> new int[]{-1, 0};
            case DOWN -> new int[]{1, 0};
            case LEFT -> new int[]{0, -1};
            case RIGHT -> new int[]{0, 1};
        };
    }

    /**
     * Ověří, zda je tah validní:
     * - nesmí jít mimo mapu
     * - nesmí jít do zdi
     * - krabici lze posunout jen pokud je za ní volné pole
     */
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

    /**
     * Provede samotný pohyb hráče a případné posunutí krabice.
     * Aktualizuje herní mapu a pozici hráče.
     */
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

            char newBoxState =
                    (beyondBox == 'T' || beyondBox == 'Q') ? 'X' : 'B';

            board[boxRow][boxCol] = newBoxState;
        }

        char newPlayerState =
                (nextCell == 'T' || nextCell == 'X') ? 'Q' : 'P';

        board[newRow][newCol] = newPlayerState;

        char oldPlayerState =
                (currentPlayerCell == 'Q') ? 'T' : '.';

        board[playerRow][playerCol] = oldPlayerState;

        level.setPlayerPosition(newRow, newCol);
    }

    /**
     * Zkontroluje podmínku výhry.
     * Pokud na mapě nezůstane žádná krabice mimo cíl ('B'),
     * level je dokončen.
     */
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

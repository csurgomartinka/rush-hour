package hu.csurgo.rushhour;

import hu.csurgo.rushhour.io.BoardFileReader;
import hu.csurgo.rushhour.io.BoardFileWriter;
import hu.csurgo.rushhour.io.BoardRenderer;
import hu.csurgo.rushhour.io.InputHandler;
import hu.csurgo.rushhour.model.PlayerType;
import hu.csurgo.rushhour.persistence.DatabaseManager;
import hu.csurgo.rushhour.persistence.PlayerRepository;
import hu.csurgo.rushhour.service.GameService;
import hu.csurgo.rushhour.model.GameState;
import hu.csurgo.rushhour.service.GameSetup;
import java.io.IOException;
import java.sql.SQLException;

public class Game {
    private final GameService gameService;
    private final BoardRenderer boardRenderer;
    private final InputHandler inputHandler;
    private final GameSetup gameSetup;
    private final BoardFileReader boardFileReader;
    private final BoardFileWriter boardFileWriter;
    private final PlayerRepository playerRepository;

    public Game() {
        this.gameService = new GameService();
        this.boardRenderer = new BoardRenderer();
        this.inputHandler = new InputHandler();
        this.gameSetup = new GameSetup();
        this.boardFileReader = new BoardFileReader();
        this.boardFileWriter = new BoardFileWriter();

        DatabaseManager databaseManager = new DatabaseManager();

        try {
            databaseManager.initializeDatabase();
        }
        catch (SQLException e) {
            throw new IllegalStateException("Az adatbázis inicializálása sikertelen ", e);
        }

        this.playerRepository = new PlayerRepository(databaseManager);
    }

    Game(GameService gameService, BoardRenderer boardRenderer, InputHandler inputHandler, GameSetup gameSetup, BoardFileReader boardFileReader, BoardFileWriter boardFileWriter, PlayerRepository playerRepository) {
        this.gameService = gameService;
        this.boardRenderer = boardRenderer;
        this.inputHandler = inputHandler;
        this.gameSetup = gameSetup;
        this.boardFileReader = boardFileReader;
        this.boardFileWriter = boardFileWriter;
        this.playerRepository = playerRepository;
    }

    public void start() {
        System.out.println("RUSH HOUR");
        inputHandler.printInstructions();

        String playerName;
        try {
            playerName = registerPlayer();
        }
        catch (SQLException e) {
            System.out.println("Hiba a játékos adatainak mentésekor: " + e.getMessage());
            return;
        }

        GameState gameState;
        try{
            gameState = boardFileReader.read(java.nio.file.Path.of("board.txt"));
            System.out.println("A pálya sikeresen betöltve");
        }
        catch (IOException | IllegalArgumentException e) {
            System.out.println("A pályafájl nem tölthető be: " + e.getMessage());
            System.out.println("Az alapértelmezett pálya betöltése");
            gameState = gameSetup.createDefaultGame();
        }

        System.out.println("Kezdő tábla:");
        boardRenderer.render(gameState.getBoard());

        while(gameState.getWinner() == null) {
            System.out.println("Jelenlegi játékos: " + gameState.getCurrentPlayer());

            if(gameState.getCurrentPlayer() == PlayerType.HUMAN) {
                System.out.println("Add meg a lépést:");
                try {
                    String input = inputHandler.readInput();

                    if(input.equalsIgnoreCase("SCORES")) {
                        try {
                            System.out.println("HIGH SCORES");
                            var highScores = playerRepository.getHighScores();
                            if(highScores.isEmpty()) {
                                System.out.println("Még nincsenek játékosok a ranglistán");
                            }
                            else {
                                for(int i = 0; i < highScores.size(); i++) {
                                    System.out.println((i + 1) + ". " + highScores.get(i));
                                }
                            }
                        }
                        catch(SQLException e) {
                            System.out.println("Nem sikerült betölteni a ranglistát: " + e.getMessage());
                        }
                        continue;
                    }

                    if(input.equalsIgnoreCase("SAVE")) {
                        try {
                            boardFileWriter.write(gameState, java.nio.file.Path.of("saved-board.txt"));
                            System.out.println("A játékállás sikeresen elmentve");
                        }
                        catch (IOException e) {
                            System.out.println("Nem sikerült elmenteni a játékállást " + e.getMessage());
                        }
                        continue;
                    }

                    var move = inputHandler.parseMove(input);

                    gameState = gameService.playTurn(gameState, move);
                }
                catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("Hibás lépés: " + e.getMessage());
                    continue;
                }
            }
            else {
                System.out.println("Az Ai lép");
                gameState = gameService.playAiTurn(gameState);
            }
            boardRenderer.render(gameState.getBoard());
        }
        System.out.println("A győztes: " + gameState.getWinner());

        if(gameState.getWinner() == PlayerType.HUMAN) {
            try {
                playerRepository.incrementWins(playerName);
                System.out.println("A győzelmedet sikeresen elmentettük");
            }
            catch (SQLException e) {
                System.out.println("Nem sikerült elmenteni a győzelmet: " + e.getMessage());
            }
        }
    }

    private String registerPlayer() throws SQLException {
        System.out.print("Add meg a játékosneved: ");
        String playerName = inputHandler.readInput();

        while(playerName.isBlank()) {
            System.out.print("A név nem lehet üres, add meg újra: ");
            playerName = inputHandler.readInput();
        }

        if(!playerRepository.playerExists(playerName)) {
            playerRepository.addPlayer(playerName);
            System.out.println("Sikeres regisztráció");
        }
        else {
            System.out.println("Üdv újra " + playerName);
        }

        return playerName;
    }
}

package hu.csurgo.rushhour;

import hu.csurgo.rushhour.io.*;
import hu.csurgo.rushhour.model.*;
import hu.csurgo.rushhour.persistence.PlayerRepository;
import hu.csurgo.rushhour.service.*;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameTest {
    @Test
    void shouldCreateGameWithMockDependencies() {
        Game game = new Game(mock(GameService.class), mock(BoardRenderer.class), mock(InputHandler.class), mock(GameSetup.class), mock(BoardFileReader.class), mock(BoardFileWriter.class), mock(PlayerRepository.class));
        assertNotNull(game);
    }

    private Game createGame(GameService gameService, BoardRenderer boardRenderer, InputHandler inputHandler, GameSetup gameSetup, BoardFileReader boardFileReader, BoardFileWriter boardFileWriter, PlayerRepository playerRepository) {
        return new Game(gameService, boardRenderer, inputHandler, gameSetup, boardFileReader, boardFileWriter, playerRepository);
    }

    @Test
    void shouldRegisterNewPlayer() throws Exception {
        GameService gameService = mock(GameService.class);
        BoardRenderer boardRenderer = mock(BoardRenderer.class);
        InputHandler inputHandler = mock(InputHandler.class);
        GameSetup gameSetup = mock(GameSetup.class);
        BoardFileReader boardFileReader = mock(BoardFileReader.class);
        BoardFileWriter boardFileWriter = mock(BoardFileWriter.class);
        PlayerRepository playerRepository = mock(PlayerRepository.class);

        Board board = new Board(new BoardSize(6, 6), List.of());

        Exit humanExit = new Exit("A", new Position(2, 5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(3, 0), Direction.LEFT);

        GameState finishedGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit, PlayerType.AI);

        when(inputHandler.readInput()).thenReturn("Martin");
        when(playerRepository.playerExists("Martin")).thenReturn(false);
        when(boardFileReader.read(any(Path.class))).thenReturn(finishedGame);

        Game game = createGame(gameService, boardRenderer, inputHandler, gameSetup, boardFileReader, boardFileWriter, playerRepository);

        game.start();

        verify(playerRepository).playerExists("Martin");
        verify(playerRepository).addPlayer("Martin");
        verify(playerRepository, never()).incrementWins(anyString());
    }

    @Test
    void shouldWelcomeExistingPlayer() throws Exception {
        GameService gameService = mock(GameService.class);
        BoardRenderer boardRenderer = mock(BoardRenderer.class);
        InputHandler inputHandler = mock(InputHandler.class);
        GameSetup gameSetup = mock(GameSetup.class);
        BoardFileReader boardFileReader = mock(BoardFileReader.class);
        BoardFileWriter boardFileWriter = mock(BoardFileWriter.class);
        PlayerRepository playerRepository = mock(PlayerRepository.class);

        Board board = new Board(new BoardSize(6, 6), List.of());

        Exit humanExit = new Exit("A", new Position(2, 5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(3, 0), Direction.LEFT);

        GameState finishedGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit, PlayerType.AI);

        when(inputHandler.readInput()).thenReturn("Martin");
        when(playerRepository.playerExists("Martin")).thenReturn(true);
        when(boardFileReader.read(any(Path.class))).thenReturn(finishedGame);

        Game game = createGame(gameService, boardRenderer, inputHandler, gameSetup, boardFileReader, boardFileWriter, playerRepository);

        game.start();

        verify(playerRepository).playerExists("Martin");
        verify(playerRepository, never()).addPlayer(anyString());
    }

    @Test
    void shouldHandleDatabaseErrorDuringRegistration() throws Exception {
        GameService gameService = mock(GameService.class);
        BoardRenderer boardRenderer = mock(BoardRenderer.class);
        InputHandler inputHandler = mock(InputHandler.class);
        GameSetup gameSetup = mock(GameSetup.class);
        BoardFileReader boardFileReader = mock(BoardFileReader.class);
        BoardFileWriter boardFileWriter = mock(BoardFileWriter.class);
        PlayerRepository playerRepository = mock(PlayerRepository.class);

        when(inputHandler.readInput()).thenReturn("Martin");
        when(playerRepository.playerExists("Martin")).thenThrow(new SQLException("Adatbázis hiba"));

        Game game = createGame(gameService, boardRenderer, inputHandler, gameSetup, boardFileReader, boardFileWriter, playerRepository);

        assertDoesNotThrow(game::start);

        verify(boardFileReader, never()).read(any(Path.class));
        verify(playerRepository, never()).addPlayer(anyString());
    }

    @Test
    void shouldLoadDefaultBoardWhenFileCannotBeRead() throws Exception {
        GameService gameService = mock(GameService.class);
        BoardRenderer boardRenderer = mock(BoardRenderer.class);
        InputHandler inputHandler = mock(InputHandler.class);
        GameSetup gameSetup = mock(GameSetup.class);
        BoardFileReader boardFileReader = mock(BoardFileReader.class);
        BoardFileWriter boardFileWriter = mock(BoardFileWriter.class);
        PlayerRepository playerRepository = mock(PlayerRepository.class);

        Board board = new Board(new BoardSize(6, 6), List.of());

        Exit humanExit = new Exit("A", new Position(2, 5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(3, 0), Direction.LEFT);

        GameState finishedGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit, PlayerType.AI);

        when(inputHandler.readInput()).thenReturn("Martin");
        when(playerRepository.playerExists("Martin")).thenReturn(true);
        when(boardFileReader.read(any(Path.class))).thenThrow(new IOException("Nem található a fájl"));
        when(gameSetup.createDefaultGame()).thenReturn(finishedGame);

        Game game = createGame(gameService, boardRenderer, inputHandler, gameSetup, boardFileReader, boardFileWriter, playerRepository);

        game.start();

        verify(gameSetup).createDefaultGame();
        verify(boardRenderer).render(board);
    }

    @Test
    void shouldSaveGameWhenSaveCommandIsEntered() throws Exception {
        GameService gameService = mock(GameService.class);
        BoardRenderer boardRenderer = mock(BoardRenderer.class);
        InputHandler inputHandler = mock(InputHandler.class);
        GameSetup gameSetup = mock(GameSetup.class);
        BoardFileReader boardFileReader = mock(BoardFileReader.class);
        BoardFileWriter boardFileWriter = mock(BoardFileWriter.class);
        PlayerRepository playerRepository = mock(PlayerRepository.class);

        Board board = new Board(new BoardSize(6, 6), List.of());

        Exit humanExit = new Exit("A", new Position(2, 5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(3, 0), Direction.LEFT);

        GameState activeGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        GameState finishedGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit, PlayerType.AI);

        when(inputHandler.readInput()).thenReturn("Martin", "SAVE", "A 2 5 RIGHT");
        when(playerRepository.playerExists("Martin")).thenReturn(true);
        when(boardFileReader.read(any(Path.class))).thenReturn(activeGame);
        when(gameService.playTurn(eq(activeGame), any())).thenReturn(finishedGame);

        Game game = createGame(gameService, boardRenderer, inputHandler, gameSetup, boardFileReader, boardFileWriter, playerRepository);

        game.start();

        verify(boardFileWriter).write(activeGame, Path.of("saved-board.txt"));
        verify(gameService).playTurn(eq(activeGame), any());
    }

    @Test
    void shouldHandleSaveError() throws Exception {
        GameService gameService = mock(GameService.class);
        BoardRenderer boardRenderer = mock(BoardRenderer.class);
        InputHandler inputHandler = mock(InputHandler.class);
        GameSetup gameSetup = mock(GameSetup.class);
        BoardFileReader boardFileReader = mock(BoardFileReader.class);
        BoardFileWriter boardFileWriter = mock(BoardFileWriter.class);
        PlayerRepository playerRepository = mock(PlayerRepository.class);

        Board board = new Board(new BoardSize(6, 6), List.of());

        Exit humanExit = new Exit("A", new Position(2, 5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(3, 0), Direction.LEFT);

        GameState activeGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        GameState finishedGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit, PlayerType.AI);

        when(inputHandler.readInput()).thenReturn("Martin", "SAVE", "A 2 5 RIGHT");
        when(playerRepository.playerExists("Martin")).thenReturn(true);
        when(boardFileReader.read(any(Path.class))).thenReturn(activeGame);
        doThrow(new IOException("Mentési hiba")).when(boardFileWriter).write(eq(activeGame), any(Path.class));
        when(gameService.playTurn(eq(activeGame), any())).thenReturn(finishedGame);

        Game game = createGame(gameService, boardRenderer, inputHandler, gameSetup, boardFileReader, boardFileWriter, playerRepository);

        assertDoesNotThrow(game::start);

        verify(boardFileWriter).write(activeGame, Path.of("saved-board.txt"));
        verify(gameService).playTurn(eq(activeGame), any());
    }

    @Test
    void shouldHandleEmptyHighScores() throws Exception {
        GameService gameService = mock(GameService.class);
        BoardRenderer boardRenderer = mock(BoardRenderer.class);
        InputHandler inputHandler = mock(InputHandler.class);
        GameSetup gameSetup = mock(GameSetup.class);
        BoardFileReader boardFileReader = mock(BoardFileReader.class);
        BoardFileWriter boardFileWriter = mock(BoardFileWriter.class);
        PlayerRepository playerRepository = mock(PlayerRepository.class);

        Board board = new Board(new BoardSize(6, 6), List.of());

        Exit humanExit = new Exit("A", new Position(2, 5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(3, 0), Direction.LEFT);

        GameState activeGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        GameState finishedGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit, PlayerType.AI);

        when(inputHandler.readInput()).thenReturn("Martin", "SCORES", "A 2 5 RIGHT");
        when(playerRepository.playerExists("Martin")).thenReturn(true);
        when(playerRepository.getHighScores()).thenReturn(List.of());
        when(boardFileReader.read(any(Path.class))).thenReturn(activeGame);
        when(gameService.playTurn(eq(activeGame), any())).thenReturn(finishedGame);

        Game game = createGame(gameService, boardRenderer, inputHandler, gameSetup, boardFileReader, boardFileWriter, playerRepository);

        game.start();

        verify(playerRepository).getHighScores();
        verify(gameService).playTurn(eq(activeGame), any());
    }

    @Test
    void shouldDisplayHighScores() throws Exception {
        GameService gameService = mock(GameService.class);
        BoardRenderer boardRenderer = mock(BoardRenderer.class);
        InputHandler inputHandler = mock(InputHandler.class);
        GameSetup gameSetup = mock(GameSetup.class);
        BoardFileReader boardFileReader = mock(BoardFileReader.class);
        BoardFileWriter boardFileWriter = mock(BoardFileWriter.class);
        PlayerRepository playerRepository = mock(PlayerRepository.class);

        Board board = new Board(new BoardSize(6, 6), List.of());

        Exit humanExit = new Exit("A", new Position(2, 5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(3, 0), Direction.LEFT);

        GameState activeGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        GameState finishedGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit, PlayerType.AI);

        when(inputHandler.readInput()).thenReturn("Martin", "SCORES", "A 2 5 RIGHT");
        when(playerRepository.playerExists("Martin")).thenReturn(true);
        when(playerRepository.getHighScores()).thenReturn(List.of("Martin - 10 győzelem", "Dávid - 5 győzelem"));
        when(boardFileReader.read(any(Path.class))).thenReturn(activeGame);
        when(gameService.playTurn(eq(activeGame), any())).thenReturn(finishedGame);

        Game game = createGame(gameService, boardRenderer, inputHandler, gameSetup, boardFileReader, boardFileWriter, playerRepository);

        game.start();

        verify(playerRepository).getHighScores();
        verify(gameService).playTurn(eq(activeGame), any());
    }

    @Test
    void shouldHandleHighScoresDatabaseError() throws Exception {
        GameService gameService = mock(GameService.class);
        BoardRenderer boardRenderer = mock(BoardRenderer.class);
        InputHandler inputHandler = mock(InputHandler.class);
        GameSetup gameSetup = mock(GameSetup.class);
        BoardFileReader boardFileReader = mock(BoardFileReader.class);
        BoardFileWriter boardFileWriter = mock(BoardFileWriter.class);
        PlayerRepository playerRepository = mock(PlayerRepository.class);

        Board board = new Board(new BoardSize(6, 6), List.of());

        Exit humanExit = new Exit("A", new Position(2, 5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(3, 0), Direction.LEFT);

        GameState activeGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        GameState finishedGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit, PlayerType.AI);

        when(inputHandler.readInput()).thenReturn("Martin", "SCORES", "A 2 5 RIGHT");
        when(playerRepository.playerExists("Martin")).thenReturn(true);
        when(playerRepository.getHighScores()).thenThrow(new SQLException("Adatbázis hiba"));
        when(boardFileReader.read(any(Path.class))).thenReturn(activeGame);
        when(gameService.playTurn(eq(activeGame), any())).thenReturn(finishedGame);

        Game game = createGame(gameService, boardRenderer, inputHandler, gameSetup, boardFileReader, boardFileWriter, playerRepository);

        assertDoesNotThrow(game::start);

        verify(playerRepository).getHighScores();
        verify(gameService).playTurn(eq(activeGame), any());
    }

    @Test
    void shouldSaveHumanVictory() throws Exception {
        GameService gameService = mock(GameService.class);
        BoardRenderer boardRenderer = mock(BoardRenderer.class);
        InputHandler inputHandler = mock(InputHandler.class);
        GameSetup gameSetup = mock(GameSetup.class);
        BoardFileReader boardFileReader = mock(BoardFileReader.class);
        BoardFileWriter boardFileWriter = mock(BoardFileWriter.class);
        PlayerRepository playerRepository = mock(PlayerRepository.class);

        Board board = new Board(new BoardSize(6, 6), List.of());

        Exit humanExit = new Exit("A", new Position(2, 5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(3, 0), Direction.LEFT);

        GameState activeGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        GameState finishedGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit, PlayerType.HUMAN);

        when(inputHandler.readInput()).thenReturn("Martin", "SCORES", "A 2 5 RIGHT");
        when(playerRepository.playerExists("Martin")).thenReturn(true);
        when(boardFileReader.read(any(Path.class))).thenReturn(activeGame);
        when(gameService.playTurn(eq(activeGame), any())).thenReturn(finishedGame);

        Game game = createGame(gameService, boardRenderer, inputHandler, gameSetup, boardFileReader, boardFileWriter, playerRepository);

        game.start();

        verify(playerRepository).incrementWins("Martin");
    }

    @Test
    void shouldHandleHumanVictoryDatabaseError() throws Exception {
        GameService gameService = mock(GameService.class);
        BoardRenderer boardRenderer = mock(BoardRenderer.class);
        InputHandler inputHandler = mock(InputHandler.class);
        GameSetup gameSetup = mock(GameSetup.class);
        BoardFileReader boardFileReader = mock(BoardFileReader.class);
        BoardFileWriter boardFileWriter = mock(BoardFileWriter.class);
        PlayerRepository playerRepository = mock(PlayerRepository.class);

        Board board = new Board(new BoardSize(6, 6), List.of());

        Exit humanExit = new Exit("A", new Position(2, 5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(3, 0), Direction.LEFT);

        GameState activeGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        GameState finishedGame = new GameState(board, PlayerType.HUMAN, humanExit, aiExit, PlayerType.HUMAN);

        when(inputHandler.readInput()).thenReturn("Martin", "SCORES", "A 2 5 RIGHT");
        when(playerRepository.playerExists("Martin")).thenReturn(true);
        when(boardFileReader.read(any(Path.class))).thenReturn(activeGame);
        when(gameService.playTurn(eq(activeGame), any())).thenReturn(finishedGame);
        doThrow(new SQLException("Adatbázis hiba")).when(playerRepository).incrementWins("Martin");

        Game game = createGame(gameService, boardRenderer, inputHandler, gameSetup, boardFileReader, boardFileWriter, playerRepository);

        assertDoesNotThrow(game::start);

        verify(playerRepository).incrementWins("Martin");
    }
}

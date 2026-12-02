package hu.csurgo.rushhour.model;

public final class GameState {
    private final Board board;
    private final PlayerType currentPlayer;
    private final Exit humanExit;
    private final Exit aiExit;
    private final PlayerType winner;

    public GameState(Board board, PlayerType currentPlayer, Exit humanExit, Exit aiExit, PlayerType winner) {
        if(board == null || currentPlayer == null || humanExit == null || aiExit == null) {
            throw new IllegalArgumentException("A játék állapota nem lehet üres");
        }

        if(currentPlayer == PlayerType.NEUTRAL) {
            throw new IllegalArgumentException("Semleges jármű nem lehet aktív játékos");
        }

        if(winner == PlayerType.NEUTRAL) {
            throw new IllegalArgumentException("Semleges jármű nem lehet győztes");
        }

        this.board = board;
        this.currentPlayer = currentPlayer;
        this.humanExit = humanExit;
        this.aiExit = aiExit;
        this.winner = winner;
    }

    public GameState(Board board, PlayerType currentPlayer, Exit humanExit, Exit aiExit) {
        this(board, currentPlayer, humanExit, aiExit, null);
    }

    public Board getBoard() {
        return board;
    }

    public  PlayerType getCurrentPlayer() {
        return currentPlayer;
    }

    public Exit getHumanExit() {
        return humanExit;
    }

    public Exit getAiExit() {
        return aiExit;
    }

    public PlayerType getWinner() {
        return winner;
    }

    public PlayerType getNextPlayer() {
        return currentPlayer == PlayerType.HUMAN ? PlayerType.AI : PlayerType.HUMAN;
    }
}

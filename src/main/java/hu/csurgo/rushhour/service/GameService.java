package hu.csurgo.rushhour.service;

import hu.csurgo.rushhour.ai.AiService;
import hu.csurgo.rushhour.model.GameState;
import hu.csurgo.rushhour.model.Move;
import hu.csurgo.rushhour.ai.AiService;
import hu.csurgo.rushhour.model.PlayerType;

public class GameService {
    private final MovementService movementService;
    private final AiService aiService;

    public GameService() {
        this.movementService = new MovementService();
        this.aiService = new AiService();
    }

    public GameState playTurn(GameState gameState, Move move) {
        if(gameState == null || move == null) {
            throw new IllegalArgumentException("A játékállapot és a lépés nem lehet null");
        }

        if(gameState.getWinner() != null) {
            throw new IllegalStateException("A játék már véget ért");
        }

        GameState updatetState = movementService.move(gameState, move);

        if(updatetState.getWinner() != null) {
            return updatetState;
        }

        return new GameState(updatetState.getBoard(), gameState.getNextPlayer(), updatetState.getHumanExit(), updatetState.getAiExit());
    }

    public GameState playAiTurn(GameState gameState) {
        if(gameState == null) {
            throw new IllegalArgumentException("A játékállapot nem lehet üres");
        }

        if(gameState.getWinner() != null) {
            throw new IllegalStateException("A játék már véget ért");
        }

        if(gameState.getCurrentPlayer() != PlayerType.AI) {
            throw new IllegalStateException("Most nem az AI következik");
        }

        Move aiMove = aiService.chooseMove(gameState);

        return playTurn(gameState,aiMove);
    }
}

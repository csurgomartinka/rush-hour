package hu.csurgo.rushhour.service;

import hu.csurgo.rushhour.model.GameState;
import hu.csurgo.rushhour.model.PlayerType;

public class WinConditionService {
    public PlayerType checkWinner(GameState gameState) {
        if (gameState == null) {
            throw new IllegalArgumentException("A játék állapota nem lehet üres");
        }
    return gameState.getWinner();
    }
}

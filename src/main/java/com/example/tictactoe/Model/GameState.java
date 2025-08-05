package com.example.tictactoe.Model;

public class GameState {
    public String gameId;
    public String playerId;

    public GameState(String gameId, String playerId) {
        this.gameId = gameId;
        this.playerId = playerId;
    }
}

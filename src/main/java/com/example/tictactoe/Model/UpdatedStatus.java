package com.example.tictactoe.Model;

public class UpdatedStatus {
    public UpdatedStatus(BoardState boardState, String status, String winningId){
        this.boardState = boardState;
        this.status = status;
        this.winningId = winningId;
    }
    public BoardState boardState;
    public String status;
    public String winningId;
}

package com.example.tictactoe.Service;

import ch.qos.logback.core.joran.sanity.Pair;
import com.example.tictactoe.Model.BoardState;
import com.example.tictactoe.Model.GameState;
import com.example.tictactoe.Model.UpdatedStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.util.Tuple;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class GamePlayService {

    private HashMap<String, BoardState> boardStateMap = new HashMap<>();
    private HashMap<String, Tuple<String, String>> newSessions = new HashMap<>();
    private HashMap<String, Tuple<String, String>> activeSessions = new HashMap<>();

    public GameState createGame(String sessionId){
        if (!this.newSessions.isEmpty()){
            Map.Entry<String, Tuple<String, String>> entry = this.newSessions.entrySet().iterator().next();
            var gameID = entry.getKey();
            var sessionOne = entry.getValue()._1();
            var sessionTwo = sessionId;
            activeSessions.put(gameID, new Tuple<>(sessionOne, sessionTwo));
            newSessions.remove(gameID);
            return new GameState(gameID, "O");
        }else{
            var gameId = UUID.randomUUID().toString();
            this.newSessions.put(gameId, new Tuple<>(sessionId, null));
            boardStateMap.put(gameId, new BoardState());
            return new GameState(gameId, "X");
        }
    }

    public boolean SetMove(String sessionId, int x, int y, int player){
        if (player != 1 && player != 2){
            throw new IllegalArgumentException("Invalid player number");
        }
        if (!boardStateMap.containsKey(sessionId)){
            throw new IllegalArgumentException("Invalid session id");
        }
        if (!activeSessions.containsKey(sessionId)){
            throw new IllegalStateException("Waiting for another player");
        }
        var boardState = boardStateMap.get(sessionId);
        System.out.println("x:" + x + "y:" + y);
        if(boardState.board[x][y] == 0){
            boardState.board[x][y] = player;
            boardState.lastPlayed = player;
            boardStateMap.put(sessionId, boardState);
            return true;
        }

        throw new IllegalStateException("Position already occupied");
    }

    public UpdatedStatus GetBoardState(String sessionId){
        var boardState = this.boardStateMap.get(sessionId);
        return new UpdatedStatus(
                boardState,
                isWinner(boardState) ? "Winner" : "Continue",
                boardState.lastPlayed == 1 ? "X" : "O"
        );
    }

    public boolean isWinner(BoardState boardState){
        return (checkIfRowWin(boardState) ||
                checkIfColumnWin(boardState) ||
                checkIfDiagnoalWin(boardState));
    }

    private boolean checkIfRowWin(BoardState boardState){
        for(int i=0; i < 3; i++){
                if (boardState.board[i][0] != 0 && boardState.board[i][1] != 0 && boardState.board[i][2] != 0) {
                   if (boardState.board[i][0] == boardState.board[i][1] && boardState.board[i][1] == boardState.board[i][2]){
                       return true;
                   }
                }
        }

        return false;
    }

    private boolean checkIfColumnWin(BoardState boardState){
        for(int i=0; i < 3; i++){
            if (boardState.board[0][i] != 0 && boardState.board[1][i] != 0 && boardState.board[2][i] != 0) {
                if (boardState.board[0][i] == boardState.board[1][i] && boardState.board[1][i] == boardState.board[2][i]){
                    return true;
                }
            }
        }

        return false;
    }

    private boolean checkIfDiagnoalWin(BoardState boardState){
        int i =0, j = 1, k = 2;

        if (boardState.board[i][i] != 0 && boardState.board[j][j] != 0 && boardState.board[k][k] != 0) {
            if (boardState.board[i][i] == boardState.board[j][j] && boardState.board[i][i] == boardState.board[k][k]){
                return true;
            }
        }

        if (boardState.board[i][k] != 0 && boardState.board[j][j] != 0 && boardState.board[k][i] != 0) {
            return boardState.board[i][k] == boardState.board[j][j] && boardState.board[j][j] == boardState.board[k][i];
        }

        return false;
    }
}

package com.example.tictactoe.Controller;

import com.example.tictactoe.Model.BoardState;
import com.example.tictactoe.Model.GamePlayMove;
import com.example.tictactoe.Model.GameState;
import com.example.tictactoe.Model.UpdatedStatus;
import com.example.tictactoe.Service.GamePlayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller("/api/v1")
public class GamePlayController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private GamePlayService gamePlayService;

    @MessageMapping("/setMove")
    @SendTo("/topic/{gameId}/boardState")
    public void SetMove(GamePlayMove move)throws Exception{
         this.gamePlayService.SetMove(move.gameId, move.rowPos, move.colPos, move.playerId);
         System.out.println("Game id:" + move.gameId);
         var updatedStatus = this.gamePlayService.GetBoardState(move.gameId);
         messagingTemplate.convertAndSend("/topic/"+ move.gameId + "/boardState", updatedStatus);
    }

    @MessageMapping("/createGame")
    @SendTo("/user/queue/gameState")
    public void CreateGame(@Header("simpSessionId") String sessionId) throws Exception{
        GameState gameState = this.gamePlayService.createGame(sessionId);
        messagingTemplate.convertAndSendToUser(sessionId, "/queue/gameState", gameState, createHeaders(sessionId));
    }

    private MessageHeaders createHeaders(String sessionId) {
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE);
        headerAccessor.setSessionId(sessionId);
        headerAccessor.setLeaveMutable(true);
        return headerAccessor.getMessageHeaders();
    }
}

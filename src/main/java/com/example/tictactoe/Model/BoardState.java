package com.example.tictactoe.Model;

import org.springframework.stereotype.Repository;

import java.sql.Timestamp;

@Repository
public class BoardState {
    public int[][] board = new int[3][3];

    public int lastPlayed;
}

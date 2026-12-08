package io.github.OOprojektG10.model.gamemodelHelper;

import io.github.OOprojektG10.model.GameModel;

import java.util.Random;

public class TablePositions {
    private GameModel gm;
    private int dealerPos;
    private int blindCoinPos;
    private int currentPlayer;

    public TablePositions(GameModel gm) {
        blindCoinPos = new Random().nextInt(gm.getPlayers().size());
        currentPlayer = (blindCoinPos + 1) % gm.getPlayers().size();
    }

    public int getDealerPos() {
        return dealerPos;
    }

    public void setDealerPos(int dealerPos) {
        this.dealerPos = dealerPos;
    }

    public int getBlindCoinPos() {
        return blindCoinPos;
    }

    public void setBlindCoinPos(int blindCoinPos) {
        this.blindCoinPos = blindCoinPos;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(int currentPlayer) {
        this.currentPlayer = currentPlayer;
    }
}

package io.github.OOprojektG10.model;

public class Bot extends Player{
    Score handScore;
    public Bot(int _chip_count, Score handScore) {
        super(_chip_count);
        this.handScore = handScore;
    }

    public void makeMove(int lastBet){
        this.call(lastBet);

    }
}

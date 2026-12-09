package io.github.OOprojektG10.model;

public class BotAction {
    private Move move;
    private int amount;

    public BotAction(Move move, int amount){
        this.move = move;
        this.amount = amount;
    }

    public int getAmount() {
        return amount;
    }

    public Move getMove(){
        return move;
    }
}

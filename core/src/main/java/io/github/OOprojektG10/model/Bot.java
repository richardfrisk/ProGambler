package io.github.OOprojektG10.model;


public class Bot extends Player{
    Score handScore;
    public Bot(int _chip_count) {
        super(_chip_count);
    }



    public void makeMove(GameModel model){
        int whatMove = (int)(Math.random()*4);
        switch (whatMove){
            case 0:
                model.act(this, Move.CALL, model.getCurrentBet());
                break;
            case 1:
                model.act(this, Move.FOLD, 0);
                break;
            case 2:
                if(2*model.getCurrentBet()<= this.get_chipCount()){
                model.act(this, Move.RAISE, model.getCurrentBet()*2);
                }
                else{
                    model.act(this, Move.RAISE, this.get_chipCount());
                }
                break;
            case 3:
                model.act(this, Move.RAISE, this.get_chipCount());
                break;
        }

    }
}

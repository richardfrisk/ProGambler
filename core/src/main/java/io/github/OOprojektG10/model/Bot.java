package io.github.OOprojektG10.model;
import java.lang.Thread;

public class Bot extends Player{
    Score handScore;
    public Bot(int _chip_count) {
        super(_chip_count);
    }



    public void makeMove(GameModel model){
        int whatMove = (int)(Math.random()*3);

       /* try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        */

        switch (whatMove){
            case 0:
                model.act(this, Move.CALL, model.getCurrentBet());
                break;
            case 1:
                model.act(this, Move.FOLD, 0);
                break;
            case 2:
                int raiseTo = Math.max(model.getBigBlind()*2, model.getCurrentBet() * 2);
                int cost = raiseTo - this.contribution;   // chips it must add, same as raiseBy(raiseTo - contribution)
                int toCall = model.getCurrentBet() - this.contribution;

                if (cost <= this.get_chipCount()) {
                    model.act(this, Move.RAISE, raiseTo);
                } else if (toCall <= this.get_chipCount()) {
                    model.act(this, Move.CALL, model.getCurrentBet());
                } else {
                    model.act(this, Move.FOLD, 0);
                }
                break;



        }

    }
}

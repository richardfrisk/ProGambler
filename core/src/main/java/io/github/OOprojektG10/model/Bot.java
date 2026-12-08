package io.github.OOprojektG10.model;

import com.badlogic.gdx.Gdx;
import io.github.OOprojektG10.model.gamemodelHelper.Score;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Bot extends Player{
    private static final ScheduledExecutorService MOVE_SCHEDULER =
        Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "bot-move-scheduler");
            thread.setDaemon(true);
            return thread;
        });

    Score handScore;
    public Bot(int _chip_count) {
        super(_chip_count);
    }



    public void makeMove(GameModel model){
        MOVE_SCHEDULER.schedule(
            () -> Gdx.app.postRunnable(() -> makeMoveAfterDelay(model)),
            2000,
            TimeUnit.MILLISECONDS
        );
    }

    private void makeMoveAfterDelay(GameModel model) {
        int whatMove = (int)(Math.random()*3);
        int raiseTo = Math.max(model.getBigBlind()*2, model.getCurrentBet() * 2);
        int cost = raiseTo - this.contribution;   // chips it must add, same as raiseBy(raiseTo - contribution)
        int toCall = model.getCurrentBet() - this.contribution;

        switch (whatMove){
            case 0:
                if (toCall <= this.get_chipCount()) {
                    model.act(this, Move.CALL, model.getCurrentBet());
                } else {
                    model.act(this, Move.FOLD, 0);
                }
                break;
            case 1:
                model.act(this, Move.FOLD, 0);
                break;
            case 2:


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

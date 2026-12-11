package io.github.OOprojektG10.model;

import com.badlogic.gdx.Gdx;
import io.github.OOprojektG10.model.gamemodelHelper.BettingManager;
import io.github.OOprojektG10.model.gamemodelHelper.Score;
import io.github.OOprojektG10.model.botstates.Hard;import io.github.OOprojektG10.model.gamemodelHelper.BettingManager;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Bot extends Player{
    private final botState strategy;
    private static final ScheduledExecutorService MOVE_SCHEDULER =
        Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "bot-move-scheduler");
            thread.setDaemon(true);
            return thread;
        });

    Score handScore;
    public Bot(int _chip_count, botState strategy) {
        super(_chip_count);
        this.strategy = strategy;
    }



    public void makeMove(GameModel gm, BettingManager bettingManager){
        MOVE_SCHEDULER.schedule(
            () -> Gdx.app.postRunnable(() -> makeMoveAfterDelay(gm, bettingManager)),
            1000,
            TimeUnit.MILLISECONDS
        );
    }

    private void makeMoveAfterDelay(GameModel model) {
        BettingManager bm = new BettingManager(model);
        BotAction action = strategy.decide(model, this);
        bm.act(this, action.getMove(), action.getAmount());
    }

}


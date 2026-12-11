package io.github.OOprojektG10.model;

import com.badlogic.gdx.Gdx;
import io.github.OOprojektG10.model.botstates.Easy;
import io.github.OOprojektG10.model.botstates.Hard;
import io.github.OOprojektG10.model.botstates.Medium;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Bot extends Player{
    private final String strategy;
    private static final ScheduledExecutorService MOVE_SCHEDULER =
        Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "bot-move-scheduler");
            thread.setDaemon(true);
            return thread;
        });

    Score handScore;
    public Bot(int _chip_count, String strategy) {
        super(_chip_count);
        this.strategy = strategy;
    }



    public void makeMove(GameModel model){
        MOVE_SCHEDULER.schedule(
            () -> Gdx.app.postRunnable(() -> makeMoveAfterDelay(model)),
            4000,
            TimeUnit.MILLISECONDS
        );
    }

    private void makeMoveAfterDelay(GameModel model) {
        botState dif;
        switch (strategy){
            case "e":
               dif = new Easy(model, this);
               break;
            case "m":
                dif = new Medium(model, this);
                break;
            case "h":
                dif = new Hard(model, this);
                break;
            default:
                dif = new Easy(model, this);
        }
        BotAction action = dif.decide();
        model.act(this, action.getMove(), action.getAmount());
    }

}


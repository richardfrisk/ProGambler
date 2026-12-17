package io.github.OOprojektG10.model;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import io.github.OOprojektG10.model.botstates.Advanced;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BotTest {

    @Test
    void reportsDifficultyFromItsStrategy() {
        assertEquals("Easy", BotFactory.createBot(1000, Difficulty.Easy).getDifficulty());
        assertEquals("Medium", BotFactory.createBot(1000, Difficulty.Medium).getDifficulty());
        assertEquals("Hard", BotFactory.createBot(1000, Difficulty.Hard).getDifficulty());
        assertEquals("Expert", BotFactory.createBot(1000, Difficulty.Expert).getDifficulty());
        assertEquals("default :/", new Bot(1000, new Advanced(1, 1, 0)).getDifficulty());
        assertEquals("default :/", new Bot(1000, (game, player) ->
            new BotAction(Move.CHECK, 0)).getDifficulty());
    }

    @Test
    void makeMoveRunsStrategyAndAppliesItsActionAfterDelay() throws Exception {
        Application previousApplication = Gdx.app;
        CompletableFuture<Void> moveCompleted = new CompletableFuture<>();
        AtomicBoolean strategyInvoked = new AtomicBoolean();

        Gdx.app = (Application) Proxy.newProxyInstance(  //blir komplicerat ett test eftersom gdx.app mockar libgdxapp
            Application.class.getClassLoader(),
            new Class<?>[]{Application.class},
            (proxy, method, args) -> {
                if (method.getName().equals("postRunnable")) {
                    try {
                        ((Runnable) args[0]).run();
                        if (strategyInvoked.get()) {
                            moveCompleted.complete(null);
                        }
                    } catch (Throwable failure) {
                        if (strategyInvoked.get()) {
                            moveCompleted.completeExceptionally(failure);
                        }
                    }
                }
                return null;
            }
        );

        try {
            StableGameModel model = new StableGameModel();
            Bot bot = new Bot(1000, (game, player) -> {
                strategyInvoked.set(true);
                return new BotAction(Move.FOLD, 0);
            });
            model.getPlayers().set(1, bot);
            model.setCurrentPlayer(1);

            bot.makeMove(model);

            moveCompleted.get(5, TimeUnit.SECONDS);
            assertEquals(Move.FOLD, bot.get_lastmove());
            assertEquals("Folded", bot.get_stateString());
        } finally {
            Gdx.app = previousApplication;
        }
    }

    private static class StableGameModel extends GameModel {
        private int currentPlayer;

        StableGameModel() {
            super(1000, new Deck(), new ArrayList<>(List.of(Difficulty.Easy)), 100);
        }

        @Override
        public int getCurrentPlayer() {
            return currentPlayer;
        }

        @Override
        public void handleActed() {
        }

        void setCurrentPlayer(int currentPlayer) {
            this.currentPlayer = currentPlayer;
        }
    }
}

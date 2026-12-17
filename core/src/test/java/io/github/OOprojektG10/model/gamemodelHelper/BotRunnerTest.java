package io.github.OOprojektG10.model.gamemodelHelper;

import io.github.OOprojektG10.model.Bot;
import io.github.OOprojektG10.model.Card;
import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.Difficulty;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.TestGameModel;
import io.github.OOprojektG10.model.botstates.Easy;
import io.github.OOprojektG10.model.playerstates.Played;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BotRunnerTest {

    @Test
    void doesNotAskHumanPlayerToMakeBotMove() {
        TestGameModel model = createModel();
        RecordingBot bot = replaceBot(model);
        model.getTablePostitions().setCurrentPlayer(0);

        new BotRunner(model).playBots();

        assertEquals(0, bot.moveRequests);
    }

    @Test
    void asksCurrentUnplayedBotToMoveOnce() {
        TestGameModel model = createModel();
        RecordingBot bot = replaceBot(model);
        model.getTablePostitions().setCurrentPlayer(1);

        new BotRunner(model).playBots();

        assertEquals(1, bot.moveRequests);
    }

    @Test
    void doesNotAskPlayedBotToMove() {
        TestGameModel model = createModel();
        RecordingBot bot = replaceBot(model);
        bot.set_state(new Played());
        model.getTablePostitions().setCurrentPlayer(1);

        new BotRunner(model).playBots();

        assertEquals(0, bot.moveRequests);
    }

    @Test
    void preventsNestedBotLoopFromSchedulingAnotherMove() {
        TestGameModel model = createModel();
        RecordingBot bot = replaceBot(model);
        model.getTablePostitions().setCurrentPlayer(1);
        BotRunner runner = new BotRunner(model);
        bot.duringMove = runner::playBots;

        runner.playBots();

        assertEquals(1, bot.moveRequests);
    }

    @Test
    void continuesLoopAfterBotAdvancesToHuman() {
        TestGameModel model = createModel();
        RecordingBot bot = replaceBot(model);
        model.getTablePostitions().setCurrentPlayer(1);
        bot.duringMove = () -> model.getTablePostitions().setCurrentPlayer(0);

        new BotRunner(model).playBots();

        assertEquals(1, bot.moveRequests);
    }

    private TestGameModel createModel() {
        return new TestGameModel(
            new Deck(),
            new ArrayList<>(List.of(Difficulty.Easy)),
            100
        );
    }

    private RecordingBot replaceBot(TestGameModel model) {
        RecordingBot bot = new RecordingBot();
        model.replacePlayer(1, bot);
        bot.set_hand(new Card("A", "Spades"), new Card("K", "Spades"));
        return bot;
    }

    private static class RecordingBot extends Bot {
        private int moveRequests;
        private Runnable duringMove;

        RecordingBot() {
            super(1000, new Easy());
        }

        @Override
        public void makeMove(GameModel model) {
            moveRequests++;
            if (duringMove != null) {
                duringMove.run();
            }
        }
    }
}

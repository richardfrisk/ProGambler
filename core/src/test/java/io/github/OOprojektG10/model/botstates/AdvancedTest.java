package io.github.OOprojektG10.model.botstates;

import io.github.OOprojektG10.model.Bot;
import io.github.OOprojektG10.model.BotAction;
import io.github.OOprojektG10.model.Card;
import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.Difficulty;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.playerstates.Folded;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdvancedTest {

    @Test
    void raisesWhenEquityExceedsAggressionThresholdAndRaiseIsAffordable() {
        GameModel model = createModel();
        model.setContributions(50);
        Bot bot = createBot(100);

        BotAction action = new Advanced(1, 0.5, 0).decide(model, bot);

        assertEquals(Move.RAISE, action.getMove());
        assertEquals(100, action.getAmount());
    }

    @Test
    void callsWhenRaiseIsUnaffordableButCallIsAffordable() {
        GameModel model = createModel();
        model.setContributions(50);
        Bot bot = createBot(50);

        BotAction action = new Advanced(1, 0.5, 0.25).decide(model, bot);

        assertEquals(Move.CALL, action.getMove());
        assertEquals(50, action.getAmount());
    }

    @Test
    void foldsWhenEquityDoesNotMeetCallThreshold() {
        GameModel model = createModel();
        model.setContributions(50);
        Bot bot = createBot(500);

        BotAction action = new Advanced(1, 2, 1).decide(model, bot);

        assertEquals(Move.FOLD, action.getMove());
        assertEquals(0, action.getAmount());
    }

    @Test
    void foldsWhenCallIsUnaffordableEvenThoughEquityMeetsCallThreshold() {
        GameModel model = createModel();
        model.setContributions(50);
        Bot bot = createBot(49);

        BotAction action = new Advanced(1, 2, 0.25).decide(model, bot);

        assertEquals(Move.FOLD, action.getMove());
        assertEquals(0, action.getAmount());
    }

    @Test
    void callsWhenBetIsZeroEvenIfEquityIsBelowThreshold() {
        GameModel model = createModel();
        model.setCurrentBet(0);
        model.setContributions(0);
        Bot bot = createBot(500);

        BotAction action = new Advanced(1, 100, 1).decide(model, bot);

        assertEquals(Move.CALL, action.getMove());
        assertEquals(0, action.getAmount());
    }

    private GameModel createModel() {
        GameModel model = new GameModel(
            1000,
            new Deck(),
            new ArrayList<>(List.of(Difficulty.Easy)),
            50
        );
        model.setBigBlind(50);
        model.setCurrentBet(50);
        model.getRiver().addAll(List.of(
            new Card("10", "Hearts"),
            new Card("J", "Hearts"),
            new Card("Q", "Hearts"),
            new Card("K", "Hearts"),
            new Card("A", "Hearts")
        ));
        model.getPlayers().get(1).set_state(new Folded());
        return model;
    }

    private Bot createBot(int chips) {
        Bot bot = new Bot(chips, new Advanced(1, 1, 0));
        bot.set_hand(new Card("2", "Clubs"), new Card("3", "Diamonds"));
        return bot;
    }
}

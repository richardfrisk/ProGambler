package io.github.OOprojektG10.model.botstates;

import io.github.OOprojektG10.model.Bot;
import io.github.OOprojektG10.model.BotAction;
import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.Difficulty;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Move;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EasyTest {

    @Test
    void foldsWhenBotCannotAffordCallOrRaise() {
        GameModel model = createModel();
        Bot bot = new Bot(0, new Easy());
        Set<Move> observedMoves = EnumSet.noneOf(Move.class);

        for (int i = 0; i < 1000; i++) {
            BotAction action = new Easy().decide(model, bot);

            assertEquals(Move.FOLD, action.getMove());
            assertEquals(0, action.getAmount());
            observedMoves.add(action.getMove());
        }
        assertEquals(EnumSet.of(Move.FOLD), observedMoves);
    }

    @Test
    void exercisesCallFoldAndRaiseFallbackWhenRaiseCannotBePaid() {
        GameModel model = createModel();
        Bot bot = new Bot(50, new Easy());
        Set<Move> observedMoves = EnumSet.noneOf(Move.class);

        for (int i = 0; i < 1000; i++) {
            BotAction action = new Easy().decide(model, bot);

            assertTrue(action.getMove() == Move.CALL || action.getMove() == Move.FOLD);
            assertEquals(action.getMove() == Move.CALL ? 50 : 0, action.getAmount());
            observedMoves.add(action.getMove());
        }
        assertEquals(EnumSet.of(Move.CALL, Move.FOLD), observedMoves);
    }

    @Test
    void exercisesAllActionsWhenRaiseIsAffordable() {
        GameModel model = createModel();
        Bot bot = new Bot(100, new Easy());
        Set<Move> observedMoves = EnumSet.noneOf(Move.class);

        for (int i = 0; i < 1000; i++) {
            BotAction action = new Easy().decide(model, bot);

            assertTrue(
                action.getMove() == Move.CALL
                    || action.getMove() == Move.FOLD
                    || action.getMove() == Move.RAISE
            );
            int expectedAmount = switch (action.getMove()) {
                case CALL -> 50;
                case RAISE -> 100;
                case FOLD -> 0;
                default -> throw new AssertionError("Unexpected Easy action: " + action.getMove());
            };
            assertEquals(expectedAmount, action.getAmount());
            observedMoves.add(action.getMove());
        }
        assertEquals(EnumSet.of(Move.CALL, Move.FOLD, Move.RAISE), observedMoves);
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
        return model;
    }
}

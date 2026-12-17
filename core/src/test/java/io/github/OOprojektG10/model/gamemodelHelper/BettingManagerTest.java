package io.github.OOprojektG10.model.gamemodelHelper;

import io.github.OOprojektG10.model.Bot;
import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.Difficulty;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.Player;
import io.github.OOprojektG10.model.playerstates.Played;
import io.github.OOprojektG10.model.playerstates.Unplayed;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BettingManagerTest {

    @Test
    void callPaysOutstandingAmountAndRecordsCall() {
        TestGameModel model = createModel();
        Player player = currentPlayer(model);
        model.setCurrentBet(50);
        model.setContributions(0);
        int chipsBefore = player.get_chipCount();

        new BettingManager(model).act(player, Move.CALL, 0);

        assertEquals(Move.CALL, player.get_lastmove());
        assertEquals(50, player.getLastActionAmount());
        assertEquals(50, player.contribution);
        assertEquals(chipsBefore - 50, player.get_chipCount());
        assertEquals("Played", player.get_stateString());
    }

    @Test
    void checkWithNoOutstandingBetDoesNotSpendChips() {
        TestGameModel model = createModel();
        Player player = currentPlayer(model);
        model.setCurrentBet(0);
        int chipsBefore = player.get_chipCount();

        new BettingManager(model).act(player, Move.CHECK, 0);

        assertEquals(Move.CHECK, player.get_lastmove());
        assertEquals(chipsBefore, player.get_chipCount());
        assertEquals("Played", player.get_stateString());
    }

    @Test
    void checkFacingBetIsHandledAsCall() {
        TestGameModel model = createModel();
        Player player = currentPlayer(model);
        model.setCurrentBet(40);
        model.setContributions(0);

        new BettingManager(model).act(player, Move.CHECK, 0);

        assertEquals(Move.CALL, player.get_lastmove());
        assertEquals(40, player.getLastActionAmount());
        assertEquals(40, player.contribution);
    }

    @Test
    void callWithNothingDueIsHandledAsCheck() {
        TestGameModel model = createModel();
        Player player = currentPlayer(model);
        model.setCurrentBet(0);

        new BettingManager(model).act(player, Move.CALL, 0);

        assertEquals(Move.CHECK, player.get_lastmove());
        assertEquals(0, player.getLastActionAmount());
    }

    @Test
    void validRaisePaysDifferenceAndUpdatesCurrentBet() {
        TestGameModel model = createModel();
        Player player = currentPlayer(model);
        model.setCurrentBet(50);
        player.contribution = 50;
        int chipsBefore = player.get_chipCount();

        new BettingManager(model).act(player, Move.RAISE, 125);

        assertEquals(Move.RAISE, player.get_lastmove());
        assertEquals(75, player.getLastActionAmount());
        assertEquals(125, player.contribution);
        assertEquals(125, model.getCurrentBet());
        assertEquals(chipsBefore - 75, player.get_chipCount());
    }

    @Test
    void raiseNotAboveCurrentBetThrows() {
        TestGameModel model = createModel();
        Player player = currentPlayer(model);
        model.setCurrentBet(50);

        assertThrows(
            RuntimeException.class,
            () -> new BettingManager(model).act(player, Move.RAISE, 50)
        );
    }

    @Test
    void foldChangesStateWithoutSpendingMoreChips() {
        TestGameModel model = createModel();
        Player player = currentPlayer(model);
        int chipsBefore = player.get_chipCount();

        new BettingManager(model).act(player, Move.FOLD, 0);

        assertEquals(Move.FOLD, player.get_lastmove());
        assertEquals("Folded", player.get_stateString());
        assertEquals(chipsBefore, player.get_chipCount());
    }

    @Test
    void allInRaisesByThePlayersRemainingStack() {
        TestGameModel model = createModel();
        Player player = currentPlayer(model);
        model.setCurrentBet(50);
        model.setContributions(0);
        int chipsBefore = player.get_chipCount();

        new BettingManager(model).act(player, Move.ALLIN, 0);

        assertEquals(Move.RAISE, player.get_lastmove());
        assertEquals(chipsBefore, player.contribution);
        assertEquals(chipsBefore, model.getCurrentBet());
        assertEquals(0, player.get_chipCount());
    }

    @Test
    void ignoresActionFromPlayerWhoIsNotCurrent() {
        TestGameModel model = createModel();
        Player human = model.getPlayers().get(0);
        Bot bot = (Bot) model.getPlayers().get(1);
        model.getTablePostitions().setCurrentPlayer(0);
        int botChipsBefore = bot.get_chipCount();

        new BettingManager(model).act(bot, Move.CALL, 0);

        assertEquals(botChipsBefore, bot.get_chipCount());
        assertNull(bot.get_lastmove());
        assertEquals("Unplayed", human.get_stateString());
    }

    @Test
    void ignoresActionFromPlayerWhoAlreadyActed() {
        TestGameModel model = createModel();
        Player player = currentPlayer(model);
        player.set_state(new Played());
        int chipsBefore = player.get_chipCount();

        new BettingManager(model).act(player, Move.FOLD, 0);

        assertEquals(chipsBefore, player.get_chipCount());
        assertNull(player.get_lastmove());
        assertEquals("Played", player.get_stateString());
    }

    @Test
    void allInWithExistingContribution() {
        TestGameModel model = createModel();
        Player player = currentPlayer(model);

        player.contribution = 20;
        model.setCurrentBet(50);

        int chipsBefore = player.get_chipCount();

        new BettingManager(model).act(player, Move.ALLIN, 0);

        assertEquals(Move.RAISE, player.get_lastmove());
        assertEquals(chipsBefore, player.getLastActionAmount());
        assertEquals(chipsBefore + 20, player.contribution);
        assertEquals(chipsBefore + 20, model.getCurrentBet());
        assertEquals(0, player.get_chipCount());
    }

    @Test
    void raiseResetsPlayedPlayers() {
        TestGameModel model = createModel();
        Player player = currentPlayer(model);
        Player bot = model.getPlayers().get(1);

        bot.set_state(new Played());

        model.setCurrentBet(50);
        player.contribution = 50;

        new BettingManager(model).act(player, Move.RAISE, 100);

        assertEquals("Unplayed", bot.get_stateString());
    }

    @Test
    void callAdvancesToNextPlayer() {
        TestGameModel model = createModel();
        Player player = currentPlayer(model);
        Player bot = model.getPlayers().get(1);

        player.set_state(new Unplayed());
        bot.set_state(new Unplayed());

        model.setCurrentBet(50);
        player.contribution = 0;

        new BettingManager(model).act(player, Move.CALL, 0);

        assertEquals(1, model.getCurrentPlayer());
        assertEquals("Played", player.get_stateString());
    }

    private TestGameModel createModel() {
        TestGameModel model = new TestGameModel();
        model.getTablePostitions().setCurrentPlayer(0);
        model.getPlayers().get(0).contribution = 0;
        model.getPlayers().get(0).set_state(new Unplayed());
        return model;
    }

    private Player currentPlayer(GameModel model) {
        return model.getPlayers().get(model.getCurrentPlayer());
    }

    private static class TestGameModel extends GameModel {
        TestGameModel() {
            super(1000, new Deck(), new ArrayList<>(List.of(Difficulty.Easy)), 100);
        }

        @Override
        public void handleActed() {
        }
    }
}

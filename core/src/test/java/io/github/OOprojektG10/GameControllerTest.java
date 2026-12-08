
package io.github.OOprojektG10;

import io.github.OOprojektG10.controller.GameController;
import io.github.OOprojektG10.model.*;
import io.github.OOprojektG10.model.playerstates.Played;
import io.github.OOprojektG10.model.playerstates.Folded;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class GameControllerTest {

    // Skapar ett enkelt testspel med en spelare.
    private FakeGameModel createModel(int currentBet) {
        ArrayList<Player> players = new ArrayList<>();
        players.add(new Player(1000));

        return new FakeGameModel(players, currentBet);
    }

    @Test
    void playerChecksWhenThereIsNothingToCall() {
        FakeGameModel model = createModel(0);
        GameController controller = new GameController(model);

        Player player = model.getPlayers().get(0);

        controller.playerCalls();

        assertEquals(Move.CHECK, model.lastAction);
        assertEquals("Played", player.get_stateString());
        assertEquals(Move.CHECK, player.get_lastmove());
    }

    @Test
    void playerCallsWhenThereIsAnOutstandingBet() {
        FakeGameModel model = createModel(50);
        GameController controller = new GameController(model);

        Player player = model.getPlayers().get(0);

        controller.playerCalls();

        assertEquals(Move.CALL, model.lastAction);
        assertEquals("Played", player.get_stateString());
        assertEquals(Move.CALL, player.get_lastmove());
    }

    @Test
    void playerRaisesToNewBet() {
        FakeGameModel model = createModel(50);
        GameController controller = new GameController(model);

        Player player = model.getPlayers().get(0);

        controller.playerRaises(100);

        assertEquals(Move.RAISE, model.lastAction);
        assertEquals(100, model.lastAmount);
        assertEquals("Played", player.get_stateString());
        assertEquals(Move.RAISE, player.get_lastmove());
    }

    @Test
    void playerFolds() {
        FakeGameModel model = createModel(50);
        GameController controller = new GameController(model);

        Player player = model.getPlayers().get(0);

        controller.playerFolds();

        assertEquals(Move.FOLD, model.lastAction);
        assertEquals("Folded", player.get_stateString());
        assertEquals(Move.FOLD, player.get_lastmove());
    }

    @Test
    void playerCannotRaiseBelowOrEqualToCurrentBet() {
        FakeGameModel model = createModel(50);
        GameController controller = new GameController(model);

        assertThrows(
            IllegalArgumentException.class,
            () -> controller.playerRaises(50)
        );

        assertNull(model.lastAction);
    }

    // Testmodell som registrerar vilken handling controllern skickar.
    private static class FakeGameModel extends GameModel {

        private final ArrayList<Player> testPlayers;
        private final int testCurrentBet;

        private Move lastAction;
        private int lastAmount;

        FakeGameModel(ArrayList<Player> players, int currentBet) {
            super(1000, new Deck(), players, 100);
            this.testPlayers = players;
            this.testCurrentBet = currentBet;
        }

        @Override
        public ArrayList<Player> getPlayers() {
            return testPlayers;
        }

        @Override
        public int getCurrentPlayer() {
            return 0;
        }

        @Override
        public int getCurrentBet() {
            return testCurrentBet;
        }

        @Override
        public void act(Player player, Move action, int amount) {
            lastAction = action;
            lastAmount = amount;

            player.set_last_move(action);

            switch (action) {
                case CHECK:
                case CALL:
                case RAISE:
                    player.set_state(new Played());
                    break;

                case FOLD:
                    player.set_state(new Folded());
                    break;

                default:
                    throw new IllegalArgumentException("Unexpected action");
            }
        }
    }
}
